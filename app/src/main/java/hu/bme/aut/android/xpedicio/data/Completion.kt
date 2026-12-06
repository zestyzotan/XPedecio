package hu.bme.aut.android.xpedicio.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import hu.bme.aut.android.xpedicio.model.Category
import java.time.LocalDate

@Entity(
    tableName = "completions",
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["habitId", "date"], unique = true),
    ],
)
/**
 * A habit done on a given day, with the XP it earned then. The XP and the categories are
 * stored here, so they stay even if the habit is edited or deleted.
 */
data class Completion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** The completed habit; becomes null when the habit is deleted, so the XP is kept. */
    val habitId: Long?,
    val date: LocalDate,
    val earnedXp: Int,
    /** The habit's categories at the time of completion; the XP is credited to each of them. */
    val categories: Set<Category>,
)
