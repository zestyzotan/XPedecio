package hu.bme.aut.android.xpedicio.domain

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Streaks of a habit: scheduled days completed in a row. Days the habit is not scheduled on
 * neither break nor extend a streak.
 */
object StreakCalculator {

    fun currentStreak(
        activeDays: Set<DayOfWeek>,
        createdAt: LocalDate,
        completedDates: Set<LocalDate>,
        onDate: LocalDate,
    ): Int {
        if (activeDays.isEmpty()) return 0
        var streak = 0
        var day = onDate
        while (!day.isBefore(createdAt)) {
            if (day.dayOfWeek in activeDays) {
                if (day in completedDates) streak++ else break
            }
            day = day.minusDays(1)
        }
        return streak
    }

    fun longestStreak(
        activeDays: Set<DayOfWeek>,
        createdAt: LocalDate,
        completedDates: Set<LocalDate>,
        until: LocalDate,
    ): Int {
        if (activeDays.isEmpty()) return 0
        var longest = 0
        var running = 0
        var day = createdAt
        while (!day.isAfter(until)) {
            if (day.dayOfWeek in activeDays) {
                if (day in completedDates) {
                    running++
                    if (running > longest) longest = running
                } else {
                    running = 0
                }
            }
            day = day.plusDays(1)
        }
        return longest
    }
}
