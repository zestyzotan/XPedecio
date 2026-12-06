package hu.bme.aut.android.xpedicio.notification

/** Channel ids, intent actions and notification ids shared by the notification classes. */
object ReminderConstants {
    const val CHANNEL_ID = "habit_reminders"
    const val NAG_CHANNEL_ID = "sadistic_mode"
    const val ACTION_NAG = "hu.bme.aut.android.xpedicio.action.NAG"

    /** The sadistic mode taunt; there is at most one at a time. */
    const val NAG_NOTIFICATION_ID = Int.MAX_VALUE - 1
    const val ACTION_SHOW = "hu.bme.aut.android.xpedicio.action.SHOW_REMINDER"
    const val ACTION_DONE = "hu.bme.aut.android.xpedicio.action.COMPLETE_HABIT"
    const val EXTRA_HABIT_ID = "extra_habit_id"
    const val NO_HABIT_ID = -1L

    fun notificationId(habitId: Long): Int = habitId.toInt()
}
