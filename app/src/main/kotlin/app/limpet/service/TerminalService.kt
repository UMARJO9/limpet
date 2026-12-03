package app.limpet.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.os.Binder
import android.os.Build
import android.os.IBinder
import app.limpet.MainActivity
import app.limpet.R
import app.limpet.session.SessionManager

/**
 * Foreground service that owns the terminal sessions and keeps the app process alive while the
 * terminal is not on screen. The activity binds to it to show its sessions.
 */
class TerminalService : Service() {

    /** Binder for clients in the same process. */
    inner class LocalBinder : Binder() {
        val service: TerminalService get() = this@TerminalService
    }

    private val binder = LocalBinder()

    lateinit var sessions: SessionManager
        private set

    /** Called when the user exits from the notification; the screen closes itself. */
    var onExit: (() -> Unit)? = null

    override fun onCreate() {
        super.onCreate()
        sessions = SessionManager(this)
        sessions.onCountChanged = { count -> updateNotification(count) }
        createNotificationChannel()
        startInForeground()
    }

    /** Not restarted by the system after being killed: its sessions would be gone anyway. */
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_EXIT) exit()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        sessions.onCountChanged = null
        sessions.finishAll()
        super.onDestroy()
    }

    /** Ends all sessions, removes the notification and stops the service. */
    private fun exit() {
        // The notification goes away with the service; do not update it on the way out.
        sessions.onCountChanged = null
        sessions.finishAll()
        onExit?.invoke()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onBind(intent: Intent): IBinder = binder

    private fun startInForeground() {
        val notification = buildNotification(sessions.sessions.size)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_sessions),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun updateNotification(sessionCount: Int) {
        getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, buildNotification(sessionCount))
    }

    private fun buildNotification(sessionCount: Int): Notification {
        val text = if (sessionCount == 0) {
            getString(R.string.notification_terminal_running)
        } else {
            resources.getQuantityString(R.plurals.notification_sessions_running, sessionCount, sessionCount)
        }
        val openTerminal = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val exit = PendingIntent.getService(
            this,
            0,
            Intent(this, TerminalService::class.java).setAction(ACTION_EXIT),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val exitAction = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_notification),
            getString(R.string.notification_action_exit),
            exit,
        ).build()
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setContentIntent(openTerminal)
            .addAction(exitAction)
            .setOngoing(true)
            .setShowWhen(false)
            .setCategory(Notification.CATEGORY_SERVICE)
            .apply {
                // Android 12+ may delay the notification of a new foreground service by 10 s.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
                }
            }
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "sessions"
        private const val NOTIFICATION_ID = 1
        private const val ACTION_EXIT = "app.limpet.action.EXIT"

        /** Starts the service; allowed while the app is in the foreground. */
        fun start(context: Context) {
            context.startForegroundService(Intent(context, TerminalService::class.java))
        }
    }
}
