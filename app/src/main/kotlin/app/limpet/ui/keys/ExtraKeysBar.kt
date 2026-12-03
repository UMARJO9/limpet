package app.limpet.ui.keys

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BarBackground = Color(0xFF1C1C1C)
private val KeyText = Color(0xFFE0E0E0)

/**
 * Rows of extra keys under the terminal. The keys never take focus, so the terminal keeps the
 * keyboard open.
 *
 * @param modifiers state of Ctrl and Alt; the pressed ones are highlighted
 */
@Composable
fun ExtraKeysBar(
    modifiers: ModifierKeys,
    onKey: (ExtraKey) -> Unit,
    modifier: Modifier = Modifier,
    layout: List<List<ExtraKey>> = ExtraKeysLayout.DEFAULT,
) {
    val activeBackground = MaterialTheme.colorScheme.primary
    val activeText = MaterialTheme.colorScheme.onPrimary
    val view = LocalView.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BarBackground),
    ) {
        for (row in layout) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
            ) {
                for (key in row) {
                    val active = key is ExtraKey.Toggle && modifiers.isActive(key.modifier)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (active) activeBackground else Color.Transparent)
                            .focusProperties { canFocus = false }
                            .clickable {
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                onKey(key)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = key.label,
                            color = if (active) activeText else KeyText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ExtraKeysBarPreview() {
    ExtraKeysBar(modifiers = ModifierKeys().apply { toggle(ModifierKey.CTRL) }, onKey = {})
}
