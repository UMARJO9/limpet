package app.limpet.ui.terminal

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import app.limpet.session.SessionManager
import app.limpet.session.SessionUiListener
import app.limpet.ui.keys.ExtraKey
import app.limpet.ui.keys.ExtraKeysBar
import app.limpet.ui.keys.ModifierKeys
import com.termux.terminal.TerminalSession
import com.termux.terminal.TextStyle
import com.termux.view.TerminalView

/** Font size range in sp; the same steps as Termux. */
private const val DEFAULT_TEXT_SIZE_SP = 12
private const val MIN_TEXT_SIZE_SP = 6
private const val MAX_TEXT_SIZE_SP = 42

/**
 * Full-screen terminal showing the current session of [sessions], with session tabs above it and
 * the extra keys below it.
 */
@Composable
fun TerminalScreen(sessions: SessionManager, modifier: Modifier = Modifier) {
    var textSizeSp by rememberSaveable { mutableIntStateOf(DEFAULT_TEXT_SIZE_SP) }
    val density = LocalDensity.current
    fun textSizePx(sizeSp: Int): Int = with(density) { sizeSp.sp.roundToPx() }
    val terminalView = remember { mutableStateOf<TerminalView?>(null) }
    val modifiers = remember { ModifierKeys() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            SessionTabs(
                sessions = sessions.sessions,
                current = sessions.current,
                onSelect = { sessions.select(it) },
                onNew = { sessions.create() },
            )
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                factory = { context ->
                    TerminalView(context, null).apply {
                        isFocusable = true
                        isFocusableInTouchMode = true
                        // Key input (a hardware keyboard) leaves touch mode, and Android would then
                        // draw its grey focus highlight over the whole terminal.
                        defaultFocusHighlightEnabled = false
                        setTerminalViewClient(
                            ViewClient(
                                view = this,
                                modifiers = modifiers,
                                onTextSizeStep = { step ->
                                    textSizeSp = (textSizeSp + step).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
                                    setTextSize(textSizePx(textSizeSp))
                                },
                                onEmulatorSet = { syncBackgroundWithEmulator() },
                                onFinishedSessionEnter = { sessions.dismissFinished(it) },
                            ),
                        )
                        setTextSize(textSizePx(textSizeSp))
                        sessions.client.uiListener = ViewUpdater(this)
                        attachSession(sessions.currentOrNew())
                        requestFocus()
                        terminalView.value = this
                    }
                },
                // Follows the current session: switching sessions attaches the new one.
                update = { view ->
                    val current = sessions.current
                    if (current != null && view.currentSession !== current) view.attachSession(current)
                },
                onRelease = {
                    sessions.client.uiListener = null
                    terminalView.value = null
                },
            )
            ExtraKeysBar(
                modifiers = modifiers,
                onKey = { key ->
                    if (key is ExtraKey.Toggle) {
                        modifiers.toggle(key.modifier)
                    } else {
                        terminalView.value?.sendExtraKey(key)
                    }
                },
            )
        }
    }
}

/** Types a key of the extra keys row into the terminal. */
private fun TerminalView.sendExtraKey(key: ExtraKey) {
    when (key) {
        is ExtraKey.Code -> {
            onKeyDown(key.keyCode, KeyEvent(KeyEvent.ACTION_DOWN, key.keyCode))
            onKeyUp(key.keyCode, KeyEvent(KeyEvent.ACTION_UP, key.keyCode))
        }
        is ExtraKey.Text ->
            inputCodePoint(TerminalView.KEY_EVENT_SOURCE_VIRTUAL_KEYBOARD, key.char.code, false, false)
        // Modifiers change state only; the view reads them on the next key.
        is ExtraKey.Toggle -> Unit
    }
}

/**
 * The renderer skips cells with the default background, so the view's own background must be the
 * terminal's background color.
 */
private fun TerminalView.syncBackgroundWithEmulator() {
    val colors = mEmulator?.mColors?.mCurrentColors ?: return
    setBackgroundColor(colors[TextStyle.COLOR_INDEX_BACKGROUND])
}

/** Forwards events of the shown session to the view; other sessions update in the background. */
private class ViewUpdater(private val view: TerminalView) : SessionUiListener {
    private fun isShown(session: TerminalSession) = session === view.currentSession

    override fun onScreenChanged(session: TerminalSession) {
        if (isShown(session)) view.onScreenUpdated()
    }

    override fun onColorsChanged(session: TerminalSession) {
        if (!isShown(session)) return
        view.syncBackgroundWithEmulator()
        view.onScreenUpdated()
    }

    override fun onSessionFinished(session: TerminalSession) {
        if (isShown(session)) view.onScreenUpdated()
    }

    override fun onCursorStateChanged(visible: Boolean) {
        view.setTerminalCursorBlinkerState(visible, true)
    }
}
