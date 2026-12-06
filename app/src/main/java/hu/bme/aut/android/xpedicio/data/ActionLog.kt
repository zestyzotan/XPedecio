package hu.bme.aut.android.xpedicio.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import hu.bme.aut.android.xpedicio.model.Category
import java.time.LocalDate

/** One press of a [QuickAction]. Like completions, logs outlive their action, so XP is kept. */
@Entity(
    tableName = "action_logs",
    foreignKeys = [
        ForeignKey(
            entity = QuickAction::class,
            parentColumns = ["id"],
            childColumns = ["actionId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["actionId", "date"]),
    ],
)
data class ActionLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val actionId: Long?,
    val date: LocalDate,
    /** Signed XP change: negative for actions that take XP away. */
    val earnedXp: Int,
    val categories: Set<Category>,
)

/** How many times an action was pressed on a given day. */
data class ActionCount(
    val actionId: Long,
    val count: Int,
)
