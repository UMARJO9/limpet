package app.limpet.session

/**
 * Ordered sessions and which one is shown. Holds no Android types, so the selection rules can be
 * unit-tested; [SessionManager] uses it for terminal sessions.
 */
class SessionList<T> {

    private val items = mutableListOf<T>()

    /** Index of the shown item, or -1 when the list is empty. */
    var currentIndex: Int = -1
        private set

    val size: Int get() = items.size

    fun isEmpty(): Boolean = items.isEmpty()

    /** A copy of the items in tab order. */
    fun toList(): List<T> = items.toList()

    val current: T? get() = items.getOrNull(currentIndex)

    operator fun contains(item: T): Boolean = item in items

    /** Appends [item] and makes it current. */
    fun add(item: T) {
        items.add(item)
        currentIndex = items.lastIndex
    }

    /** Makes [item] current. */
    fun select(item: T) {
        val index = items.indexOf(item)
        require(index >= 0) { "Not in the list: $item" }
        currentIndex = index
    }

    /**
     * Removes [item]. If it was current, the item after it becomes current, or the one before it
     * when it was the last. Does nothing if [item] is not in the list.
     */
    fun remove(item: T) {
        val index = items.indexOf(item)
        if (index < 0) return
        items.removeAt(index)
        currentIndex = when {
            items.isEmpty() -> -1
            index < currentIndex -> currentIndex - 1
            index == currentIndex -> minOf(index, items.lastIndex)
            else -> currentIndex
        }
    }

    fun clear() {
        items.clear()
        currentIndex = -1
    }
}
