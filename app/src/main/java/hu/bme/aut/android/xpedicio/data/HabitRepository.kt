package hu.bme.aut.android.xpedicio.data

import hu.bme.aut.android.xpedicio.domain.StreakCalculator
import hu.bme.aut.android.xpedicio.domain.XpCalculator
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** Habits and their completions. Completing a habit computes the XP from the current streak. */
@Singleton
class HabitRepository @Inject constructor(
    private val habitDao: HabitDao,
    private val completionDao: CompletionDao,
) {
    fun observeHabits(): Flow<List<Habit>> = habitDao.observeAll()

    fun observeHabit(id: Long): Flow<Habit?> = habitDao.observeById(id)

    suspend fun getHabit(id: Long): Habit? = habitDao.getById(id)

    suspend fun getAllHabits(): List<Habit> = habitDao.getAll()

    suspend fun upsertHabit(habit: Habit): Long =
        if (habit.id == 0L) habitDao.insert(habit.copy(sortOrder = habitDao.nextSortOrder()))
        else {
            habitDao.update(habit)
            habit.id
        }

    suspend fun deleteHabit(habit: Habit) = habitDao.delete(habit)

    /** Stores [orderedIds] as the new list order: the first id gets position 0, and so on. */
    suspend fun updateOrder(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id -> habitDao.updateSortOrder(id, index) }
    }

    fun observeCompletionsForHabit(habitId: Long): Flow<List<Completion>> =
        completionDao.observeForHabit(habitId)

    fun observeAllCompletions(): Flow<List<Completion>> = completionDao.observeAll()

    suspend fun getCompletionsOnDate(date: LocalDate): List<Completion> =
        completionDao.getOnDate(date)

    suspend fun getCompletionForHabitOnDate(habitId: Long, date: LocalDate): Completion? =
        completionDao.getForHabitOnDate(habitId, date)

    suspend fun completeHabit(habit: Habit, date: LocalDate) {
        if (completionDao.getForHabitOnDate(habit.id, date) != null) return
        val completedDates = completionDao.getForHabit(habit.id).map { it.date }.toSet() + date
        val streak = StreakCalculator.currentStreak(
            activeDays = habit.activeDays,
            createdAt = habit.createdAt,
            completedDates = completedDates,
            onDate = date,
        )
        val earnedXp = XpCalculator.xpForCompletion(habit.baseXp, streak)
        completionDao.insert(
            Completion(
                habitId = habit.id,
                date = date,
                earnedXp = earnedXp,
                categories = habit.categories,
            ),
        )
    }

    suspend fun uncompleteHabit(habitId: Long, date: LocalDate) =
        completionDao.deleteForHabitOnDate(habitId, date)
}
