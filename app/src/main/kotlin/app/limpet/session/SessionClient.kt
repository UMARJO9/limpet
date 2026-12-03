package app.limpet.session

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import com.termux.terminal.TerminalSession
import com.termux.terminal.TerminalSessionClient

/** What the terminal screen needs to hear from a session. Called on the main thread. */
interface SessionUiListener {
    /** Screen content of [session] changed: redraw if it is shown. */
    fun onScreenChanged(session: TerminalSession)

    /** The terminal palette of [session] changed, for example through an escape sequence. */
    fun onColorsChanged(session: TerminalSession)

    /** The shell process of [session] exited. */
    fun onSessionFinished(session: TerminalSession)

    /** The terminal asked to show or hide the cursor. */
    fun onCursorStateChanged(visible: Boolean)
}

/**
 * Receives callbacks from all terminal sessions. It outlives activities, so the screen connects
 * through [uiListener] and must clear it when it goes away.
 */
class SessionClient(context: Context) : TerminalSessionClient {

    private val clipboard = context.getSystemService(ClipboardManager::class.java)

    var uiListener: SessionUiListener? = null

    override fun onTextChanged(changedSession: TerminalSession) {
        uiListener?.onScreenChanged(changedSession)
    }

    override fun onTitleChanged(changedSession: TerminalSession) = Unit

    override fun onSessionFinished(finishedSession: TerminalSession) {
        uiListener?.onSessionFinished(finishedSession)
    }

    override fun onCopyTextToClipboard(session: TerminalSession, text: String?) {
        if (text.isNullOrEmpty()) return
        clipboard.setPrimaryClip(ClipData.newPlainText(null, text))
    }

    override fun onPasteTextFromClipboard(session: TerminalSession?) {
        val clip = clipboard.primaryClip ?: return
        if (clip.itemCount == 0) return
        val text = clip.getItemAt(0).coerceToText(null)?.toString()
        if (!text.isNullOrEmpty()) session?.emulator?.paste(text)
    }

    override fun onBell(session: TerminalSession) = Unit

    override fun onColorsChanged(session: TerminalSession) {
        uiListener?.onColorsChanged(session)
    }

    override fun onTerminalCursorStateChange(state: Boolean) {
        uiListener?.onCursorStateChanged(state)
    }

    override fun setTerminalShellPid(session: TerminalSession, pid: Int) {
        Log.i(TAG, "Shell started, pid $pid")
    }

    /** null: the emulator's default cursor style. */
    override fun getTerminalCursorStyle(): Int? = null

    override fun logError(tag: String?, message: String?) {
        Log.e(tag ?: TAG, message.orEmpty())
    }

    override fun logWarn(tag: String?, message: String?) {
        Log.w(tag ?: TAG, message.orEmpty())
    }

    override fun logInfo(tag: String?, message: String?) {
        Log.i(tag ?: TAG, message.orEmpty())
    }

    override fun logDebug(tag: String?, message: String?) {
        Log.d(tag ?: TAG, message.orEmpty())
    }

    override fun logVerbose(tag: String?, message: String?) {
        Log.v(tag ?: TAG, message.orEmpty())
    }

    override fun logStackTraceWithMessage(tag: String?, message: String?, e: Exception?) {
        Log.e(tag ?: TAG, message.orEmpty(), e)
    }

    override fun logStackTrace(tag: String?, e: Exception?) {
        Log.e(tag ?: TAG, "", e)
    }

    private companion object {
        const val TAG = "Limpet"
    }
}
