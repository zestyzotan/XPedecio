package hu.bme.aut.android.xpedicio.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sadistic mode: wakes [NagReceiver] a few times a day to tease the user about unfinished
 * habits. Only one alarm is pending at a time; each run schedules the next one. The alarms
 * are inexact, since a taunt a few minutes late does no harm.
 */
@Singleton
class NagScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    /** Sets the alarm for the next of [NAG_TIMES], replacing any pending one. */
    fun scheduleNext(now: LocalDateTime = LocalDateTime.now()) {
        val next = nextNagTime(now)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            pendingIntent(),
        )
    }

    fun cancel() {
        alarmManager.cancel(pendingIntent())
    }

    private fun pendingIntent(): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, NagReceiver::class.java).setAction(ReminderConstants.ACTION_NAG),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    companion object {
        /** When the app checks on the user. */
        val NAG_TIMES: List<LocalTime> = listOf(
            LocalTime.of(10, 0),
            LocalTime.of(13, 0),
            LocalTime.of(16, 0),
            LocalTime.of(19, 0),
            LocalTime.of(21, 30),
        )
        private const val REQUEST_CODE = 0x5AD

        /** The first of [NAG_TIMES] after [now]: later today, or else tomorrow's first. */
        fun nextNagTime(now: LocalDateTime): LocalDateTime =
            NAG_TIMES
                .map { now.toLocalDate().atTime(it) }
                .firstOrNull { it.isAfter(now) }
                ?: now.toLocalDate().plusDays(1).atTime(NAG_TIMES.first())
    }
}
