package hu.bme.aut.android.xpedicio.data

import androidx.room.withTransaction
import hu.bme.aut.android.xpedicio.domain.StreakCalculator
import hu.bme.aut.android.xpedicio.domain.XpCalculator
import hu.bme.aut.android.xpedicio.model.Category
import hu.bme.aut.android.xpedicio.notification.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Hidden developer helper: replaces every habit, quick action and their history with a believable
 * four months of use, for trying the app out and for the demo video. The history is generated
 * with a fixed seed, so it looks the same every time (relative to today).
 */
@Singleton
class DemoDataSeeder @Inject constructor(
    private val database: XPedicioDatabase,
    private val habitDao: HabitDao,
    private val completionDao: CompletionDao,
    private val quickActionDao: QuickActionDao,
    private val reminderScheduler: ReminderScheduler,
) {
    private class DemoHabit(
        val name: String,
        val iconKey: String,
        val categories: Set<Category>,
        val baseXp: Int,
        val activeDays: Set<DayOfWeek>,
        /** Scheduled days completed in a row up to yesterday. */
        val streak: Int,
        /** Chance of a completion on the scheduled days before the streak. */
        val rate: Double,
        val doneToday: Boolean = false,
        val reminderTime: LocalTime? = null,
    )

    private class DemoAction(
        val name: String,
        val iconKey: String,
        val categories: Set<Category>,
        val baseXp: Int,
        val isPositive: Boolean,
        /** Presses per day are drawn from this range. */
        val perDay: IntRange,
    )

    private val everyDay = DayOfWeek.entries.toSet()
    private val weekdays = setOf(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY)

    private val habits = listOf(
        DemoHabit("Reggeli futás", "run", setOf(Category.BODY), 20,
            setOf(MONDAY, WEDNESDAY, FRIDAY, SUNDAY), streak = 6, rate = 0.75),
        DemoHabit("2 liter víz", "water", setOf(Category.BODY), 5,
            everyDay, streak = 14, rate = 0.8, reminderTime = LocalTime.of(20, 0)),
        DemoHabit("Olvasás 30 percet", "book", setOf(Category.MIND), 10,
            everyDay, streak = 9, rate = 0.7),
        DemoHabit("Meditáció", "meditation", setOf(Category.SOUL), 10,
            everyDay, streak = 21, rate = 0.65, doneToday = true),
        DemoHabit("Angol szavak", "language", setOf(Category.MIND), 15,
            weekdays, streak = 3, rate = 0.6),
        DemoHabit("Gitározás", "music", setOf(Category.CREATIVITY), 15,
            setOf(TUESDAY, THURSDAY, SATURDAY), streak = 4, rate = 0.7),
        DemoHabit("Edzőterem", "fitness", setOf(Category.BODY), 25,
            setOf(TUESDAY, THURSDAY, SATURDAY), streak = 5, rate = 0.8),
        DemoHabit("Családi telefon", "call", setOf(Category.SOCIAL, Category.SOUL), 10,
            setOf(SUNDAY), streak = 2, rate = 0.85),
    )

    private val actions = listOf(
        DemoAction("Pohár víz", "water", setOf(Category.BODY), 2, true, 2..6),
        DemoAction("Lépcső a lift helyett", "walk", setOf(Category.BODY), 3, true, 0..3),
        DemoAction("Kedves gesztus", "volunteer", setOf(Category.SOCIAL), 5, true, 0..1),
        DemoAction("Rajzolás 10 percet", "draw", setOf(Category.CREATIVITY), 4, true, 0..2),
        DemoAction("Dohányzás", "smoking", setOf(Category.BODY), 15, false, 0..2),
    )

    suspend fun seed(today: LocalDate = LocalDate.now()) = withContext(Dispatchers.IO) {
        habitDao.getAll().forEach { reminderScheduler.cancel(it.id) }
        database.clearAllTables()

        val random = Random(42)
        val start = today.minusDays(HISTORY_DAYS)
        val seeded = database.withTransaction {
            val inserted = habits.mapIndexed { index, demo ->
                val habit = Habit(
                    name = demo.name,
                    iconKey = demo.iconKey,
                    categories = demo.categories,
                    baseXp = demo.baseXp,
                    activeDays = demo.activeDays,
                    reminderTime = demo.reminderTime,
                    createdAt = start,
                    sortOrder = index,
                )
                val id = habitDao.insert(habit)
                insertCompletions(habit.copy(id = id), demo, today, random)
                habit.copy(id = id)
            }
            actions.forEachIndexed { index, demo ->
                val action = QuickAction(
                    name = demo.name,
                    iconKey = demo.iconKey,
                    categories = demo.categories,
                    baseXp = demo.baseXp,
                    isPositive = demo.isPositive,
                    sortOrder = index,
                )
                val id = quickActionDao.insert(action)
                var day = start
                while (!day.isAfter(today)) {
                    repeat(random.nextInt(demo.perDay.first, demo.perDay.last + 1)) {
                        quickActionDao.insertLog(
                            ActionLog(
                                actionId = id,
                                date = day,
                                earnedXp = action.xpPerPress,
                                categories = action.categories,
                            ),
                        )
                    }
                    day = day.plusDays(1)
                }
            }
            inserted
        }
        seeded.filter { it.reminderTime != null }.forEach(reminderScheduler::schedule)
    }

    /** Completes the habit day by day, so each completion gets the XP its streak earned. */
    private suspend fun insertCompletions(
        habit: Habit,
        demo: DemoHabit,
        today: LocalDate,
        random: Random,
    ) {
        val scheduledBeforeToday = generateSequence(today.minusDays(1)) { it.minusDays(1) }
            .takeWhile { !it.isBefore(habit.createdAt) }
            .filter { habit.isScheduledOn(it) }
            .toList()
        val streakDays = scheduledBeforeToday.take(demo.streak).toSet()
        // The scheduled day just before the streak is missed, so the streak is exactly as long.
        val breakDay = scheduledBeforeToday.getOrNull(demo.streak)

        val completedDates = mutableSetOf<LocalDate>()
        var day = habit.createdAt
        while (!day.isAfter(today)) {
            val done = when {
                !habit.isScheduledOn(day) -> false
                day == today -> demo.doneToday
                day in streakDays -> true
                day == breakDay -> false
                else -> random.nextDouble() < demo.rate
            }
            if (done) {
                completedDates += day
                val streak = StreakCalculator.currentStreak(
                    habit.activeDays, habit.createdAt, completedDates, day,
                )
                completionDao.insert(
                    Completion(
                        habitId = habit.id,
                        date = day,
                        earnedXp = XpCalculator.xpForCompletion(habit.baseXp, streak),
                        categories = habit.categories,
                    ),
                )
            }
            day = day.plusDays(1)
        }
    }

    private companion object {
        const val HISTORY_DAYS = 120L
    }
}
