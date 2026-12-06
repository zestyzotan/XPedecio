package hu.bme.aut.android.xpedicio.data

import androidx.room.TypeConverter
import hu.bme.aut.android.xpedicio.model.Category
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Room type converters: category and weekday sets are stored as comma-separated text,
 * dates as epoch days and times as minutes of the day.
 */
class Converters {

    @TypeConverter
    fun categoryToString(category: Category): String = category.name

    @TypeConverter
    fun stringToCategory(value: String): Category = Category.valueOf(value)

    @TypeConverter
    fun categoriesToString(categories: Set<Category>): String =
        categories.sortedBy { it.ordinal }.joinToString(separator = ",") { it.name }

    @TypeConverter
    fun stringToCategories(value: String): Set<Category> =
        if (value.isBlank()) emptySet()
        else value.split(",").map { Category.valueOf(it) }.toSet()

    @TypeConverter
    fun activeDaysToString(days: Set<DayOfWeek>): String =
        days.map { it.value }.sorted().joinToString(separator = ",")

    @TypeConverter
    fun stringToActiveDays(value: String): Set<DayOfWeek> =
        if (value.isBlank()) emptySet()
        else value.split(",").map { DayOfWeek.of(it.toInt()) }.toSet()

    @TypeConverter
    fun localDateToEpochDay(date: LocalDate): Long = date.toEpochDay()

    @TypeConverter
    fun epochDayToLocalDate(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)

    @TypeConverter
    fun localTimeToMinuteOfDay(time: LocalTime?): Int? = time?.toSecondOfDay()?.div(60)

    @TypeConverter
    fun minuteOfDayToLocalTime(minuteOfDay: Int?): LocalTime? =
        minuteOfDay?.let { LocalTime.of(it / 60, it % 60) }

    /** A list of times as minutes of the day, e.g. "480,750". */
    @TypeConverter
    fun timesToString(times: List<LocalTime>): String =
        times.joinToString(separator = ",") { (it.toSecondOfDay() / 60).toString() }

    @TypeConverter
    fun stringToTimes(value: String): List<LocalTime> =
        if (value.isBlank()) emptyList()
        else value.split(",").map { it.toInt().let { m -> LocalTime.of(m / 60, m % 60) } }
}
