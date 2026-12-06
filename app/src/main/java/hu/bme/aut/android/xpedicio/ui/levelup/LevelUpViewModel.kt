package hu.bme.aut.android.xpedicio.ui.levelup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.xpedicio.data.XpRepository
import hu.bme.aut.android.xpedicio.domain.LevelChangeEvent
import hu.bme.aut.android.xpedicio.domain.LevelUpDetector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Watches the total and category XP and queues level-ups and level losses for the overlay. */
@HiltViewModel
class LevelUpViewModel @Inject constructor(
    repository: XpRepository,
) : ViewModel() {

    private val detector = LevelUpDetector()

    private val _pending = MutableStateFlow<List<LevelChangeEvent>>(emptyList())

    /** Level changes waiting to be shown; the first one is the one currently on screen. */
    val pending: StateFlow<List<LevelChangeEvent>> = _pending.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.observeTotalXp(),
                repository.observeXpByCategory(),
            ) { totalXp, categoryXps ->
                detector.update(totalXp, categoryXps.associate { it.category to it.xp })
            }.collect { events ->
                if (events.isNotEmpty()) _pending.update { queue -> enqueue(queue, events) }
            }
        }
    }

    /**
     * Adds [events] to the queue. A newer change of the same level replaces a waiting older
     * one (e.g. a level-up quickly undone), so only the latest state is announced. The banner
     * already on screen (the first element) is left alone.
     */
    private fun enqueue(
        queue: List<LevelChangeEvent>,
        events: List<LevelChangeEvent>,
    ): List<LevelChangeEvent> {
        val changed = events.map { it.category }.toSet()
        val waiting = queue.drop(1).filterNot { it.category in changed }
        return queue.take(1) + waiting + events
    }

    fun dismissCurrent() {
        _pending.update { it.drop(1) }
    }
}
