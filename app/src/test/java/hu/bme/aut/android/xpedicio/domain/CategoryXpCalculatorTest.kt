package hu.bme.aut.android.xpedicio.domain

import hu.bme.aut.android.xpedicio.data.CategorySetXp
import hu.bme.aut.android.xpedicio.data.CategoryXp
import hu.bme.aut.android.xpedicio.data.Converters
import hu.bme.aut.android.xpedicio.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryXpCalculatorTest {

    @Test
    fun multiCategoryXpCountsInFullForEachCategory() {
        val result = CategoryXpCalculator.xpByCategory(
            listOf(
                CategorySetXp(setOf(Category.BODY, Category.MIND), 30),
                CategorySetXp(setOf(Category.MIND), 20),
            ),
        )
        assertEquals(
            listOf(CategoryXp(Category.BODY, 30), CategoryXp(Category.MIND, 50)),
            result,
        )
    }

    @Test
    fun emptyInputGivesNoCategories() {
        assertTrue(CategoryXpCalculator.xpByCategory(emptyList()).isEmpty())
    }

    @Test
    fun categoriesConverterRoundTripsAndReadsLegacySingleValue() {
        val converters = Converters()
        val categories = setOf(Category.SOUL, Category.BODY)
        assertEquals("BODY,SOUL", converters.categoriesToString(categories))
        assertEquals(categories, converters.stringToCategories("BODY,SOUL"))
        assertEquals(setOf(Category.MIND), converters.stringToCategories("MIND"))
    }
}
