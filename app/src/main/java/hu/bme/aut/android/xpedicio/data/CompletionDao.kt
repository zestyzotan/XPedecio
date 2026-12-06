package hu.bme.aut.android.xpedicio.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Database access to habit completions. */
@Dao
interface CompletionDao {

    @Query("SELECT * FROM completions WHERE habitId = :habitId ORDER BY date ASC")
    fun observeForHabit(habitId: Long): Flow<List<Completion>>

    @Query("SELECT * FROM completions")
    fun observeAll(): Flow<List<Completion>>

    @Query("SELECT * FROM completions WHERE date = :date")
    suspend fun getOnDate(date: LocalDate): List<Completion>

    @Query("SELECT * FROM completions WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getForHabitOnDate(habitId: Long, date: LocalDate): Completion?

    @Query("SELECT * FROM completions WHERE habitId = :habitId ORDER BY date ASC")
    suspend fun getForHabit(habitId: Long): List<Completion>

    @Query("SELECT COALESCE(SUM(earnedXp), 0) FROM completions")
    fun observeTotalXp(): Flow<Int>

    @Query(
        """
        SELECT categories, COALESCE(SUM(earnedXp), 0) AS xp
        FROM completions
        GROUP BY categories
        """,
    )
    fun observeXpByCategorySet(): Flow<List<CategorySetXp>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(completion: Completion)

    @Query("DELETE FROM completions WHERE habitId = :habitId AND date = :date")
    suspend fun deleteForHabitOnDate(habitId: Long, date: LocalDate)
}
