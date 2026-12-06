package hu.bme.aut.android.xpedicio.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import hu.bme.aut.android.xpedicio.data.HabitRepository
import hu.bme.aut.android.xpedicio.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Alarms do not survive a restart: this plans the habit reminders and the sadistic mode
 * taunts again after the phone boots.
 */
class BootReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun repository(): HabitRepository
        fun scheduler(): ReminderScheduler
        fun nagScheduler(): NagScheduler
        fun settingsRepository(): SettingsRepository
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val dependencies = EntryPointAccessors.fromApplication(
            context.applicationContext,
            Dependencies::class.java,
        )
        val repository = dependencies.repository()
        val scheduler = dependencies.scheduler()

        val pendingResult = goAsync()
        scope.launch {
            try {
                repository.getAllHabits()
                    .filter { it.reminderTime != null }
                    .forEach { scheduler.schedule(it) }
                if (dependencies.settingsRepository().sadisticMode()) {
                    dependencies.nagScheduler().scheduleNext()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
