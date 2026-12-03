package app.limpet.session

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.termux.terminal.TerminalSession
import java.io.File

/**
 * The terminal sessions owned by [app.limpet.service.TerminalService]. They live as long as the
 * service, so they survive activity recreation (screen rotation) and the app being in the
 * background. [sessions] and [current] are observable by Compose.
 */
class SessionManager(context: Context) {

    private val appContext = context.applicationContext

    val client = SessionClient(appContext)

    private val list = SessionList<TerminalSession>()

    /** Called with the number of sessions whenever sessions are added or removed. */
    var onCountChanged: ((Int) -> Unit)? = null

    /** All sessions in tab order. */
    var sessions: List<TerminalSession> by mutableStateOf(emptyList())
        private set

    /** The session shown in the terminal view, or null when there is none. */
    var current: TerminalSession? by mutableStateOf(null)
        private set

    /** The current session; starts one with the system shell if there is none yet. */
    fun currentOrNew(): TerminalSession = list.current ?: create()

    /** Starts a new session with the system shell and makes it current. */
    fun create(): TerminalSession {
        val session = newSession()
        list.add(session)
        publish()
        return session
    }

    /** Shows [session]. */
    fun select(session: TerminalSession) {
        list.select(session)
        publish()
    }

    /**
     * Called when the user confirms that the shell of [session] exited: closes it and shows a
     * neighbouring session, or starts a new shell if it was the only session.
     */
    fun dismissFinished(session: TerminalSession) {
        if (list.size > 1) {
            session.finishIfRunning()
            list.remove(session)
            publish()
        } else {
            restartCurrent()
        }
    }

    /** Replaces the current session with a new shell. */
    private fun restartCurrent(): TerminalSession {
        list.current?.let { old ->
            old.finishIfRunning()
            list.remove(old)
        }
        return create()
    }

    /** Ends the shells of all sessions and forgets them. */
    fun finishAll() {
        list.toList().forEach { it.finishIfRunning() }
        list.clear()
        publish()
    }

    private fun publish() {
        val countChanged = sessions.size != list.size
        sessions = list.toList()
        current = list.current
        if (countChanged) onCountChanged?.invoke(list.size)
    }

    private fun newSession(): TerminalSession {
        val home = File(appContext.filesDir, "home").apply { mkdirs() }
        val tmp = File(appContext.cacheDir, "tmp").apply { mkdirs() }
        val command = ShellEnvironment.systemShell(home, tmp, System.getenv())

        // The shell process itself is started by the terminal view once it knows its size.
        return TerminalSession(
            command.executable,
            command.workingDirectory,
            command.arguments.toTypedArray(),
            command.environment.toTypedArray(),
            TRANSCRIPT_ROWS,
            client,
        )
    }

    private companion object {
        /** Scrollback lines kept per session. */
        const val TRANSCRIPT_ROWS = 2000
    }
}
