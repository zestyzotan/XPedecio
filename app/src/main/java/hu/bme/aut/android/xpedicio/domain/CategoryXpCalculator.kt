package hu.bme.aut.android.xpedicio.domain

import hu.bme.aut.android.xpedicio.data.CategorySetXp
import hu.bme.aut.android.xpedicio.data.CategoryXp
import hu.bme.aut.android.xpedicio.model.Category

/** Turns the XP stored per category set into XP per category. */
object CategoryXpCalculator {

    /**
     * Sums XP per category. XP earned with several categories counts in full towards each
     * of them. Categories without any XP are left out.
     */
    fun xpByCategory(categorySetXps: List<CategorySetXp>): List<CategoryXp> {
        val totals = mutableMapOf<Category, Int>()
        categorySetXps.forEach { entry ->
            entry.categories.forEach { category ->
                totals[category] = (totals[category] ?: 0) + entry.xp
            }
        }
        return Category.entries
            .filter { it in totals }
            .map { CategoryXp(category = it, xp = totals.getValue(it)) }
    }
}
