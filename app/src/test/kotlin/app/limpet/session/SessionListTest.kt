package app.limpet.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionListTest {

    private fun listOf(vararg items: String) = SessionList<String>().apply { items.forEach { add(it) } }

    @Test
    fun emptyListHasNoCurrent() {
        val list = SessionList<String>()

        assertTrue(list.isEmpty())
        assertEquals(-1, list.currentIndex)
        assertNull(list.current)
    }

    @Test
    fun addedItemBecomesCurrent() {
        val list = listOf("a", "b")

        assertEquals("b", list.current)
        assertEquals(1, list.currentIndex)
        assertEquals(kotlin.collections.listOf("a", "b"), list.toList())
    }

    @Test
    fun selectChangesCurrent() {
        val list = listOf("a", "b", "c")
        list.select("a")

        assertEquals("a", list.current)
    }

    @Test(expected = IllegalArgumentException::class)
    fun selectingUnknownItemFails() {
        listOf("a").select("x")
    }

    @Test
    fun removingCurrentSelectsNextOne() {
        val list = listOf("a", "b", "c")
        list.select("b")
        list.remove("b")

        assertEquals("c", list.current)
    }

    @Test
    fun removingCurrentLastSelectsPreviousOne() {
        val list = listOf("a", "b", "c")
        list.remove("c")

        assertEquals("b", list.current)
    }

    @Test
    fun removingItemBeforeCurrentKeepsCurrent() {
        val list = listOf("a", "b", "c")
        list.select("c")
        list.remove("a")

        assertEquals("c", list.current)
        assertEquals(1, list.currentIndex)
    }

    @Test
    fun removingItemAfterCurrentKeepsCurrent() {
        val list = listOf("a", "b", "c")
        list.select("a")
        list.remove("c")

        assertEquals("a", list.current)
    }

    @Test
    fun removingOnlyItemEmptiesList() {
        val list = listOf("a")
        list.remove("a")

        assertTrue(list.isEmpty())
        assertNull(list.current)
    }

    @Test
    fun removingUnknownItemChangesNothing() {
        val list = listOf("a", "b")
        list.remove("x")

        assertEquals(kotlin.collections.listOf("a", "b"), list.toList())
        assertEquals("b", list.current)
    }

    @Test
    fun clearEmptiesList() {
        val list = listOf("a", "b")
        list.clear()

        assertTrue(list.isEmpty())
        assertNull(list.current)
    }
}
