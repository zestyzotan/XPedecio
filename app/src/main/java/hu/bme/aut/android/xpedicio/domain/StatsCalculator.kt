package hu.bme.aut.android.xpedicio.domain

import java.time.DayOfWeek
import java.time.LocalDate

/** Completion rates of a habit, counting only the days it was scheduled. */
object StatsCalculator {

    fun completionRate(
        activeDays: Set<DayOfWeek>,
        createdAt: LocalDate,
        completedDates: Set<LocalDate>,
        from: LocalDate,
        to: LocalDate,
    ): Float {
        if (activeDays.isEmpty()) return 0f
        var scheduled = 0
        var completed = 0
        var day = maxOf(from, createdAt)
        while (!day.isAfter(to)) {
            if (day.dayOfWeek in activeDays) {
                scheduled++
                if (day in completedDates) completed++
            }
            day = day.plusDays(1)
        }
        return if (scheduled == 0) 0f else completed.toFloat() / scheduled
    }

    fun weeklyRate(
        activeDays: Set<DayOfWeek>,
        createdAt: LocalDate,
        completedDates: Set<LocalDate>,
        today: LocalDate,
    ): Float = completionRate(activeDays, createdAt, completedDates, today.minusDays(6), today)

    fun monthlyRate(
        activeDays: Set<DayOfWeek>,
        createdAt: LocalDate,
        completedDates: Set<LocalDate>,
        today: LocalDate,
    ): Float = completionRate(activeDays, createdAt, completedDates, today.minusDays(29), today)
}
