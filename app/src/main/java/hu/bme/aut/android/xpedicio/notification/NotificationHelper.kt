package hu.bme.aut.android.xpedicio.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import hu.bme.aut.android.xpedicio.MainActivity
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.data.Habit
import javax.inject.Inject
import javax.inject.Singleton

/** Creates the notification channels and posts habit reminders and sadistic mode taunts. */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val notificationManager =
        context.getSystemService(NotificationManager::class.java)

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ReminderConstants.CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.reminder_channel_desc)
            }
            notificationManager.createNotificationChannel(channel)
            notificationManager.createNotificationChannel(
                NotificationChannel(
                    ReminderConstants.NAG_CHANNEL_ID,
                    context.getString(R.string.nag_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply { description = context.getString(R.string.nag_channel_desc) },
            )
        }
    }

    /** Sadistic mode: teases the user about [habit], one of the [left] habits still open today. */
    fun showNag(habit: Habit, left: Int) {
        val id = ReminderConstants.NAG_NOTIFICATION_ID
        val titles = context.resources.getStringArray(R.array.taunt_notification_titles)
        val texts = context.resources.getStringArray(R.array.taunt_notifications)
        val text = texts.random().format(habit.name, left)

        val contentIntent = PendingIntent.getActivity(
            context,
            id,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val doneIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderConstants.ACTION_DONE
            putExtra(ReminderConstants.EXTRA_HABIT_ID, habit.id)
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context,
            id xor 0x5000,
            doneIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(context, ReminderConstants.NAG_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_reminder)
            .setContentTitle(titles.random())
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .addAction(
                R.drawable.ic_reminder,
                context.getString(R.string.nag_action_done, habit.name),
                donePendingIntent,
            )
            .build()
        notificationManager.notify(id, notification)
    }

    fun cancelNag() {
        notificationManager.cancel(ReminderConstants.NAG_NOTIFICATION_ID)
    }

    fun showReminder(habit: Habit) {
        val notificationId = ReminderConstants.notificationId(habit.id)

        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val doneIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderConstants.ACTION_DONE
            putExtra(ReminderConstants.EXTRA_HABIT_ID, habit.id)
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId xor 0x5000,
            doneIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(context, ReminderConstants.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_reminder)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(habit.name)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .addAction(
                R.drawable.ic_reminder,
                context.getString(R.string.action_done),
                donePendingIntent,
            )
            .build()

        notificationManager.notify(notificationId, notification)
    }

    fun cancel(habitId: Long) {
        notificationManager.cancel(ReminderConstants.notificationId(habitId))
    }
}
