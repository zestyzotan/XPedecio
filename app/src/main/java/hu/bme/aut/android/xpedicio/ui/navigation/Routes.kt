package hu.bme.aut.android.xpedicio.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import hu.bme.aut.android.xpedicio.R

/** Navigation routes and their arguments. */
object Routes {
    const val TODAY = "today"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"

    const val ARG_HABIT_ID = "habitId"
    const val NO_HABIT_ID = -1L
    const val HABIT_EDIT = "habit_edit?$ARG_HABIT_ID={$ARG_HABIT_ID}"
    const val HABIT_DETAIL = "habit_detail/{$ARG_HABIT_ID}"

    fun habitEdit(habitId: Long? = null): String =
        "habit_edit?$ARG_HABIT_ID=${habitId ?: NO_HABIT_ID}"

    fun habitDetail(habitId: Long): String = "habit_detail/$habitId"

    const val ARG_ACTION_ID = "actionId"
    const val NO_ACTION_ID = -1L
    const val ACTION_EDIT = "action_edit?$ARG_ACTION_ID={$ARG_ACTION_ID}"

    const val ACTION_DETAIL = "action_detail/{$ARG_ACTION_ID}"

    fun actionDetail(actionId: Long): String = "action_detail/$actionId"

    fun actionEdit(actionId: Long? = null): String =
        "action_edit?$ARG_ACTION_ID=${actionId ?: NO_ACTION_ID}"
}

/** The screens in the bottom navigation bar. */
enum class BottomTab(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    TODAY(Routes.TODAY, R.string.nav_today, Icons.Filled.CalendarMonth),
    PROFILE(Routes.PROFILE, R.string.nav_profile, Icons.Filled.Person),
    SETTINGS(Routes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings),
}
