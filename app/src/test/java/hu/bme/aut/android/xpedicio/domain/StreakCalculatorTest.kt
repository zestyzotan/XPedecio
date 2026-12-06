package hu.bme.aut.android.xpedicio.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class StreakCalculatorTest {

    private val everyDay = DayOfWeek.entries.toSet()

    /** A Friday. */
    private val today = LocalDate.of(2026, 12, 4)
    private val longAgo = today.minusDays(100)

    private fun daysBack(vararg days: Long): Set<LocalDate> = days.map { today.minusDays(it) }.toSet()

    @Test
    fun countsConsecutiveDaysUpToToday() {
        val streak = StreakCalculator.currentStreak(everyDay, longAgo, daysBack(0, 1, 2), today)
        assertEquals(3, streak)
    }

    @Test
    fun missedDayBreaksTheStreak() {
        val streak = StreakCalculator.currentStreak(everyDay, longAgo, daysBack(0, 1, 3, 4), today)
        assertEquals(2, streak)
    }

    @Test
    fun openTodayEndsTheStreakAtZero() {
        // The Today screen asks from yesterday until the day is done; from today it is zero.
        val completed = daysBack(1, 2)
        assertEquals(0, StreakCalculator.currentStreak(everyDay, longAgo, completed, today))
        assertEquals(2, StreakCalculator.currentStreak(everyDay, longAgo, completed, today.minusDays(1)))
    }

    @Test
    fun unscheduledDaysAreSkipped() {
        val mondayWednesdayFriday = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
        // Friday, Wednesday and Monday of this week; Tuesday and Thursday do not matter.
        val streak = StreakCalculator.currentStreak(
            mondayWednesdayFriday, longAgo, daysBack(0, 2, 4), today,
        )
        assertEquals(3, streak)
    }

    @Test
    fun streakStopsAtCreationDate() {
        val createdAt = today.minusDays(1)
        val streak = StreakCalculator.currentStreak(everyDay, createdAt, daysBack(0, 1, 2, 3), today)
        assertEquals(2, streak)
    }

    @Test
    fun noActiveDaysMeansNoStreak() {
        assertEquals(0, StreakCalculator.currentStreak(emptySet(), longAgo, daysBack(0, 1), today))
        assertEquals(0, StreakCalculator.longestStreak(emptySet(), longAgo, daysBack(0, 1), today))
    }

    @Test
    fun longestStreakFindsTheLongestRun() {
        val completed = daysBack(0, 1, 5, 6, 7, 8, 10)
        assertEquals(4, StreakCalculator.longestStreak(everyDay, longAgo, completed, today))
    }

    @Test
    fun longestStreakIgnoresDaysAfterUntil() {
        val completed = daysBack(0, 1, 2, 3)
        assertEquals(2, StreakCalculator.longestStreak(everyDay, longAgo, completed, today.minusDays(2)))
    }
}
