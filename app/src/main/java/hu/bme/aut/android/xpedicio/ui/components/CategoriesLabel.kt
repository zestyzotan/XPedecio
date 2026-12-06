package hu.bme.aut.android.xpedicio.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import hu.bme.aut.android.xpedicio.model.Category

/** The localized names of [categories] in their fixed order, separated by commas. */
@Composable
fun categoriesLabel(categories: Set<Category>): String =
    categories.sortedBy { it.ordinal }
        .map { stringResource(it.displayNameRes) }
        .joinToString(", ")
