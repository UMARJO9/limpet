package app.limpet

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Color
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.limpet.service.TerminalService
import app.limpet.session.SessionManager
import app.limpet.ui.terminal.TerminalScreen
import app.limpet.ui.theme.LimpetTheme
import androidx.compose.ui.graphics.Color as ComposeColor

class MainActivity : ComponentActivity() {

    private var service: TerminalService? = null

    /** Closes this screen when the user exits from the notification. */
    private val closeOnExit: () -> Unit = { finishAndRemoveTask() }

    /** Sessions of the bound [TerminalService]; null until the binding is up. */
    private var sessions by mutableStateOf<SessionManager?>(null)

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val service = (binder as TerminalService.LocalBinder).service
            service.onExit = closeOnExit
            this@MainActivity.service = service
            sessions = service.sessions
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            sessions = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The terminal is dark, so the system bars use light icons in both themes.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        // Started, not only bound, so that the service outlives this activity.
        TerminalService.start(this)
        bindService(Intent(this, TerminalService::class.java), connection, Context.BIND_AUTO_CREATE)

        setContent {
            LimpetTheme {
                val current = sessions
                if (current == null) {
                    Box(Modifier.fillMaxSize().background(ComposeColor.Black))
                } else {
                    key(current) { TerminalScreen(current) }
                }
            }
        }
    }

    override fun onDestroy() {
        // After a rotation the new activity may already have registered its own callback.
        service?.let { if (it.onExit === closeOnExit) it.onExit = null }
        unbindService(connection)
        super.onDestroy()
    }
}
