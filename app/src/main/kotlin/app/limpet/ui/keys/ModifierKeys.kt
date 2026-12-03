package app.limpet.ui.keys

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Sticky Ctrl and Alt of the extra keys row. A pressed modifier applies to the next key typed,
 * from the row or from the on-screen keyboard, and is released when the terminal reads it.
 * The state is observable by Compose, so the buttons show which modifiers are on.
 */
class ModifierKeys {

    private var ctrl by mutableStateOf(false)
    private var alt by mutableStateOf(false)

    fun isActive(modifier: ModifierKey): Boolean = when (modifier) {
        ModifierKey.CTRL -> ctrl
        ModifierKey.ALT -> alt
    }

    /** Turns [modifier] on, or off again if it was on. */
    fun toggle(modifier: ModifierKey) {
        when (modifier) {
            ModifierKey.CTRL -> ctrl = !ctrl
            ModifierKey.ALT -> alt = !alt
        }
    }

    /** Whether [modifier] applies to the key being typed; releases it. */
    fun consume(modifier: ModifierKey): Boolean {
        val active = isActive(modifier)
        if (active) toggle(modifier)
        return active
    }

    fun clear() {
        ctrl = false
        alt = false
    }
}
