package hu.bme.aut.android.xpedicio.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.xpedicio.data.SettingsRepository
import hu.bme.aut.android.xpedicio.data.XpRepository
import hu.bme.aut.android.xpedicio.domain.XpCalculator
import hu.bme.aut.android.xpedicio.model.Category
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** A category's XP, level and progress towards the next level. */
data class CategoryLevel(
    val category: Category,
    val xp: Int,
    val level: Int,
    val progress: Float,
)

data class ProfileUiState(
    val totalXp: Int = 0,
    val level: Int = 0,
    val levelProgress: Float = 0f,
    val xpToNextLevel: Int = XpCalculator.XP_PER_LEVEL,
    val categories: List<CategoryLevel> = emptyList(),
    /** Developer option: tapping the level card previews the tiers' effects. */
    val levelEffectPreview: Boolean = false,
)

/** Computes the levels shown on the profile from the XP in the database. */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    repository: XpRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> =
        combine(
            repository.observeTotalXp(),
            repository.observeXpByCategory(),
            settingsRepository.settings,
        ) { totalXp, categoryXps, settings ->
            val xpByCategory = categoryXps.associate { it.category to it.xp }
            ProfileUiState(
                totalXp = totalXp,
                level = XpCalculator.levelForXp(totalXp),
                levelProgress = XpCalculator.levelProgress(totalXp),
                xpToNextLevel = XpCalculator.xpToNextLevel(totalXp),
                categories = Category.entries.map { category ->
                    val xp = xpByCategory[category] ?: 0
                    CategoryLevel(
                        category = category,
                        xp = xp,
                        level = XpCalculator.levelForXp(xp),
                        progress = XpCalculator.levelProgress(xp),
                    )
                },
                levelEffectPreview = settings.levelEffectPreview,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState(),
        )
}
