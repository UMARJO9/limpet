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

        assertFalse(keys.isActive(Modifier.CTRL))
        assertFalse(keys.isActive(Modifier.ALT))
        assertFalse(keys.consume(Modifier.CTRL))
    }

    @Test
    fun pressedModifierAppliesOnceThenReleases() {
        val keys = ModifierKeys()
        keys.toggle(Modifier.CTRL)

        assertTrue(keys.isActive(Modifier.CTRL))
        assertTrue(keys.consume(Modifier.CTRL))
        assertFalse(keys.isActive(Modifier.CTRL))
        assertFalse(keys.consume(Modifier.CTRL))
    }

    @Test
    fun pressingTwiceReleases() {
        val keys = ModifierKeys()
        keys.toggle(Modifier.ALT)
        keys.toggle(Modifier.ALT)

        assertFalse(keys.consume(Modifier.ALT))
    }

    @Test
    fun ctrlAndAltAreIndependent() {
        val keys = ModifierKeys()
        keys.toggle(Modifier.CTRL)
        keys.toggle(Modifier.ALT)

        assertTrue(keys.consume(Modifier.ALT))
        assertTrue(keys.isActive(Modifier.CTRL))
        assertTrue(keys.consume(Modifier.CTRL))
    }

    @Test
    fun clearReleasesBoth() {
        val keys = ModifierKeys()
        keys.toggle(Modifier.CTRL)
        keys.toggle(Modifier.ALT)
        keys.clear()

        assertFalse(keys.isActive(Modifier.CTRL))
        assertFalse(keys.isActive(Modifier.ALT))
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

        assertEquals(listOf(Modifier.CTRL, Modifier.ALT), toggles)
    }

    @Test
    fun labelsAreUnique() {
        val labels = keys.map { it.label }

        assertEquals(labels.size, labels.toSet().size)
    }
}
