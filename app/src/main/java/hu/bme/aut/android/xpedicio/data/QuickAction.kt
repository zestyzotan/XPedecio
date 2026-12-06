package hu.bme.aut.android.xpedicio.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import hu.bme.aut.android.xpedicio.model.Category

/**
 * Something that gives (or, if not [isPositive], takes away) XP instantly whenever it is
 * pressed, any number of times a day, e.g. "Drank a glass of water" or "Smoked a cigarette".
 */
@Entity(tableName = "quick_actions")
data class QuickAction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val iconKey: String,
    val categories: Set<Category>,
    /** XP given or taken by one press (always positive; [isPositive] gives the sign). */
    val baseXp: Int,
    val isPositive: Boolean,
    val sortOrder: Int = 0,
) {
    /** XP change of one press: positive for good actions, negative for bad ones. */
    val xpPerPress: Int get() = if (isPositive) baseXp else -baseXp
}
