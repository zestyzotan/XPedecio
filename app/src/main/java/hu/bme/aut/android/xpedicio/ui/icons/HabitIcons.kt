package hu.bme.aut.android.xpedicio.ui.icons

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EmojiFoodBeverage
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Hiking
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SmokeFree
import androidx.compose.material.icons.filled.SmokingRooms
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.Yard
import androidx.compose.ui.graphics.vector.ImageVector
import hu.bme.aut.android.xpedicio.R

/** A titled group of icons in the icon picker. */
class HabitIconGroup(
    @StringRes val titleRes: Int,
    val icons: List<Pair<String, ImageVector>>,
)

/**
 * The icons a habit or quick action can have. Habits store the icon's key, so keys must
 * never change; new icons can be added freely.
 */
object HabitIcons {

    const val DEFAULT = "star"

    val groups: List<HabitIconGroup> = listOf(
        HabitIconGroup(
            R.string.icon_group_sport,
            listOf(
                "run" to Icons.AutoMirrored.Filled.DirectionsRun,
                "walk" to Icons.AutoMirrored.Filled.DirectionsWalk,
                "bike" to Icons.AutoMirrored.Filled.DirectionsBike,
                "fitness" to Icons.Filled.FitnessCenter,
                "swim" to Icons.Filled.Pool,
                "hiking" to Icons.Filled.Hiking,
                "meditation" to Icons.Filled.SelfImprovement,
                "martial_arts" to Icons.Filled.SportsMartialArts,
                "soccer" to Icons.Filled.SportsSoccer,
                "basketball" to Icons.Filled.SportsBasketball,
                "tennis" to Icons.Filled.SportsTennis,
            ),
        ),
        HabitIconGroup(
            R.string.icon_group_health,
            listOf(
                "water" to Icons.Filled.LocalDrink,
                "sleep" to Icons.Filled.Bedtime,
                "food" to Icons.Filled.Restaurant,
                "tea" to Icons.Filled.EmojiFoodBeverage,
                "medication" to Icons.Filled.Medication,
                "weight" to Icons.Filled.MonitorWeight,
                "heart" to Icons.Filled.Favorite,
                "nature" to Icons.Filled.Spa,
                "mind" to Icons.Filled.Psychology,
                "sun" to Icons.Filled.WbSunny,
                "breath" to Icons.Filled.Air,
            ),
        ),
        HabitIconGroup(
            R.string.icon_group_learning,
            listOf(
                "book" to Icons.AutoMirrored.Filled.MenuBook,
                "school" to Icons.Filled.School,
                "code" to Icons.Filled.Code,
                "language" to Icons.Filled.Language,
                "translate" to Icons.Filled.Translate,
                "idea" to Icons.Filled.Lightbulb,
                "write" to Icons.Filled.Create,
                "math" to Icons.Filled.Calculate,
                "science" to Icons.Filled.Science,
                "work" to Icons.Filled.Work,
            ),
        ),
        HabitIconGroup(
            R.string.icon_group_creative,
            listOf(
                "brush" to Icons.Filled.Brush,
                "palette" to Icons.Filled.Palette,
                "draw" to Icons.Filled.Draw,
                "music" to Icons.Filled.MusicNote,
                "piano" to Icons.Filled.Piano,
                "mic" to Icons.Filled.Mic,
                "camera" to Icons.Filled.CameraAlt,
                "movie" to Icons.Filled.Movie,
            ),
        ),
        HabitIconGroup(
            R.string.icon_group_home,
            listOf(
                "cleaning" to Icons.Filled.CleaningServices,
                "laundry" to Icons.Filled.LocalLaundryService,
                "kitchen" to Icons.Filled.Kitchen,
                "garden" to Icons.Filled.Yard,
                "flower" to Icons.Filled.LocalFlorist,
                "pets" to Icons.Filled.Pets,
                "savings" to Icons.Filled.Savings,
                "shopping" to Icons.Filled.ShoppingCart,
            ),
        ),
        HabitIconGroup(
            R.string.icon_group_social,
            listOf(
                "friends" to Icons.Filled.Groups,
                "family" to Icons.Filled.FamilyRestroom,
                "call" to Icons.Filled.Call,
                "chat" to Icons.AutoMirrored.Filled.Chat,
                "celebration" to Icons.Filled.Celebration,
                "volunteer" to Icons.Filled.VolunteerActivism,
                "handshake" to Icons.Filled.Handshake,
            ),
        ),
        HabitIconGroup(
            R.string.icon_group_bad_habits,
            listOf(
                "smoking" to Icons.Filled.SmokingRooms,
                "smoke_free" to Icons.Filled.SmokeFree,
                "alcohol" to Icons.Filled.LocalBar,
                "wine" to Icons.Filled.WineBar,
                "fastfood" to Icons.Filled.Fastfood,
                "sweets" to Icons.Filled.Cookie,
                "icecream" to Icons.Filled.Icecream,
                "phone" to Icons.Filled.Smartphone,
                "gaming" to Icons.Filled.SportsEsports,
                "tv" to Icons.Filled.Tv,
            ),
        ),
        HabitIconGroup(
            R.string.icon_group_other,
            listOf(
                "star" to Icons.Filled.Star,
                "bolt" to Icons.Filled.Bolt,
                "trophy" to Icons.Filled.EmojiEvents,
                "flag" to Icons.Filled.Flag,
                "timer" to Icons.Filled.Timer,
                "alarm" to Icons.Filled.Alarm,
            ),
        ),
    )

    val entries: List<Pair<String, ImageVector>> = groups.flatMap { it.icons }

    private val byKey: Map<String, ImageVector> = entries.toMap()

    fun iconFor(key: String): ImageVector = byKey[key] ?: Icons.Filled.Star
}
