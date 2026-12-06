package hu.zestyzotan.xpedicio.data

import hu.zestyzotan.xpedicio.model.Category

/** Total XP of the completions that were credited to the same set of categories. */
data class CategorySetXp(
    val categories: Set<Category>,
    val xp: Int,
)
