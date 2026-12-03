package app.limpet.ui.keys

import android.view.KeyEvent

/** Sticky modifier keys of the extra keys row. */
enum class ModifierKey { CTRL, ALT }

/** A key of the extra keys row. */
sealed interface ExtraKey {
    /** Text on the button. */
    val label: String

    /** An Android key the terminal handles like a hardware key (arrows, Esc, Tab, ...). */
    data class Code(override val label: String, val keyCode: Int) : ExtraKey

    /** A character typed as text. */
    data class Text(val char: Char) : ExtraKey {
        override val label: String get() = char.toString()
    }

    /** A sticky modifier that applies to the next key. */
    data class Toggle(override val label: String, val modifier: ModifierKey) : ExtraKey
}

/** Default layout: two rows of eight keys. */
object ExtraKeysLayout {
    val DEFAULT: List<List<ExtraKey>> = listOf(
        listOf(
            ExtraKey.Code("Esc", KeyEvent.KEYCODE_ESCAPE),
            ExtraKey.Text('/'),
            ExtraKey.Text('-'),
            ExtraKey.Text('|'),
            ExtraKey.Code("Home", KeyEvent.KEYCODE_MOVE_HOME),
            ExtraKey.Code("↑", KeyEvent.KEYCODE_DPAD_UP),
            ExtraKey.Code("End", KeyEvent.KEYCODE_MOVE_END),
            ExtraKey.Code("PgUp", KeyEvent.KEYCODE_PAGE_UP),
        ),
        listOf(
            ExtraKey.Code("Tab", KeyEvent.KEYCODE_TAB),
            ExtraKey.Toggle("Ctrl", ModifierKey.CTRL),
            ExtraKey.Toggle("Alt", ModifierKey.ALT),
            ExtraKey.Text('~'),
            ExtraKey.Code("←", KeyEvent.KEYCODE_DPAD_LEFT),
            ExtraKey.Code("↓", KeyEvent.KEYCODE_DPAD_DOWN),
            ExtraKey.Code("→", KeyEvent.KEYCODE_DPAD_RIGHT),
            ExtraKey.Code("PgDn", KeyEvent.KEYCODE_PAGE_DOWN),
        ),
    )
}
