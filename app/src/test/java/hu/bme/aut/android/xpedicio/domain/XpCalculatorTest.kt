package hu.bme.aut.android.xpedicio.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class XpCalculatorTest {

    @Test
    fun twentyXpHabitWithSevenDayStreakGives34Xp() {
        assertEquals(34, XpCalculator.xpForCompletion(20, 7))
    }

    @Test
    fun noStreakGivesBaseXp() {
        assertEquals(5, XpCalculator.xpForCompletion(5, 0))
        assertEquals(10, XpCalculator.xpForCompletion(10, 0))
        assertEquals(20, XpCalculator.xpForCompletion(20, 0))
    }

    @Test
    fun bonusIsCappedAtOneHundredPercent() {
        assertEquals(20, XpCalculator.xpForCompletion(10, 10))
        assertEquals(20, XpCalculator.xpForCompletion(10, 25))
        assertEquals(40, XpCalculator.xpForCompletion(20, 100))
    }

    @Test
    fun customXpValuesAreSupported() {
        assertEquals(1, XpCalculator.xpForCompletion(1, 0))
        assertEquals(37, XpCalculator.xpForCompletion(37, 0))
        assertEquals(1998, XpCalculator.xpForCompletion(999, 10))
    }

    @Test
    fun partialStreakScalesLinearly() {
        assertEquals(13, XpCalculator.xpForCompletion(10, 3))
        assertEquals(30, XpCalculator.xpForCompletion(20, 5))
    }

    @Test
    fun levelIsTotalXpOverOneHundredFloored() {
        assertEquals(0, XpCalculator.levelForXp(0))
        assertEquals(0, XpCalculator.levelForXp(99))
        assertEquals(1, XpCalculator.levelForXp(100))
        assertEquals(2, XpCalculator.levelForXp(250))
    }

    @Test
    fun thresholdAndRemainingXpAreConsistent() {
        assertEquals(300, XpCalculator.xpThresholdForLevel(3))
        assertEquals(100, XpCalculator.xpToNextLevel(0))
        assertEquals(50, XpCalculator.xpToNextLevel(250))
    }

    @Test
    fun levelProgressIsFractionWithinCurrentLevel() {
        assertEquals(0f, XpCalculator.levelProgress(0), 0.0001f)
        assertEquals(0.5f, XpCalculator.levelProgress(250), 0.0001f)
        assertEquals(0.99f, XpCalculator.levelProgress(199), 0.0001f)
    }
}
