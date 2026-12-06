package hu.bme.aut.android.xpedicio.domain

import hu.bme.aut.android.xpedicio.data.Habit
import hu.bme.aut.android.xpedicio.model.Category
import hu.bme.aut.android.xpedicio.model.ReminderMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderPlanTest {

    private fun time(hour: Int, minute: Int = 0) = LocalTime.of(hour, minute)

    private fun habit(
        mode: ReminderMode = ReminderMode.ONCE,
        reminderTime: LocalTime? = time(9),
        endTime: LocalTime? = null,
        intervalMinutes: Int = 120,
        times: List<LocalTime> = emptyList(),
        days: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    ) = Habit(
        name = "Test",
        iconKey = "star",
        categories = setOf(Category.BODY),
        baseXp = 10,
        activeDays = days,
        reminderTime = reminderTime,
        reminderMode = mode,
        reminderEndTime = endTime,
        reminderIntervalMinutes = intervalMinutes,
        reminderTimes = times,
    )

    // 2026-12-07 is a Monday.
    private val monday = LocalDate.of(2026, 12, 7)

    @Test
    fun `once a day goes off at its time`() {
        assertEquals(listOf(time(9)), ReminderPlan.timesOfDay(habit()))
    }

    @Test
    fun `no reminder time means no reminders`() {
        assertEquals(emptyList<LocalTime>(), ReminderPlan.timesOfDay(habit(reminderTime = null)))
        assertNull(ReminderPlan.next(habit(reminderTime = null), monday.atTime(8, 0)))
    }

    @Test
    fun `interval reminders run from the start to the end, both included`() {
        val habit = habit(ReminderMode.INTERVAL, time(9), endTime = time(15), intervalMinutes = 120)
        assertEquals(listOf(time(9), time(11), time(13), time(15)), ReminderPlan.timesOfDay(habit))
    }

    @Test
    fun `interval reminders stop before the end when the step does not reach it`() {
        val habit = habit(ReminderMode.INTERVAL, time(9), endTime = time(10, 40), intervalMinutes = 30)
        assertEquals(
            listOf(time(9), time(9, 30), time(10), time(10, 30)),
            ReminderPlan.timesOfDay(habit),
        )
    }

    @Test
    fun `an interval ending before it starts goes off once`() {
        val habit = habit(ReminderMode.INTERVAL, time(20), endTime = time(8))
        assertEquals(listOf(time(20)), ReminderPlan.timesOfDay(habit))
    }

    @Test
    fun `interval reminders do not wrap past midnight`() {
        val habit = habit(ReminderMode.INTERVAL, time(22), endTime = time(23, 59), intervalMinutes = 240)
        assertEquals(listOf(time(22)), ReminderPlan.timesOfDay(habit))
    }

    @Test
    fun `set times are sorted and without duplicates`() {
        val habit = habit(ReminderMode.TIMES, times = listOf(time(20), time(8), time(12, 30), time(8)))
        assertEquals(listOf(time(8), time(12, 30), time(20)), ReminderPlan.timesOfDay(habit))
    }

    @Test
    fun `next is the first time later today`() {
        val habit = habit(ReminderMode.TIMES, times = listOf(time(8), time(12), time(20)))
        assertEquals(monday.atTime(12, 0), ReminderPlan.next(habit, monday.atTime(8, 0)))
        assertEquals(monday.atTime(20, 0), ReminderPlan.next(habit, monday.atTime(12, 0, 1)))
    }

    @Test
    fun `after the last time of the day, next is tomorrow's first`() {
        val habit = habit(ReminderMode.INTERVAL, time(9), endTime = time(13), intervalMinutes = 120)
        assertEquals(monday.plusDays(1).atTime(9, 0), ReminderPlan.next(habit, monday.atTime(13, 0)))
    }

    @Test
    fun `days the habit is not due are skipped`() {
        val habit = habit(days = setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY))
        val next = ReminderPlan.next(habit, LocalDateTime.of(monday, time(10)))
        assertEquals(monday.plusDays(4).atTime(9, 0), next)
    }
}
