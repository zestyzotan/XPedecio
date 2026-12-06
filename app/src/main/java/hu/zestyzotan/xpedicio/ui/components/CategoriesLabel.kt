package hu.zestyzotan.xpedicio.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import hu.zestyzotan.xpedicio.model.Category

/** The localized names of [categories] in their fixed order, separated by commas. */
@Composable
fun categoriesLabel(categories: Set<Category>): String =
    categories.sortedBy { it.ordinal }
        .map { stringResource(it.displayNameRes) }
        .joinToString(", ")
