package hu.bme.aut.android.xpedicio.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.xpedicio.data.Habit
import hu.bme.aut.android.xpedicio.data.HabitRepository
import hu.bme.aut.android.xpedicio.data.QuickAction
import hu.bme.aut.android.xpedicio.data.QuickActionRepository
import hu.bme.aut.android.xpedicio.data.SettingsRepository
import hu.bme.aut.android.xpedicio.domain.HabitOrdering
import hu.bme.aut.android.xpedicio.domain.StreakCalculator
import hu.bme.aut.android.xpedicio.domain.XpCalculator
import hu.bme.aut.android.xpedicio.domain.currentDate
import hu.bme.aut.android.xpedicio.notification.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/** A habit due today, as shown on the Today screen. */
data class TodayItem(
    val habit: Habit,
    val completed: Boolean,
    /**
     * The habit's running streak: including today once it is done, otherwise up to yesterday
     * (a streak is not lost until the day is over).
     */
    val streak: Int = 0,
    /** The XP earned today, or, while not yet done, the XP that completing it now would give. */
    val xp: Int = habit.baseXp,
)

/** A quick action and how many times it was pressed today. */
data class QuickActionItem(
    val action: QuickAction,
    val todayCount: Int,
)

/** A quick action was pressed; [logId] lets the press be undone. */
data class ActionPerformed(
    val logId: Long,
    val actionName: String,
    val xp: Int,
)

data class TodayUiState(
    val items: List<TodayItem> = emptyList(),
    val actions: List<QuickActionItem> = emptyList(),
    /** Habits not scheduled for today, listed apart so they can still be opened and edited. */
    val notDueHabits: List<Habit> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    /** Entered by a long press: habits can be reordered, edited and deleted. */
    val isEditMode: Boolean = false,
    /** False until the first data arrives from the database. */
    val isLoaded: Boolean = false,
    /** Sadistic mode: the screen teases the user. */
    val sadisticMode: Boolean = false,
)

/** Builds the Today screen from the habits, completions and quick actions of the current day. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val quickActionRepository: QuickActionRepository,
    private val reminderScheduler: ReminderScheduler,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    /** The day shown; it moves on at midnight even while the screen stays open. */
    private val today: StateFlow<LocalDate> = currentDate().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LocalDate.now(),
    )

    private val editMode = MutableStateFlow(false)

    val uiState: StateFlow<TodayUiState> =
        combine(
            repository.observeHabits(),
            repository.observeAllCompletions(),
            editMode,
            quickActionRepository.observeActions(),
            today.flatMapLatest { date ->
                quickActionRepository.observeCountsOnDate(date).map { date to it }
            },
        ) { habits, allCompletions, isEditMode, actions, (date, counts) ->
            val (dueHabits, notDueHabits) = habits.partition { it.isScheduledOn(date) }
            val datesByHabit = allCompletions.groupBy({ it.habitId }, { it.date })
            val todayXpByHabit = allCompletions
                .filter { it.date == date }
                .associate { it.habitId to it.earnedXp }
            val completedHabitIds = todayXpByHabit.keys
            val countByAction = counts.associate { it.actionId to it.count }
            TodayUiState(
                actions = actions.map { QuickActionItem(it, countByAction[it.id] ?: 0) },
                items = dueHabits.map { habit ->
                    todayItem(
                        habit = habit,
                        today = date,
                        completedDates = datesByHabit[habit.id].orEmpty().toSet(),
                        earnedToday = todayXpByHabit[habit.id],
                    )
                },
                notDueHabits = notDueHabits,
                completedCount = dueHabits.count { it.id in completedHabitIds },
                totalCount = dueHabits.size,
                isEditMode = isEditMode && (habits.isNotEmpty() || actions.isNotEmpty()),
                isLoaded = true,
            )
        }.combine(settingsRepository.settings) { state, settings ->
            state.copy(sadisticMode = settings.sadisticMode)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TodayUiState(),
        )

    private fun todayItem(
        habit: Habit,
        today: LocalDate,
        completedDates: Set<LocalDate>,
        earnedToday: Int?,
    ): TodayItem {
        // Same streak rule as HabitRepository.completeHabit, so the XP shown is the XP given.
        val streakIfDoneToday = StreakCalculator.currentStreak(
            activeDays = habit.activeDays,
            createdAt = habit.createdAt,
            completedDates = completedDates + today,
            onDate = today,
        )
        val completed = earnedToday != null
        return TodayItem(
            habit = habit,
            completed = completed,
            streak = if (completed) streakIfDoneToday else (streakIfDoneToday - 1).coerceAtLeast(0),
            xp = earnedToday ?: XpCalculator.xpForCompletion(habit.baseXp, streakIfDoneToday),
        )
    }

    fun setCompleted(habit: Habit, completed: Boolean) {
        viewModelScope.launch {
            if (completed) repository.completeHabit(habit, today.value)
            else repository.uncompleteHabit(habit.id, today.value)
        }
    }

    private val _performed = Channel<ActionPerformed>(Channel.BUFFERED)

    /** One event per quick action press, for the undo snackbar. */
    val performed: Flow<ActionPerformed> = _performed.receiveAsFlow()

    fun perform(action: QuickAction) {
        viewModelScope.launch {
            val logId = quickActionRepository.perform(action, today.value)
            _performed.send(ActionPerformed(logId, action.name, action.xpPerPress))
        }
    }

    fun undoPerform(logId: Long) {
        viewModelScope.launch { quickActionRepository.undo(logId) }
    }

    fun deleteAction(action: QuickAction) {
        viewModelScope.launch { quickActionRepository.deleteAction(action) }
    }

    fun enterEditMode() {
        editMode.value = true
    }

    fun exitEditMode() {
        editMode.value = false
    }

    /** Saves the new order of today's habits; habits not shown today keep their place. */
    fun reorder(orderedIds: List<Long>) {
        viewModelScope.launch {
            val fullOrder = repository.observeHabits().first().map { it.id }
            repository.updateOrder(HabitOrdering.merge(fullOrder, orderedIds))
        }
    }

    fun delete(habit: Habit) {
        viewModelScope.launch {
            reminderScheduler.cancel(habit.id)
            repository.deleteHabit(habit)
        }
    }
}
