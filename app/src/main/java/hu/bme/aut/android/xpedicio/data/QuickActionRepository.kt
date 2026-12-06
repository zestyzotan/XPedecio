package hu.bme.aut.android.xpedicio.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** Quick actions and their presses. */
@Singleton
class QuickActionRepository @Inject constructor(
    private val dao: QuickActionDao,
) {
    fun observeActions(): Flow<List<QuickAction>> = dao.observeAll()

    fun observeAction(id: Long): Flow<QuickAction?> = dao.observeById(id)

    fun observeLogs(actionId: Long): Flow<List<ActionLog>> = dao.observeLogsForAction(actionId)

    suspend fun getAction(id: Long): QuickAction? = dao.getById(id)

    suspend fun upsertAction(action: QuickAction): Long =
        if (action.id == 0L) dao.insert(action.copy(sortOrder = dao.nextSortOrder()))
        else {
            dao.update(action)
            action.id
        }

    suspend fun deleteAction(action: QuickAction) = dao.delete(action)

    fun observeCountsOnDate(date: LocalDate): Flow<List<ActionCount>> =
        dao.observeCountsOnDate(date)

    /** Records one press of [action] and returns the log's id, which [undo] accepts. */
    suspend fun perform(action: QuickAction, date: LocalDate): Long =
        dao.insertLog(
            ActionLog(
                actionId = action.id,
                date = date,
                earnedXp = action.xpPerPress,
                categories = action.categories,
            ),
        )

    suspend fun undo(logId: Long) = dao.deleteLog(logId)
}
