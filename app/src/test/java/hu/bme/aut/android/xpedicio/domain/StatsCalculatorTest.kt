package hu.bme.aut.android.xpedicio.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class StatsCalculatorTest {

    private val everyDay = DayOfWeek.values().toSet()

    @Test
    fun fullWeekCompletedIsHundredPercent() {
        val today = LocalDate.of(2026, 11, 22)
        val dates = (0..6).map { today.minusDays(it.toLong()) }.toSet()
        val rate = StatsCalculator.weeklyRate(everyDay, today.minusDays(60), dates, today)
        assertEquals(1f, rate, 0.0001f)
    }

    @Test
    fun halfOfWeekCompletedIsFiftyPercent() {
        val today = LocalDate.of(2026, 11, 22)
        val dates = setOf(today, today.minusDays(2), today.minusDays(4), today.minusDays(6))
        val rate = StatsCalculator.weeklyRate(everyDay, today.minusDays(60), dates, today)
        assertEquals(4f / 7f, rate, 0.0001f)
    }

    @Test
    fun onlyScheduledDaysCount() {
        val today = LocalDate.of(2026, 11, 22)
        val mondays = setOf(DayOfWeek.MONDAY)
        val lastMonday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val dates = setOf(lastMonday)
        val rate = StatsCalculator.weeklyRate(mondays, today.minusDays(60), dates, today)
        assertEquals(1f, rate, 0.0001f)
    }

    @Test
    fun noScheduledDaysInWindowIsZero() {
        val today = LocalDate.of(2026, 11, 22)
        val createdInFuture = today.plusDays(10)
        val rate = StatsCalculator.weeklyRate(everyDay, createdInFuture, emptySet(), today)
        assertEquals(0f, rate, 0.0001f)
    }
}
