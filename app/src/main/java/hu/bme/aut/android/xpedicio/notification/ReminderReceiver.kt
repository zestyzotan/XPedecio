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
import java.time.LocalDate

/**
 * Shows a habit's reminder when its alarm fires (unless it is already done), then plans the
 * next one. Also handles the "Done" button of reminders and taunts.
 */
class ReminderReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun repository(): HabitRepository
        fun scheduler(): ReminderScheduler
        fun notificationHelper(): NotificationHelper
        fun settingsRepository(): SettingsRepository
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra(
            ReminderConstants.EXTRA_HABIT_ID,
            ReminderConstants.NO_HABIT_ID,
        )
        if (habitId == ReminderConstants.NO_HABIT_ID) return

        val dependencies = EntryPointAccessors.fromApplication(
            context.applicationContext,
            Dependencies::class.java,
        )
        val repository = dependencies.repository()
        val scheduler = dependencies.scheduler()
        val notificationHelper = dependencies.notificationHelper()
        val settingsRepository = dependencies.settingsRepository()

        val pendingResult = goAsync()
        scope.launch {
            try {
                val habit = repository.getHabit(habitId) ?: return@launch
                val today = LocalDate.now()
                when (intent.action) {
                    ReminderConstants.ACTION_DONE -> {
                        repository.completeHabit(habit, today)
                        notificationHelper.cancel(habitId)
                        // The same action also serves the sadistic mode taunt.
                        notificationHelper.cancelNag()
                    }

                    else -> {
                        val alreadyCompleted =
                            repository.getCompletionForHabitOnDate(habitId, today) != null
                        if (settingsRepository.notificationsEnabled() &&
                            habit.reminderTime != null &&
                            habit.isScheduledOn(today) &&
                            !alreadyCompleted
                        ) {
                            notificationHelper.showReminder(habit)
                        }
                        scheduler.schedule(habit)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
