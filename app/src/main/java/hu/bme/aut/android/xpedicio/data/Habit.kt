package hu.bme.aut.android.xpedicio.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import hu.bme.aut.android.xpedicio.domain.ReminderPlan
import hu.bme.aut.android.xpedicio.model.Category
import hu.bme.aut.android.xpedicio.model.ReminderMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** A habit the user wants to do on the [activeDays] of every week. */
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val iconKey: String,
    /**
     * The habit's categories (at least one). Stored in the original `category` column as a
     * comma-separated list, so habits saved with a single category remain readable.
     */
    @ColumnInfo(name = "category")
    val categories: Set<Category>,
    /** XP for one completion before the streak bonus, chosen by the user. */
    val baseXp: Int,
    val activeDays: Set<DayOfWeek>,
    /**
     * The reminder's time, or null without a reminder: for [ReminderMode.INTERVAL] its start,
     * for [ReminderMode.TIMES] the earliest of [reminderTimes].
     */
    val reminderTime: LocalTime? = null,
    val createdAt: LocalDate = LocalDate.now(),
    /** Position of the habit in the user-defined list order (smaller comes first). */
    @ColumnInfo(defaultValue = "0")
    val sortOrder: Int = 0,
    val reminderMode: ReminderMode = ReminderMode.ONCE,
    /** Where repeating reminders stop. */
    val reminderEndTime: LocalTime? = null,
    /** The time between repeating reminders. */
    val reminderIntervalMinutes: Int = ReminderPlan.DEFAULT_INTERVAL_MINUTES,
    /** The times of a [ReminderMode.TIMES] reminder. */
    val reminderTimes: List<LocalTime> = emptyList(),
) {
    fun isScheduledOn(date: LocalDate): Boolean = date.dayOfWeek in activeDays
}
