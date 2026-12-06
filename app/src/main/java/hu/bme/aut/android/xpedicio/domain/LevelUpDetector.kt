package hu.bme.aut.android.xpedicio.domain

import hu.bme.aut.android.xpedicio.model.Category

/**
 * A change of either the overall level ([category] == null) or a category level.
 * [isLevelUp] is false when the level dropped, e.g. after undoing a completion or
 * pressing a quick action that takes XP away.
 */
data class LevelChangeEvent(
    val category: Category?,
    val newLevel: Int,
    val isLevelUp: Boolean,
)

/**
 * Remembers the last known level of the overall XP and of every category, and reports a
 * [LevelChangeEvent] whenever one of them goes up or down. The first snapshot only sets the
 * baseline, so opening the app never triggers an event.
 */
class LevelUpDetector {

    private var overallLevel: Int? = null
    private val categoryLevels = mutableMapOf<Category, Int>()

    fun update(totalXp: Int, xpByCategory: Map<Category, Int>): List<LevelChangeEvent> {
        val events = mutableListOf<LevelChangeEvent>()
        val isBaseline = overallLevel == null

        val newOverall = XpCalculator.levelForXp(totalXp)
        overallLevel?.let { previous ->
            if (newOverall != previous) {
                events += LevelChangeEvent(null, newOverall, isLevelUp = newOverall > previous)
            }
        }
        overallLevel = newOverall

        Category.entries.forEach { category ->
            val newLevel = XpCalculator.levelForXp(xpByCategory[category] ?: 0)
            val previous = categoryLevels[category]
            if (!isBaseline && previous != null && newLevel != previous) {
                events += LevelChangeEvent(category, newLevel, isLevelUp = newLevel > previous)
            }
            categoryLevels[category] = newLevel
        }
        return events
    }
}
