package hu.bme.aut.android.xpedicio.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.xpedicio.data.Habit
import hu.bme.aut.android.xpedicio.data.HabitRepository
import hu.bme.aut.android.xpedicio.domain.StatsCalculator
import hu.bme.aut.android.xpedicio.domain.StreakCalculator
import hu.bme.aut.android.xpedicio.domain.currentDate
import hu.bme.aut.android.xpedicio.ui.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class HabitDetailUiState(
    val habit: Habit? = null,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val weeklyRate: Float = 0f,
    val monthlyRate: Float = 0f,
    val completedDates: Set<LocalDate> = emptySet(),
    val today: LocalDate = LocalDate.now(),
)

/** Computes the streaks and completion rates of the habit opened. */
@HiltViewModel
class HabitDetailViewModel @Inject constructor(
    private val repository: HabitRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val habitId: Long =
        savedStateHandle.get<Long>(Routes.ARG_HABIT_ID) ?: Routes.NO_HABIT_ID

    val uiState: StateFlow<HabitDetailUiState> =
        combine(
            repository.observeHabit(habitId),
            repository.observeCompletionsForHabit(habitId),
            currentDate(),
        ) { habit, completions, today ->
            if (habit == null) {
                HabitDetailUiState()
            } else {
                val dates = completions.map { it.date }.toSet()
                val streakAnchor =
                    if (habit.isScheduledOn(today) && today !in dates) today.minusDays(1) else today

                HabitDetailUiState(
                    habit = habit,
                    currentStreak = StreakCalculator.currentStreak(
                        habit.activeDays, habit.createdAt, dates, streakAnchor,
                    ),
                    longestStreak = StreakCalculator.longestStreak(
                        habit.activeDays, habit.createdAt, dates, today,
                    ),
                    weeklyRate = StatsCalculator.weeklyRate(
                        habit.activeDays, habit.createdAt, dates, today,
                    ),
                    monthlyRate = StatsCalculator.monthlyRate(
                        habit.activeDays, habit.createdAt, dates, today,
                    ),
                    completedDates = dates,
                    today = today,
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HabitDetailUiState(),
        )
}
