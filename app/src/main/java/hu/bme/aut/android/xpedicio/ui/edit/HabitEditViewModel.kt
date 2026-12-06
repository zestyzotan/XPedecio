package hu.bme.aut.android.xpedicio.ui.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.xpedicio.data.Habit
import hu.bme.aut.android.xpedicio.data.HabitRepository
import hu.bme.aut.android.xpedicio.domain.ReminderPlan
import hu.bme.aut.android.xpedicio.model.Category
import hu.bme.aut.android.xpedicio.model.ReminderMode
import hu.bme.aut.android.xpedicio.notification.ReminderScheduler
import hu.bme.aut.android.xpedicio.ui.icons.HabitIcons
import hu.bme.aut.android.xpedicio.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject

data class HabitEditUiState(
    val name: String = "",
    val iconKey: String = HabitIcons.DEFAULT,
    val categories: Set<Category> = setOf(Category.BODY),
    val baseXp: Int = 10,
    val activeDays: Set<DayOfWeek> = DayOfWeek.values().toSet(),
    val reminderEnabled: Boolean = false,
    val reminderMode: ReminderMode = ReminderMode.ONCE,
    /** The time of a once-a-day reminder, and the start of a repeating one. */
    val reminderTime: LocalTime = DEFAULT_REMINDER_TIME,
    val reminderEndTime: LocalTime = DEFAULT_REMINDER_END,
    val reminderIntervalMinutes: Int = ReminderPlan.DEFAULT_INTERVAL_MINUTES,
    val reminderTimes: List<LocalTime> = emptyList(),
    val isEditing: Boolean = false,
    /** False while an existing item is being read; the screen waits instead of flickering. */
    val isLoaded: Boolean = true,
) {
    /** When the reminder would go off each day. */
    val reminderTimesOfDay: List<LocalTime> get() = ReminderPlan.timesOfDay(
        reminderMode, reminderTime, reminderEndTime, reminderIntervalMinutes, reminderTimes,
    )

    /** A repeating reminder must end after it starts; a list of times needs at least one. */
    val isReminderValid: Boolean get() = !reminderEnabled || when (reminderMode) {
        ReminderMode.ONCE -> true
        ReminderMode.INTERVAL -> reminderEndTime.isAfter(reminderTime) &&
            reminderIntervalMinutes in ReminderPlan.INTERVAL_RANGE
        ReminderMode.TIMES -> reminderTimes.isNotEmpty()
    }

    val canSave: Boolean get() =
        name.isNotBlank() && categories.isNotEmpty() && activeDays.isNotEmpty() && isReminderValid
}

private val DEFAULT_REMINDER_TIME: LocalTime = LocalTime.of(9, 0)
private val DEFAULT_REMINDER_END: LocalTime = LocalTime.of(21, 0)

