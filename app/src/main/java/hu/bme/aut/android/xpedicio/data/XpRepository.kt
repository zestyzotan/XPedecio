package hu.bme.aut.android.xpedicio.data

import hu.bme.aut.android.xpedicio.domain.CategoryXpCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

/**
 * XP from every source: habit completions and quick action presses. Quick actions can take
 * XP away, but the totals shown never go below zero.
 */
@Singleton
class XpRepository @Inject constructor(
    private val completionDao: CompletionDao,
    private val quickActionDao: QuickActionDao,
) {
    fun observeTotalXp(): Flow<Int> =
        combine(
            completionDao.observeTotalXp(),
            quickActionDao.observeTotalXp(),
        ) { habitXp, actionXp -> (habitXp + actionXp).coerceAtLeast(0) }

    /** Every XP change counts in full towards each category it was earned in. */
    fun observeXpByCategory(): Flow<List<CategoryXp>> =
        combine(
            completionDao.observeXpByCategorySet(),
            quickActionDao.observeXpByCategorySet(),
        ) { habitXps, actionXps ->
            CategoryXpCalculator.xpByCategory(habitXps + actionXps)
                .map { it.copy(xp = it.xp.coerceAtLeast(0)) }
        }
}
