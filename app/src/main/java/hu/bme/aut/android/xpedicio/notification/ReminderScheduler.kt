package hu.bme.aut.android.xpedicio.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import hu.bme.aut.android.xpedicio.data.Habit
import hu.bme.aut.android.xpedicio.domain.ReminderPlan
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps one alarm per habit, set for its next reminder (see [ReminderPlan]): exact if the app
 * may use exact alarms, otherwise inexact. Each alarm plans the next one when it fires.
 */
@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    /** Sets the alarm for the habit's next reminder, or cancels it if there is none. */
    fun schedule(habit: Habit) {
        val next = ReminderPlan.next(habit, LocalDateTime.now())
        if (next == null) {
            cancel(habit.id)
            return
        }
        val triggerAtMillis = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val pendingIntent = showPendingIntent(habit.id)

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        }
    }

    fun cancel(habitId: Long) {
        alarmManager.cancel(showPendingIntent(habitId))
    }

    private fun showPendingIntent(habitId: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderConstants.ACTION_SHOW
            putExtra(ReminderConstants.EXTRA_HABIT_ID, habitId)
        }
        return PendingIntent.getBroadcast(
            context,
            habitId.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
