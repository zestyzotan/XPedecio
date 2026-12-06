package hu.bme.aut.android.xpedicio.domain

import hu.bme.aut.android.xpedicio.data.Habit
import hu.bme.aut.android.xpedicio.model.ReminderMode
import java.time.LocalDateTime
import java.time.LocalTime

/** When a habit's reminders go off, for each of its reminder modes. */
object ReminderPlan {

    /** The intervals offered for repeating reminders, in minutes; any other can be typed in. */
    val INTERVAL_OPTIONS = listOf(30, 60, 120, 180, 240)
    const val DEFAULT_INTERVAL_MINUTES = 120

    /** The shortest and longest interval that can be typed in, in minutes. */
    val INTERVAL_RANGE = 5..12 * 60

    /** A cap, so a tiny interval cannot flood the day. */
    private const val MAX_PER_DAY = 48

    /**
     * The times of day the reminder goes off, in order. Empty without a reminder. A repeating
     * reminder whose end is not after its start goes off once, at the start.
     */
    fun timesOfDay(
        mode: ReminderMode,
        time: LocalTime?,
        endTime: LocalTime?,
        intervalMinutes: Int,
        times: List<LocalTime>,
    ): List<LocalTime> = when (mode) {
        ReminderMode.ONCE -> listOfNotNull(time)
        ReminderMode.INTERVAL -> {
            if (time == null) {
                emptyList()
            } else if (endTime == null || !endTime.isAfter(time) || intervalMinutes <= 0) {
                listOf(time)
            } else {
                generateSequence(time) { previous ->
                    val next = previous.plusMinutes(intervalMinutes.toLong())
                    // Stops at the end time, and when the time would wrap past midnight.
                    if (next.isAfter(endTime) || !next.isAfter(previous)) null else next
                }.take(MAX_PER_DAY).toList()
            }
        }
        ReminderMode.TIMES -> times.distinct().sorted()
    }

    fun timesOfDay(habit: Habit): List<LocalTime> = timesOfDay(
        mode = habit.reminderMode,
        time = habit.reminderTime,
        endTime = habit.reminderEndTime,
        intervalMinutes = habit.reminderIntervalMinutes,
        times = habit.reminderTimes,
    )

    /**
     * The first reminder after [now] on a day the habit is due, or null if it has none. Looks
     * a week ahead, which always reaches one of the habit's days.
     */
    fun next(habit: Habit, now: LocalDateTime): LocalDateTime? {
        val times = timesOfDay(habit)
        if (times.isEmpty()) return null
        for (daysAhead in 0L..7L) {
            val date = now.toLocalDate().plusDays(daysAhead)
            if (!habit.isScheduledOn(date)) continue
            times.map { date.atTime(it) }.firstOrNull { it.isAfter(now) }?.let { return it }
        }
        return null
    }
}
