package app.limpet.ui.keys

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModifierKeysTest {

    @Test
    fun modifiersStartReleased() {
        val keys = ModifierKeys()

        assertFalse(keys.isActive(ModifierKey.CTRL))
        assertFalse(keys.isActive(ModifierKey.ALT))
        assertFalse(keys.consume(ModifierKey.CTRL))
    }

    @Test
    fun pressedModifierAppliesOnceThenReleases() {
        val keys = ModifierKeys()
        keys.toggle(ModifierKey.CTRL)

        assertTrue(keys.isActive(ModifierKey.CTRL))
        assertTrue(keys.consume(ModifierKey.CTRL))
        assertFalse(keys.isActive(ModifierKey.CTRL))
        assertFalse(keys.consume(ModifierKey.CTRL))
    }

    @Test
    fun pressingTwiceReleases() {
        val keys = ModifierKeys()
        keys.toggle(ModifierKey.ALT)
        keys.toggle(ModifierKey.ALT)

        assertFalse(keys.consume(ModifierKey.ALT))
    }

    @Test
    fun ctrlAndAltAreIndependent() {
        val keys = ModifierKeys()
        keys.toggle(ModifierKey.CTRL)
        keys.toggle(ModifierKey.ALT)

        assertTrue(keys.consume(ModifierKey.ALT))
        assertTrue(keys.isActive(ModifierKey.CTRL))
        assertTrue(keys.consume(ModifierKey.CTRL))
    }

    @Test
    fun clearReleasesBoth() {
        val keys = ModifierKeys()
        keys.toggle(ModifierKey.CTRL)
        keys.toggle(ModifierKey.ALT)
        keys.clear()

        assertFalse(keys.isActive(ModifierKey.CTRL))
        assertFalse(keys.isActive(ModifierKey.ALT))
    }
}

class ExtraKeysLayoutTest {

    private val keys = ExtraKeysLayout.DEFAULT.flatten()

    @Test
    fun twoRowsOfEightKeys() {
        assertEquals(listOf(8, 8), ExtraKeysLayout.DEFAULT.map { it.size })
    }

    @Test
    fun hasEscTabAndArrows() {
        val codes = keys.filterIsInstance<ExtraKey.Code>().map { it.keyCode }.toSet()

        for (code in listOf(
            KeyEvent.KEYCODE_ESCAPE,
            KeyEvent.KEYCODE_TAB,
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
        )) {
            assertTrue("missing key code $code", code in codes)
        }
    }

    @Test
    fun hasCtrlAndAltOnce() {
        val toggles = keys.filterIsInstance<ExtraKey.Toggle>().map { it.modifier }

        assertEquals(listOf(ModifierKey.CTRL, ModifierKey.ALT), toggles)
    }

    @Test
    fun labelsAreUnique() {
        val labels = keys.map { it.label }

        assertEquals(labels.size, labels.toSet().size)
    }
}
