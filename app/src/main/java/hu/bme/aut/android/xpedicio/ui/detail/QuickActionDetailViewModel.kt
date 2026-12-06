package hu.bme.aut.android.xpedicio.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.xpedicio.data.QuickAction
import hu.bme.aut.android.xpedicio.data.QuickActionRepository
import hu.bme.aut.android.xpedicio.domain.currentDate
import hu.bme.aut.android.xpedicio.ui.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class QuickActionDetailUiState(
    val action: QuickAction? = null,
    val todayCount: Int = 0,
    val totalCount: Int = 0,
    /** Signed sum of all XP given (or taken) by the action. */
    val totalXp: Int = 0,
    /** Presses per day over the last [averageDays] days. */
    val dailyAverage: Float = 0f,
    /**
     * [AVERAGE_DAYS], or fewer if the first press was more recent, so a new action is not
     * averaged over days before it was used.
     */
    val averageDays: Int = AVERAGE_DAYS,
    val countsByDate: Map<LocalDate, Int> = emptyMap(),
    val today: LocalDate = LocalDate.now(),
)

private const val AVERAGE_DAYS = 30

/** Counts the presses of the quick action opened. */
@HiltViewModel
class QuickActionDetailViewModel @Inject constructor(
    repository: QuickActionRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val actionId: Long =
        savedStateHandle.get<Long>(Routes.ARG_ACTION_ID) ?: Routes.NO_ACTION_ID

    val uiState: StateFlow<QuickActionDetailUiState> =
        combine(
            repository.observeAction(actionId),
            repository.observeLogs(actionId),
            currentDate(),
        ) { action, logs, today ->
            if (action == null) return@combine QuickActionDetailUiState()
            val counts = logs.groupingBy { it.date }.eachCount()
            val firstPress = counts.keys.minOrNull() ?: today
            val days = (ChronoUnit.DAYS.between(firstPress, today) + 1)
                .coerceIn(1, AVERAGE_DAYS.toLong())
            val averageFrom = today.minusDays(days - 1)
            val recent = counts.filterKeys { !it.isBefore(averageFrom) }.values.sum()
            QuickActionDetailUiState(
                action = action,
                todayCount = counts[today] ?: 0,
                totalCount = logs.size,
                totalXp = logs.sumOf { it.earnedXp },
                dailyAverage = recent.toFloat() / days,
                averageDays = days.toInt(),
                countsByDate = counts,
                today = today,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = QuickActionDetailUiState(),
        )
}
