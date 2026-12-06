package hu.bme.aut.android.xpedicio.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class HabitOrderingTest {

    @Test
    fun reorderingWholeListReplacesIt() {
        assertEquals(listOf(3L, 1L, 2L), HabitOrdering.merge(listOf(1L, 2L, 3L), listOf(3L, 1L, 2L)))
    }

    @Test
    fun hiddenHabitsKeepTheirPositions() {
        // Habit 2 and 4 are not due today, so only 1, 3 and 5 were reordered.
        val merged = HabitOrdering.merge(listOf(1L, 2L, 3L, 4L, 5L), listOf(5L, 1L, 3L))
        assertEquals(listOf(5L, 2L, 1L, 4L, 3L), merged)
    }

    @Test
    fun unchangedSubsetKeepsOrder() {
        val full = listOf(1L, 2L, 3L, 4L)
        assertEquals(full, HabitOrdering.merge(full, listOf(2L, 4L)))
    }
}
