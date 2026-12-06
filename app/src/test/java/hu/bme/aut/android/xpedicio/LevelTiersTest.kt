package hu.bme.aut.android.xpedicio

import hu.bme.aut.android.xpedicio.ui.profile.LevelTiers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelTiersTest {

    private val minLevels = LevelTiers.all.map { it.minLevel }

    @Test
    fun `a tier every 10 levels up to 100`() {
        assertEquals((10..100 step 10).toList(), minLevels.filter { it <= 100 })
    }

    @Test
    fun `after 100 the tiers get further and further apart, ending at 1000`() {
        val gaps = minLevels.filter { it >= 100 }.zipWithNext { a, b -> b - a }
        assertTrue(gaps.zipWithNext().all { (a, b) -> b >= a })
        assertEquals(1000, minLevels.last())
    }

    @Test
    fun `no tier below level 10`() {
        assertNull(LevelTiers.tierFor(0))
        assertNull(LevelTiers.tierFor(9))
        assertEquals(10, LevelTiers.nextTier(9)?.minLevel)
    }

    @Test
    fun `a tier lasts until the next one is reached`() {
        assertEquals(10, LevelTiers.tierFor(10)?.minLevel)
        assertEquals(90, LevelTiers.tierFor(99)?.minLevel)
        assertEquals(100, LevelTiers.tierFor(124)?.minLevel)
        assertEquals(125, LevelTiers.nextTier(100)?.minLevel)
    }

    @Test
    fun `nothing comes after level 1000`() {
        assertEquals(1000, LevelTiers.tierFor(1000)?.minLevel)
        assertEquals(1000, LevelTiers.tierFor(5000)?.minLevel)
        assertNull(LevelTiers.nextTier(1000))
    }
}
