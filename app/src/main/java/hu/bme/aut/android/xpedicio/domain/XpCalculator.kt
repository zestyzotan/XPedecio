package hu.bme.aut.android.xpedicio.domain

import kotlin.math.floor

/**
 * XP and level rules: a streak adds [BONUS_PER_DAY] to a completion's XP for up to
 * [MAX_BONUS_STREAK_DAYS] days, and every [XP_PER_LEVEL] XP is a level.
 */
object XpCalculator {

    const val MAX_BONUS_STREAK_DAYS = 10
    const val BONUS_PER_DAY = 0.10
    const val XP_PER_LEVEL = 100

    /** The smallest and largest XP a habit or quick action can be worth. */
    val XP_RANGE = 1..999

    fun xpForCompletion(baseXp: Int, streak: Int): Int {
        val bonusDays = streak.coerceIn(0, MAX_BONUS_STREAK_DAYS)
        val bonusMultiplier = 1.0 + BONUS_PER_DAY * bonusDays
        return Math.round(baseXp * bonusMultiplier).toInt()
    }

    fun levelForXp(totalXp: Int): Int = floor(totalXp.toDouble() / XP_PER_LEVEL).toInt()

    fun xpThresholdForLevel(level: Int): Int = level * XP_PER_LEVEL

    fun xpToNextLevel(totalXp: Int): Int {
        val nextLevel = levelForXp(totalXp) + 1
        return xpThresholdForLevel(nextLevel) - totalXp
    }

    fun levelProgress(totalXp: Int): Float {
        val currentLevelThreshold = xpThresholdForLevel(levelForXp(totalXp))
        val xpIntoCurrentLevel = totalXp - currentLevelThreshold
        return (xpIntoCurrentLevel.toFloat() / XP_PER_LEVEL).coerceIn(0f, 1f)
    }
}
