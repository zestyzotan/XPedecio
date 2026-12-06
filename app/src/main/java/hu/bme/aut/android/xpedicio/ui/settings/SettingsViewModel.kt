package hu.bme.aut.android.xpedicio.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.xpedicio.data.AppSettings
import hu.bme.aut.android.xpedicio.data.DemoDataSeeder
import hu.bme.aut.android.xpedicio.data.HabitRepository
import hu.bme.aut.android.xpedicio.data.SettingsRepository
import hu.bme.aut.android.xpedicio.data.ThemeMode
import hu.bme.aut.android.xpedicio.model.ColorTheme
import hu.bme.aut.android.xpedicio.notification.NagScheduler
import hu.bme.aut.android.xpedicio.notification.Nagger
import hu.bme.aut.android.xpedicio.notification.NotificationHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * Reads and changes the settings; turning sadistic mode on or off also plans or cancels
 * its alarms.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val demoDataSeeder: DemoDataSeeder,
    private val nagScheduler: NagScheduler,
    private val nagger: Nagger,
    private val notificationHelper: NotificationHelper,
    private val habitRepository: HabitRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings(),
    )

    /**
     * The stored settings, or null until they are read. The activity waits for them, so the
     * app does not start in the default theme and then animate over to the saved one.
     */
    val loadedSettings: StateFlow<AppSettings?> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
    )

    fun onThemeModeChange(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun onColorThemeChange(theme: ColorTheme) {
        viewModelScope.launch { repository.setColorTheme(theme) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { repository.setOnboardingCompleted(true) }
    }

    /** Shows the first-launch tutorial again. */
    fun replayOnboarding() {
        viewModelScope.launch { repository.setOnboardingCompleted(false) }
    }

    fun onSadisticModeChange(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSadisticMode(enabled)
            if (enabled) {
                nagScheduler.scheduleNext()
            } else {
                nagScheduler.cancel()
                notificationHelper.cancelNag()
            }
        }
    }

    /** Developer option: lets the level card on Profile preview every tier's effects. */
    fun onLevelEffectPreviewChange(enabled: Boolean) {
        viewModelScope.launch { repository.setLevelEffectPreview(enabled) }
    }

    /**
     * Developer option: shows a habit reminder right away, for one of today's unfinished
     * habits, or the first habit if none is left.
     */
    fun remindNow() {
        viewModelScope.launch {
            val today = LocalDate.now()
            val done = habitRepository.getCompletionsOnDate(today).mapNotNull { it.habitId }.toSet()
            val habits = habitRepository.getAllHabits()
            val habit = habits.firstOrNull { it.isScheduledOn(today) && it.id !in done }
                ?: habits.firstOrNull()
                ?: return@launch
            notificationHelper.showReminder(habit)
        }
    }

    /** Developer option: sends a sadistic mode taunt right away. */
    fun nagNow() {
        viewModelScope.launch { nagger.nagIfDue(force = true) }
    }

    fun onNotificationsChange(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
            if (!enabled) notificationHelper.cancelNag()
        }
    }

    /** Replaces all data with demo data (hidden developer option), then calls [onDone]. */
    fun loadDemoData(onDone: () -> Unit) {
        viewModelScope.launch {
            demoDataSeeder.seed()
            onDone()
        }
    }
}
