package hu.bme.aut.android.xpedicio.model

import androidx.annotation.StringRes
import hu.bme.aut.android.xpedicio.R

/** The life areas XP is earned in; each has its own level. */
enum class Category(@StringRes val displayNameRes: Int) {
    BODY(R.string.category_body),
    MIND(R.string.category_mind),
    SOUL(R.string.category_soul),
    SOCIAL(R.string.category_social),
    CREATIVITY(R.string.category_creativity),
}
