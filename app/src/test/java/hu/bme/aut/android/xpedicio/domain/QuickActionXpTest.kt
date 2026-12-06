package hu.bme.aut.android.xpedicio.domain

import hu.bme.aut.android.xpedicio.data.CategorySetXp
import hu.bme.aut.android.xpedicio.data.CategoryXp
import hu.bme.aut.android.xpedicio.data.QuickAction
import hu.bme.aut.android.xpedicio.model.Category
import org.junit.Assert.assertEquals
import org.junit.Test

class QuickActionXpTest {

    private fun action(baseXp: Int, isPositive: Boolean) = QuickAction(
        name = "test",
        iconKey = "test",
        categories = setOf(Category.BODY),
        baseXp = baseXp,
        isPositive = isPositive,
    )

    @Test
    fun positiveActionGivesBaseXp() {
        assertEquals(10, action(10, isPositive = true).xpPerPress)
    }

    @Test
    fun negativeActionTakesBaseXp() {
        assertEquals(-20, action(20, isPositive = false).xpPerPress)
    }

    @Test
    fun negativeXpIsSubtractedFromCategoryTotals() {
        val result = CategoryXpCalculator.xpByCategory(
            listOf(
                CategorySetXp(setOf(Category.BODY), 30),
                CategorySetXp(setOf(Category.BODY, Category.SOUL), -10),
            ),
        )
        assertEquals(
            listOf(CategoryXp(Category.BODY, 20), CategoryXp(Category.SOUL, -10)),
            result,
        )
    }
}
