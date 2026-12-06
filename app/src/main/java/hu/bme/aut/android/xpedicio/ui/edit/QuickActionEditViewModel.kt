package hu.bme.aut.android.xpedicio.ui.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.xpedicio.data.QuickAction
import hu.bme.aut.android.xpedicio.data.QuickActionRepository
import hu.bme.aut.android.xpedicio.model.Category
import hu.bme.aut.android.xpedicio.ui.icons.HabitIcons
import hu.bme.aut.android.xpedicio.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuickActionEditUiState(
    val name: String = "",
    val iconKey: String = HabitIcons.DEFAULT,
    val categories: Set<Category> = setOf(Category.BODY),
    val baseXp: Int = 5,
    val isPositive: Boolean = true,
    val isEditing: Boolean = false,
    /** False while an existing item is being read; the screen waits instead of flickering. */
    val isLoaded: Boolean = true,
) {
    val canSave: Boolean get() = name.isNotBlank() && categories.isNotEmpty()
}

/** Holds the quick action form, validates it and saves the action. */
@HiltViewModel
class QuickActionEditViewModel @Inject constructor(
    private val repository: QuickActionRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val actionId: Long =
        savedStateHandle.get<Long>(Routes.ARG_ACTION_ID) ?: Routes.NO_ACTION_ID

    private var loadedAction: QuickAction? = null

    private val _uiState = MutableStateFlow(
        if (actionId == Routes.NO_ACTION_ID) QuickActionEditUiState()
        else QuickActionEditUiState(isEditing = true, isLoaded = false),
    )
    val uiState: StateFlow<QuickActionEditUiState> = _uiState.asStateFlow()

    init {
        if (actionId != Routes.NO_ACTION_ID) {
            viewModelScope.launch {
                repository.getAction(actionId)?.let { action ->
                    loadedAction = action
                    _uiState.value = QuickActionEditUiState(
                        name = action.name,
                        iconKey = action.iconKey,
                        categories = action.categories,
                        baseXp = action.baseXp,
                        isPositive = action.isPositive,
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

    fun onPositiveChange(isPositive: Boolean) =
        _uiState.update { it.copy(isPositive = isPositive) }

    fun save(onDone: () -> Unit) {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            val action = (loadedAction ?: QuickAction(
                name = "",
                iconKey = HabitIcons.DEFAULT,
                categories = emptySet(),
                baseXp = 5,
                isPositive = true,
            )).copy(
                name = state.name.trim(),
                iconKey = state.iconKey,
                categories = state.categories,
                baseXp = state.baseXp,
                isPositive = state.isPositive,
            )
            repository.upsertAction(action)
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        val action = loadedAction ?: return
        viewModelScope.launch {
            repository.deleteAction(action)
            onDone()
        }
    }
}
