package hu.bme.aut.android.xpedicio.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Database access to quick actions and their presses ([ActionLog]). */
@Dao
interface QuickActionDao {

    @Query("SELECT * FROM quick_actions ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<QuickAction>>

    @Query("SELECT * FROM quick_actions WHERE id = :id")
    fun observeById(id: Long): Flow<QuickAction?>

    @Query("SELECT * FROM action_logs WHERE actionId = :actionId")
    fun observeLogsForAction(actionId: Long): Flow<List<ActionLog>>

    @Query("SELECT * FROM quick_actions WHERE id = :id")
    suspend fun getById(id: Long): QuickAction?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM quick_actions")
    suspend fun nextSortOrder(): Int

    @Insert
    suspend fun insert(action: QuickAction): Long

    @Update
    suspend fun update(action: QuickAction)

    @Delete
    suspend fun delete(action: QuickAction)

    @Insert
    suspend fun insertLog(log: ActionLog): Long

    @Query("DELETE FROM action_logs WHERE id = :logId")
    suspend fun deleteLog(logId: Long)

    @Query(
        """
        SELECT actionId, COUNT(*) AS count FROM action_logs
        WHERE date = :date AND actionId IS NOT NULL
        GROUP BY actionId
        """,
    )
    fun observeCountsOnDate(date: LocalDate): Flow<List<ActionCount>>

    @Query("SELECT COALESCE(SUM(earnedXp), 0) FROM action_logs")
    fun observeTotalXp(): Flow<Int>

    @Query(
        """
        SELECT categories, COALESCE(SUM(earnedXp), 0) AS xp
        FROM action_logs
        GROUP BY categories
        """,
    )
    fun observeXpByCategorySet(): Flow<List<CategorySetXp>>
}
