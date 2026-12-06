package hu.bme.aut.android.xpedicio.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import hu.bme.aut.android.xpedicio.R

/** [xp] with its sign, e.g. "+5" or "−3" (with a real minus sign, not a hyphen). */
fun signedNumber(xp: Int): String = if (xp >= 0) "+$xp" else "\u2212${-xp}"

/** [xp] with its sign and unit, e.g. "+5 XP", for quick actions that give or take XP. */
@Composable
fun signedXp(xp: Int): String = stringResource(R.string.xp_signed, signedNumber(xp))
