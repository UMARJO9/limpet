package app.limpet.ui.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.limpet.R

private val StripBackground = Color(0xFF1C1C1C)
private val TabText = Color(0xFFB0B0B0)

/**
 * One tab per session, numbered in order, and a "+" tab that starts a new session. Tabs never
 * take focus, so the terminal keeps the keyboard open.
 */
@Composable
fun <S> SessionTabs(
    sessions: List<S>,
    current: S?,
    onSelect: (S) -> Unit,
    onNew: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeBackground = MaterialTheme.colorScheme.primary
    val activeText = MaterialTheme.colorScheme.onPrimary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .background(StripBackground)
            .horizontalScroll(rememberScrollState()),
    ) {
        sessions.forEachIndexed { index, session ->
            val isCurrent = session === current
            val description = stringResource(R.string.session_tab_description, index + 1)
            Tab(
                label = (index + 1).toString(),
                background = if (isCurrent) activeBackground else Color.Transparent,
                textColor = if (isCurrent) activeText else TabText,
                modifier = Modifier.semantics {
                    contentDescription = description
                    selected = isCurrent
                },
                onClick = { onSelect(session) },
            )
        }
        val newDescription = stringResource(R.string.session_new)
        Tab(
            label = "+",
            background = Color.Transparent,
            textColor = TabText,
            modifier = Modifier.semantics { contentDescription = newDescription },
            onClick = onNew,
        )
    }
}

@Composable
private fun Tab(
    label: String,
    background: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .widthIn(min = 48.dp)
            .fillMaxHeight()
            .background(background)
            .focusProperties { canFocus = false }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, color = textColor, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
    }
}

@Preview
@Composable
private fun SessionTabsPreview() {
    SessionTabs(sessions = listOf("a", "b", "c"), current = "b", onSelect = {}, onNew = {})
}
