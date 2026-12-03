package app.limpet.ui.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import app.limpet.session.SessionHolder
import app.limpet.session.SessionUiListener
import com.termux.terminal.TerminalSession
import com.termux.terminal.TextStyle
import com.termux.view.TerminalView

/** Font size range in sp; the same steps as Termux. */
private const val DEFAULT_TEXT_SIZE_SP = 12
private const val MIN_TEXT_SIZE_SP = 6
private const val MAX_TEXT_SIZE_SP = 42

/** Full-screen terminal showing the current session of [holder]. */
@Composable
fun TerminalScreen(holder: SessionHolder, modifier: Modifier = Modifier) {
    val session = remember(holder) { holder.currentOrNew() }
    var textSizeSp by rememberSaveable { mutableIntStateOf(DEFAULT_TEXT_SIZE_SP) }
    val density = LocalDensity.current
    fun textSizePx(sizeSp: Int): Int = with(density) { sizeSp.sp.roundToPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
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
                            onTextSizeStep = { step ->
                                textSizeSp = (textSizeSp + step).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
                                setTextSize(textSizePx(textSizeSp))
                            },
                            onEmulatorSet = { syncBackgroundWithEmulator() },
                        ),
                    )
                    setTextSize(textSizePx(textSizeSp))
                    holder.client.uiListener = ViewUpdater(this)
                    attachSession(session)
                    requestFocus()
                }
            },
            onRelease = { holder.client.uiListener = null },
        )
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

/** Forwards session events to the view. */
private class ViewUpdater(private val view: TerminalView) : SessionUiListener {
    override fun onScreenChanged() = view.onScreenUpdated()

    override fun onColorsChanged() {
        view.syncBackgroundWithEmulator()
        view.onScreenUpdated()
    }

    override fun onSessionFinished(session: TerminalSession) = view.onScreenUpdated()

    override fun onCursorStateChanged(visible: Boolean) {
        view.setTerminalCursorBlinkerState(visible, true)
    }
}
