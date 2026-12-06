package hu.bme.aut.android.xpedicio.domain

/** Keeps the user-defined order of habits. */
object HabitOrdering {

    /**
     * Merges a reordered subset of habits back into the full ordering. The Today screen only
     * shows the habits due today, so reordering them must leave every other habit in place:
     * the slots occupied by the subset are refilled with the subset's new order.
     *
     * @param fullOrder every habit id in its current order
     * @param reorderedSubset the ids that were reordered, in their new order
     */
    fun merge(fullOrder: List<Long>, reorderedSubset: List<Long>): List<Long> {
        val subset = reorderedSubset.toSet()
        val replacements = reorderedSubset.iterator()
        val merged = fullOrder.map { id -> if (id in subset) replacements.next() else id }
        val missing = reorderedSubset.filter { it !in fullOrder }
        return merged + missing
    }
}
