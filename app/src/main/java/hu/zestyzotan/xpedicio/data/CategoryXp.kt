package hu.zestyzotan.xpedicio.data

import hu.zestyzotan.xpedicio.model.Category

/** The total XP earned in one category. */
data class CategoryXp(
    val category: Category,
    val xp: Int,
)
