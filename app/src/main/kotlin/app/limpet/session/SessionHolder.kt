package app.limpet.session

import android.content.Context
import com.termux.terminal.TerminalSession
import java.io.File

/**
 * The terminal session owned by [app.limpet.service.TerminalService]. Lives as long as the
 * service, so it survives activity recreation (screen rotation) and the app being in the
 * background.
 */
class SessionHolder(context: Context) {

    private val appContext = context.applicationContext

    val client = SessionClient(appContext)

    /** The current session, or null before the screen asked for one. */
    var session: TerminalSession? = null
        private set

    /** The current session; starts one with the system shell if there is none yet. */
    fun currentOrNew(): TerminalSession = session ?: newSession().also { session = it }

    /** Ends the shell of the current session, if any, and forgets the session. */
    fun finishAll() {
        session?.finishIfRunning()
        session = null
    }

    /** Replaces the current session with a new shell, for example after the old one exited. */
    fun restart(): TerminalSession {
        session?.finishIfRunning()
        return newSession().also { session = it }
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
