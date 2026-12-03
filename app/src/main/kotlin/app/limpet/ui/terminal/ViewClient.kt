package app.limpet.ui.terminal

import android.util.Log
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.inputmethod.InputMethodManager
import app.limpet.ui.keys.ModifierKey
import app.limpet.ui.keys.ModifierKeys
import com.termux.terminal.TerminalSession
import com.termux.view.TerminalView
import com.termux.view.TerminalViewClient

/**
 * Connects a [TerminalView] to the app: shows the keyboard on tap and changes the font size on
 * pinch. Everything else keeps the view's default behavior.
 *
 * @param onTextSizeStep called with +1 or -1 when a pinch asks for a bigger or smaller font
 * @param onEmulatorSet called when the view got the emulator of a session
 * @param onFinishedSessionEnter called with the session when Enter is pressed after its shell exited
 * @param modifiers sticky Ctrl and Alt of the extra keys row
 */
class ViewClient(
    private val view: TerminalView,
    private val modifiers: ModifierKeys,
    private val onTextSizeStep: (step: Int) -> Unit,
    private val onEmulatorSet: () -> Unit,
    private val onFinishedSessionEnter: (TerminalSession) -> Unit,
) : TerminalViewClient {

    override fun onScale(scale: Float): Float {
        // Same thresholds as Termux: change the font in steps once the pinch is clear enough.
        if (scale < 0.9f || scale > 1.1f) {
            onTextSizeStep(if (scale > 1f) 1 else -1)
            return 1f
        }
        return scale
    }

    override fun onSingleTapUp(e: MotionEvent?) {
        showKeyboard()
    }

    fun showKeyboard() {
        view.requestFocus()
        view.context.getSystemService(InputMethodManager::class.java)
            .showSoftInput(view, 0)
    }

    override fun shouldBackButtonBeMappedToEscape(): Boolean = false

    override fun shouldEnforceCharBasedInput(): Boolean = false

    override fun shouldUseCtrlSpaceWorkaround(): Boolean = false

    override fun isTerminalViewSelected(): Boolean = true

    override fun copyModeChanged(copyMode: Boolean) = Unit

    /** Enter as a key event: hardware keyboards and most on-screen keyboards. */
    override fun onKeyDown(keyCode: Int, e: KeyEvent?, session: TerminalSession?): Boolean {
        val isEnter = keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER
        return isEnter && restartIfFinished(session)
    }

    override fun onKeyUp(keyCode: Int, e: KeyEvent?): Boolean = false

    /** false: the view starts text selection. */
    override fun onLongPress(event: MotionEvent?): Boolean = false

    /** The view asks once per typed key; a pressed Ctrl applies to that key and is released. */
    override fun readControlKey(): Boolean = modifiers.consume(ModifierKey.CTRL)

    override fun readAltKey(): Boolean = modifiers.consume(ModifierKey.ALT)

    override fun readShiftKey(): Boolean = false

    override fun readFnKey(): Boolean = false

    /** Enter as text: keyboards based on the AOSP one send a line feed, which the view turns into CR. */
    override fun onCodePoint(codePoint: Int, ctrlDown: Boolean, session: TerminalSession?): Boolean =
        codePoint == CARRIAGE_RETURN && restartIfFinished(session)

    /** The session prints "[Process completed - press Enter]" when its shell exits. */
    private fun restartIfFinished(session: TerminalSession?): Boolean {
        if (session == null || session.isRunning) return false
        onFinishedSessionEnter(session)
        return true
    }

    override fun onEmulatorSet() = onEmulatorSet.invoke()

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
        const val CARRIAGE_RETURN = 13
    }
}
