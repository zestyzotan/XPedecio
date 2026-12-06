package hu.bme.aut.android.xpedicio.data

import hu.bme.aut.android.xpedicio.model.Category

/** The total XP earned in one category. */
data class CategoryXp(
    val category: Category,
    val xp: Int,
)
