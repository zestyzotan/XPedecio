package hu.bme.aut.android.xpedicio.notification

import hu.bme.aut.android.xpedicio.data.HabitRepository
import hu.bme.aut.android.xpedicio.data.SettingsRepository
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** Decides whether sadistic mode has something to tease the user about, and does so. */
@Singleton
class Nagger @Inject constructor(
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationHelper: NotificationHelper,
) {
    /**
     * Posts a taunt about one of today's unfinished habits, if sadistic mode and notifications
     * are on and anything is left. With [force] it skips the settings check (developer button).
     * Returns whether sadistic mode is still on, i.e. whether the next nag should be planned.
     */
    suspend fun nagIfDue(force: Boolean = false): Boolean {
        val sadistic = settingsRepository.sadisticMode()
        if (!force && !sadistic) return false
        if (!force && !settingsRepository.notificationsEnabled()) return sadistic

        val today = LocalDate.now()
        val done = habitRepository.getCompletionsOnDate(today).mapNotNull { it.habitId }.toSet()
        val left = habitRepository.getAllHabits()
            .filter { it.isScheduledOn(today) && it.id !in done }
        if (left.isNotEmpty()) notificationHelper.showNag(left.random(), left.size)
        return sadistic
    }
}
