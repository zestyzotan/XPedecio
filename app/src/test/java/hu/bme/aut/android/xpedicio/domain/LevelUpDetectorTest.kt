package hu.bme.aut.android.xpedicio.domain

import hu.bme.aut.android.xpedicio.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelUpDetectorTest {

    @Test
    fun firstSnapshotIsBaselineOnly() {
        val detector = LevelUpDetector()
        assertTrue(detector.update(350, mapOf(Category.BODY to 350)).isEmpty())
    }

    @Test
    fun reportsOverallAndCategoryLevelUp() {
        val detector = LevelUpDetector()
        detector.update(95, mapOf(Category.BODY to 95))
        val events = detector.update(105, mapOf(Category.BODY to 105))
        assertEquals(
            listOf(
                LevelChangeEvent(category = null, newLevel = 1, isLevelUp = true),
                LevelChangeEvent(category = Category.BODY, newLevel = 1, isLevelUp = true),
            ),
            events,
        )
    }

    @Test
    fun categoryLevelUpWithoutOverallLevelUp() {
        val detector = LevelUpDetector()
        detector.update(150, mapOf(Category.BODY to 90, Category.MIND to 60))
        val events = detector.update(170, mapOf(Category.BODY to 110, Category.MIND to 60))
        assertEquals(listOf(LevelChangeEvent(Category.BODY, 1, isLevelUp = true)), events)
    }

    @Test
    fun reportsLevelLoss() {
        val detector = LevelUpDetector()
        detector.update(205, mapOf(Category.SOUL to 105))
        val events = detector.update(190, mapOf(Category.SOUL to 90))
        assertEquals(
            listOf(
                LevelChangeEvent(category = null, newLevel = 1, isLevelUp = false),
                LevelChangeEvent(category = Category.SOUL, newLevel = 0, isLevelUp = false),
            ),
            events,
        )
    }

    @Test
    fun undoAndRedoReportsLossThenUpAgain() {
        val detector = LevelUpDetector()
        detector.update(95, emptyMap())
        assertEquals(listOf(LevelChangeEvent(null, 1, true)), detector.update(105, emptyMap()))
        assertEquals(listOf(LevelChangeEvent(null, 0, false)), detector.update(95, emptyMap()))
        assertEquals(listOf(LevelChangeEvent(null, 1, true)), detector.update(105, emptyMap()))
    }

    @Test
    fun noEventWhenLevelUnchanged() {
        val detector = LevelUpDetector()
        detector.update(10, mapOf(Category.SOUL to 10))
        assertTrue(detector.update(30, mapOf(Category.SOUL to 30)).isEmpty())
        assertTrue(detector.update(15, mapOf(Category.SOUL to 15)).isEmpty())
    }
}