/** Holds the habit form, validates it and saves the habit, updating its reminder alarm. */
@HiltViewModel
class HabitEditViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val reminderScheduler: ReminderScheduler,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val habitId: Long =
        savedStateHandle.get<Long>(Routes.ARG_HABIT_ID) ?: Routes.NO_HABIT_ID

    private var loadedHabit: Habit? = null

    private val _uiState = MutableStateFlow(
        if (habitId == Routes.NO_HABIT_ID) HabitEditUiState()
        else HabitEditUiState(isEditing = true, isLoaded = false),
    )
    val uiState: StateFlow<HabitEditUiState> = _uiState.asStateFlow()

    init {
        if (habitId != Routes.NO_HABIT_ID) {
            viewModelScope.launch {
                repository.getHabit(habitId)?.let { habit ->
                    loadedHabit = habit
                    _uiState.value = HabitEditUiState(
                        name = habit.name,
                        iconKey = habit.iconKey,
                        categories = habit.categories,
                        baseXp = habit.baseXp,
                        activeDays = habit.activeDays,
                        reminderEnabled = habit.reminderTime != null,
                        reminderMode = habit.reminderMode,
                        reminderTime = habit.reminderTime ?: DEFAULT_REMINDER_TIME,
                        reminderEndTime = habit.reminderEndTime ?: DEFAULT_REMINDER_END,
                        reminderIntervalMinutes = habit.reminderIntervalMinutes,
                        reminderTimes = habit.reminderTimes,
                        isEditing = true,
                    )
                }
                _uiState.update { it.copy(isLoaded = true) }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }

    fun onIconChange(key: String) = _uiState.update { it.copy(iconKey = key) }

    fun onToggleCategory(category: Category) = _uiState.update { state ->
        val updated =
            if (category in state.categories) state.categories - category
            else state.categories + category
        state.copy(categories = updated)
    }

    fun onXpChange(xp: Int) = _uiState.update { it.copy(baseXp = xp) }

    fun onToggleDay(day: DayOfWeek) = _uiState.update { state ->
        val updatedDays =
            if (day in state.activeDays) state.activeDays - day else state.activeDays + day
        state.copy(activeDays = updatedDays)
    }

    /** Turns on a once-a-day reminder at [time]. */
    fun onReminderEnable(time: LocalTime) = _uiState.update {
        it.copy(
            reminderEnabled = true,
            reminderMode = ReminderMode.ONCE,
            reminderTime = time,
            reminderTimes = listOf(time),
        )
    }

    fun onReminderDisable() = _uiState.update { it.copy(reminderEnabled = false) }

    fun onReminderModeChange(mode: ReminderMode) = _uiState.update { state ->
        state.copy(
            reminderMode = mode,
            // A list of times starts from the time chosen so far.
            reminderTimes = state.reminderTimes.ifEmpty { listOf(state.reminderTime) },
        )
    }

    /** The once-a-day time, or the start of a repeating reminder. */
    fun onReminderTimeChange(time: LocalTime) = _uiState.update { it.copy(reminderTime = time) }

    fun onReminderEndChange(time: LocalTime) = _uiState.update { it.copy(reminderEndTime = time) }

    fun onReminderIntervalChange(minutes: Int) =
        _uiState.update { it.copy(reminderIntervalMinutes = minutes) }

    fun onReminderTimeAdd(time: LocalTime) = _uiState.update {
        it.copy(reminderTimes = (it.reminderTimes + time).distinct().sorted())
    }

    fun onReminderTimeRemove(time: LocalTime) =
        _uiState.update { it.copy(reminderTimes = it.reminderTimes - time) }

    fun save(onDone: () -> Unit) {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            val base = loadedHabit ?: Habit(
                name = "",
                iconKey = HabitIcons.DEFAULT,
                categories = setOf(Category.BODY),
                baseXp = 10,
                activeDays = emptySet(),
            )
            val habit = base.copy(
                name = state.name.trim(),
                iconKey = state.iconKey,
                categories = state.categories,
                baseXp = state.baseXp,
                activeDays = state.activeDays,
                reminderTime = when {
                    !state.reminderEnabled -> null
                    state.reminderMode == ReminderMode.TIMES -> state.reminderTimes.minOrNull()
                    else -> state.reminderTime
                },
                reminderMode = state.reminderMode,
                reminderEndTime = state.reminderEndTime.takeIf {
                    state.reminderEnabled && state.reminderMode == ReminderMode.INTERVAL
                },
                reminderIntervalMinutes = state.reminderIntervalMinutes,
                reminderTimes = if (state.reminderEnabled && state.reminderMode == ReminderMode.TIMES) {
                    state.reminderTimes.sorted()
                } else {
                    emptyList()
                },
            )
            val savedId = repository.upsertHabit(habit)
            val savedHabit = habit.copy(id = savedId)
            if (savedHabit.reminderTime != null) {
                reminderScheduler.schedule(savedHabit)
            } else {
                reminderScheduler.cancel(savedId)
            }
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        val habit = loadedHabit ?: return
        viewModelScope.launch {
            reminderScheduler.cancel(habit.id)
            repository.deleteHabit(habit)
            onDone()
        }
    }
}
