package hu.bme.aut.android.xpedicio.ui.today

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.data.Habit
import hu.bme.aut.android.xpedicio.data.QuickAction
import hu.bme.aut.android.xpedicio.ui.components.DailyProgressRing
import hu.bme.aut.android.xpedicio.ui.components.ExpandableFab
import hu.bme.aut.android.xpedicio.ui.components.FabMenuItem
import hu.bme.aut.android.xpedicio.ui.components.categoriesLabel
import hu.bme.aut.android.xpedicio.ui.components.signedNumber
import hu.bme.aut.android.xpedicio.ui.components.signedXp
import hu.bme.aut.android.xpedicio.ui.icons.HabitIcons
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.format.TextStyle
import kotlin.random.Random

/**
 * Today's habits to tick off and the quick actions. A long press enters edit mode, where
 * habits can be reordered by dragging, edited and deleted.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    onAddHabit: () -> Unit,
    onOpenHabit: (Long) -> Unit,
    onEditHabit: (Long) -> Unit,
    onAddAction: () -> Unit,
    onEditAction: (Long) -> Unit,
    onOpenAction: (Long) -> Unit,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }
    var actionToDelete by remember { mutableStateOf<QuickAction?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val undoLabel = stringResource(R.string.action_undo)
    val resources = LocalResources.current

    val currentSadistic by rememberUpdatedState(state.sadisticMode)
    LaunchedEffect(Unit) {
        viewModel.performed.collect { event ->
            // Quick presses replace each other instead of queueing up.
            snackbarHostState.currentSnackbarData?.dismiss()
            launch {
                val message = if (currentSadistic && event.xp < 0) {
                    resources.getStringArray(R.array.taunt_bad_action).random()
                        .format(event.actionName, signedNumber(event.xp))
                } else {
                    resources.getString(R.string.action_performed, signedNumber(event.xp), event.actionName)
                }
                val result = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) viewModel.undoPerform(event.logId)
            }
        }
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val currentReorder by rememberUpdatedState(viewModel::reorder)
    val reorderState = remember {
        ReorderState(listState, scope) { ids -> currentReorder(ids) }
    }
    // Becomes true once the loaded habits are in reorderState, and stays true from then on.
    var listReady by remember { mutableStateOf(false) }
    LaunchedEffect(state.items, state.isLoaded) {
        reorderState.update(state.items)
        if (state.isLoaded) listReady = true
    }

    BackHandler(enabled = state.isEditMode) { viewModel.exitEditMode() }

    var fabExpanded by rememberSaveable { mutableStateOf(false) }
    var notDueExpanded by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = fabExpanded) { fabExpanded = false }
    LaunchedEffect(state.isEditMode) { if (state.isEditMode) fabExpanded = false }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.today_title)) },
                actions = {
                    if (state.isEditMode) {
                        TextButton(onClick = viewModel::exitEditMode) {
                            Text(stringResource(R.string.action_done))
                        }
                    } else {
                        DailyProgressRing(
                            completed = state.completedCount,
                            total = state.totalCount,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = !state.isEditMode,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                ExpandableFab(
                    expanded = fabExpanded,
                    onExpandedChange = { fabExpanded = it },
                    items = listOf(
                        FabMenuItem(
                            icon = Icons.Filled.Bolt,
                            label = stringResource(R.string.today_actions_add),
                            onClick = onAddAction,
                        ),
                        FabMenuItem(
                            icon = Icons.Filled.TaskAlt,
                            label = stringResource(R.string.today_add),
                            onClick = onAddHabit,
                        ),
                    ),
                    openDescription = stringResource(R.string.fab_open),
                    closeDescription = stringResource(R.string.fab_close),
                )
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(
                    visible = state.sadisticMode && state.isLoaded && !state.isEditMode,
                ) {
                    TauntBanner(completed = state.completedCount, total = state.totalCount)
                }

                AnimatedVisibility(visible = state.isEditMode) {
                    Text(
                        text = stringResource(R.string.today_edit_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }

                // The list appears only once its habits are known: were it shown empty first, the
                // habits arriving above the quick actions would be scrolled out of view, because
                // a lazy list keeps its first visible item in place.
                if (listReady) LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(bottom = 88.dp),
                ) {
                    // Habits come first, so their list indices match ReorderState.items.
                    items(reorderState.items, key = { it.habit.id }) { item ->
                        val isDragged = reorderState.draggedId == item.habit.id
                        HabitRow(
                            item = item,
                            isEditMode = state.isEditMode,
                            isDragged = isDragged,
                            onToggle = { checked ->
                                viewModel.setCompleted(item.habit, checked)
                                if (!checked && state.sadisticMode) {
                                    val taunt = resources
                                        .getStringArray(R.array.taunt_uncheck).random()
                                        .format(item.habit.name)
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    scope.launch { snackbarHostState.showSnackbar(taunt) }
                                }
                            },
                            onClick = { onOpenHabit(item.habit.id) },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.enterEditMode()
                            },
                            onEdit = { onEditHabit(item.habit.id) },
                            onDelete = { habitToDelete = item.habit },
                            dragHandleModifier = Modifier.pointerInput(item.habit.id) {
                                detectDragGestures(
                                    onDragStart = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        reorderState.onDragStart(item.habit.id)
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        reorderState.onDrag(amount.y)
                                    },
                                    onDragEnd = reorderState::onDragEnd,
                                    onDragCancel = reorderState::onDragEnd,
                                )
                            },
                            modifier = if (isDragged) {
                                Modifier
                                    .zIndex(1f)
                                    .graphicsLayer {
                                        translationY = reorderState.dragOffset
                                        shadowElevation = 8.dp.toPx()
                                    }
                            } else {
                                Modifier.animateItem()
                            },
                        )
                    }

                    if (reorderState.items.isEmpty()) {
                        item(key = "habits-empty") {
                            EmptyHint(stringResource(R.string.today_empty))
                        }
                    }

                    // Habits not due today stay reachable here, collapsed by default.
                    if (state.notDueHabits.isNotEmpty()) {
                        item(key = "not-due-header") {
                            NotDueHeader(
                                count = state.notDueHabits.size,
                                expanded = notDueExpanded,
                                onToggle = { notDueExpanded = !notDueExpanded },
                                modifier = Modifier.animateItem(),
                            )
                        }
                        if (notDueExpanded) {
                            items(state.notDueHabits, key = { "not-due-${it.id}" }) { habit ->
                                NotDueHabitRow(
                                    habit = habit,
                                    isEditMode = state.isEditMode,
                                    onClick = { onOpenHabit(habit.id) },
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.enterEditMode()
                                    },
                                    onEdit = { onEditHabit(habit.id) },
                                    onDelete = { habitToDelete = habit },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }

                    item(key = "actions-header") {
                        ActionsHeader(modifier = Modifier.animateItem())
                    }

                    items(state.actions, key = { "action-${it.action.id}" }) { item ->
                        QuickActionRow(
                            item = item,
                            isEditMode = state.isEditMode,
                            onPerform = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.perform(item.action)
                            },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.enterEditMode()
                            },
                            onClick = { onOpenAction(item.action.id) },
                            onEdit = { onEditAction(item.action.id) },
                            onDelete = { actionToDelete = item.action },
                            modifier = Modifier.animateItem(),
                        )
                    }

                    if (state.actions.isEmpty()) {
                        item(key = "actions-empty") {
                            EmptyHint(stringResource(R.string.today_actions_empty))
                        }
                    }
                }
            }

            // Dims the list while the FAB menu is open; tapping it closes the menu.
            AnimatedVisibility(
                visible = fabExpanded,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { fabExpanded = false },
                )
            }
        }
    }

    actionToDelete?.let { action ->
        AlertDialog(
            onDismissRequest = { actionToDelete = null },
            title = { Text(stringResource(R.string.action_delete_title)) },
            text = { Text(stringResource(R.string.action_delete_text)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAction(action)
                    actionToDelete = null
                }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { actionToDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    habitToDelete?.let { habit ->
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(habit)
                    habitToDelete = null
                }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { habitToDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

/**
 * Drag-to-reorder state for the Today list. While an item is dragged it follows the finger
 * ([dragOffset]); whenever it passes the middle of a neighbor the two swap places in [items].
 * When the drag ends, the new order is reported through [onDrop]. New data arriving during a
 * drag is held back and applied, in the dragged order, once the drag ends.
 */
private class ReorderState(
    private val listState: LazyListState,
    private val scope: CoroutineScope,
    private val onDrop: (List<Long>) -> Unit,
) {
    var items by mutableStateOf<List<TodayItem>>(emptyList())
    var draggedId by mutableStateOf<Long?>(null)
        private set
    var dragOffset by mutableFloatStateOf(0f)
        private set

    val isDragging: Boolean get() = draggedId != null

    private var orderChanged = false

    /** Data that arrived while dragging, applied when the drag ends. */
    private var pending: List<TodayItem>? = null

    /** Takes the latest habits from the database, unless one is being dragged right now. */
    fun update(newItems: List<TodayItem>) {
        if (isDragging) pending = newItems else items = newItems
    }

    fun onDragStart(habitId: Long) {
        draggedId = habitId
        dragOffset = 0f
        orderChanged = false
    }

    fun onDrag(deltaY: Float) {
        val id = draggedId ?: return
        dragOffset += deltaY
        val index = items.indexOfFirst { it.habit.id == id }
        if (index < 0) return
        val visible = listState.layoutInfo.visibleItemsInfo
        val current = visible.firstOrNull { it.index == index } ?: return
        val top = current.offset + dragOffset
        val bottom = top + current.size

        // Only habits can be reordered: the items after them (quick actions) are not swapped in.
        val next = visible.firstOrNull { it.index == index + 1 && it.index < items.size }
        val previous = visible.firstOrNull { it.index == index - 1 }
        when {
            dragOffset > 0 && next != null && bottom > next.offset + next.size / 2f -> {
                move(index, index + 1)
                dragOffset -= (next.offset + next.size) - (current.offset + current.size)
            }

            dragOffset < 0 && previous != null && top < previous.offset + previous.size / 2f -> {
                move(index, index - 1)
                dragOffset += current.offset - previous.offset
            }
        }
    }

    fun onDragEnd() {
        if (draggedId != null && orderChanged) onDrop(items.map { it.habit.id })
        pending?.let { latest ->
            // Keep the order just dragged into; the database has not stored it yet.
            val position = items.withIndex().associate { (index, item) -> item.habit.id to index }
            items = latest.sortedBy { position[it.habit.id] ?: Int.MAX_VALUE }
        }
        pending = null
        draggedId = null
        dragOffset = 0f
    }

    private fun move(from: Int, to: Int) {
        // Moving the first visible item would make the list scroll along with it;
        // remember the scroll position and restore it after the swap.
        val firstVisible = listState.firstVisibleItemIndex
        val firstVisibleOffset = listState.firstVisibleItemScrollOffset
        items = items.toMutableList().apply { add(to, removeAt(from)) }
        orderChanged = true
        if (from == firstVisible || to == firstVisible) {
            scope.launch { listState.scrollToItem(firstVisible, firstVisibleOffset) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HabitRow(
    item: TodayItem,
    isEditMode: Boolean,
    isDragged: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    /** Makes the drag handle (shown in edit mode) draggable. */
    dragHandleModifier: Modifier = Modifier,
) {
    ListItem(
        modifier = modifier.combinedClickable(
            onClick = { if (!isEditMode) onClick() },
            onLongClick = { if (!isEditMode) onLongClick() },
        ),
        colors = ListItemDefaults.colors(
            containerColor = if (isDragged) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        leadingContent = {
            if (isEditMode) {
                Icon(
                    imageVector = Icons.Filled.DragHandle,
                    contentDescription = stringResource(R.string.action_reorder),
                    modifier = dragHandleModifier,
                )
            } else {
                Icon(HabitIcons.iconFor(item.habit.iconKey), contentDescription = null)
            }
        },
        headlineContent = { Text(item.habit.name) },
        supportingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.singleLineBaselines(),
            ) {
                Text(
                    categoriesLabel(item.habit.categories) +
                        " · " +
                        stringResource(R.string.xp_amount, item.xp),
                )
                AnimatedVisibility(
                    visible = item.streak > 0,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut(),
                ) {
                    StreakBadge(item.streak)
                }
            }
        },
        trailingContent = {
            if (isEditMode) {
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            } else {
                // Each tick starts a new "+XP" label floating up from the checkbox.
                var burst by remember { mutableIntStateOf(0) }
                var burstXp by remember { mutableIntStateOf(0) }
                Box(contentAlignment = Alignment.Center) {
                    Checkbox(
                        checked = item.completed,
                        onCheckedChange = { checked ->
                            if (checked) {
                                burstXp = item.xp
                                burst++
                            }
                            onToggle(checked)
                        },
                    )
                    if (burst > 0) {
                        key(burst) { FloatingXp(burstXp) }
                    }
                }
            }
        },
    )
}

/**
 * Reports one baseline for both [FirstBaseline] and [LastBaseline]. [ListItem] treats
 * supporting content whose two baselines differ as multiline and makes the row three lines
 * tall; the animated streak badge and quick action counter leave their baseline apart from
 * the text's, which left a gap under a row after it was ticked or pressed.
 */
private fun Modifier.singleLineBaselines(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val baseline = placeable[FirstBaseline]
    val lines = if (baseline == AlignmentLine.Unspecified) {
        emptyMap()
    } else {
        mapOf<AlignmentLine, Int>(FirstBaseline to baseline, LastBaseline to baseline)
    }
    layout(placeable.width, placeable.height, lines) { placeable.place(0, 0) }
}

/** A small flame with the streak length, after the XP in a habit row. */
@Composable
private fun StreakBadge(streak: Int) {
    val description = pluralStringResource(R.plurals.today_streak, streak, streak)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(start = 8.dp)
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(16.dp),
        )
        AnimatedContent(
            targetState = streak,
            transitionSpec = {
                val up = targetState > initialState
                slideInVertically { if (up) it else -it } + fadeIn() togetherWith
                    slideOutVertically { if (up) -it else it } + fadeOut()
            },
            label = "streak",
        ) { value ->
            Text(
                text = value.toString(),
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/**
 * "+N XP" that pops up over the checkbox, rises and fades away. It takes up no layout space,
 * so the row does not move while it plays.
 */
@Composable
private fun FloatingXp(xp: Int) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 1100, easing = LinearOutSlowInEasing))
    }
    val rise = with(LocalDensity.current) { 44.dp.toPx() }
    Text(
        text = signedXp(xp),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        modifier = Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
                layout(0, 0) { placeable.place(-placeable.width / 2, -placeable.height / 2) }
            }
            .graphicsLayer {
                val p = progress.value
                translationY = -rise * p
                // Pops in quickly, then fades out over the second half of the rise.
                val pop = (p / 0.15f).coerceAtMost(1f)
                scaleX = 0.6f + 0.4f * pop
                scaleY = scaleX
                alpha = if (p < 0.5f) pop else 1f - (p - 0.5f) / 0.5f
            }
            .clearAndSetSemantics { },
    )
}

/** Sadistic mode: a mocking remark about today's progress, above the list. */
@Composable
private fun TauntBanner(completed: Int, total: Int) {
    // A new remark is picked whenever the progress changes, and kept until then.
    val roll = remember(completed, total) { Random.nextInt(1_000) }
    val untouched = stringArrayResource(R.array.taunt_banner_untouched)
    val some = stringArrayResource(R.array.taunt_banner_some)
    val done = stringArrayResource(R.array.taunt_banner_done)
    val nothingDue = stringArrayResource(R.array.taunt_banner_nothing_due)
    val remaining = pluralStringResource(
        R.plurals.taunt_banner_remaining,
        total - completed,
        total - completed,
    )
    val text = when {
        total == 0 -> nothingDue[roll % nothingDue.size]
        completed == 0 -> untouched[roll % untouched.size]
        completed >= total -> done[roll % done.size]
        roll % 2 == 0 -> remaining
        else -> some[roll % some.size]
    }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Icon(Icons.Filled.SentimentVeryDissatisfied, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            AnimatedContent(
                targetState = text,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "taunt",
            ) { shown ->
                Text(shown, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 24.dp),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun NotDueHeader(
    count: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "notDueArrow")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = stringResource(R.string.today_not_due, count),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Filled.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rotate(rotation),
        )
    }
}

/**
 * A habit not due today: it cannot be ticked, but it opens on a tap and, in edit mode, can be
 * edited or deleted. Its days are shown instead of the XP a completion would give.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NotDueHabitRow(
    habit: Habit,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val days = habit.activeDays.sorted()
        .joinToString(", ") { it.getDisplayName(TextStyle.SHORT, locale) }
    ListItem(
        modifier = modifier.combinedClickable(
            onClick = { if (!isEditMode) onClick() },
            onLongClick = { if (!isEditMode) onLongClick() },
        ),
        leadingContent = {
            Icon(
                HabitIcons.iconFor(habit.iconKey),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        headlineContent = {
            Text(habit.name, color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        supportingContent = {
            Text(
                categoriesLabel(habit.categories) + " · " +
                    stringResource(R.string.xp_amount, habit.baseXp) + " · " + days,
            )
        },
        trailingContent = if (isEditMode) {
            {
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        } else {
            null
        },
    )
}

@Composable
private fun ActionsHeader(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.today_actions_title),
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 4.dp),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QuickActionRow(
    item: QuickActionItem,
    isEditMode: Boolean,
    onPerform: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val action = item.action
    ListItem(
        modifier = modifier.combinedClickable(
            onClick = { if (!isEditMode) onClick() },
            onLongClick = { if (!isEditMode) onLongClick() },
        ),
        leadingContent = {
            Icon(HabitIcons.iconFor(action.iconKey), contentDescription = null)
        },
        headlineContent = { Text(action.name) },
        supportingContent = {
            Row(Modifier.singleLineBaselines()) {
                Text(categoriesLabel(action.categories) + " · " + signedXp(action.xpPerPress) + " · ")
                // The daily counter rolls up (or down) whenever it changes.
                AnimatedContent(
                    targetState = item.todayCount,
                    transitionSpec = {
                        val up = targetState > initialState
                        slideInVertically { if (up) it else -it } + fadeIn() togetherWith
                            slideOutVertically { if (up) -it else it } + fadeOut()
                    },
                    label = "actionCount",
                ) { count ->
                    Text(stringResource(R.string.today_action_count, count))
                }
            }
        },
        trailingContent = {
            if (isEditMode) {
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            } else {
                FilledTonalIconButton(
                    onClick = onPerform,
                    colors = if (action.isPositive) {
                        IconButtonDefaults.filledTonalIconButtonColors()
                    } else {
                        IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    },
                ) {
                    Icon(
                        imageVector = if (action.isPositive) Icons.Filled.Add else Icons.Filled.Remove,
                        contentDescription = stringResource(
                            if (action.isPositive) R.string.action_give_xp else R.string.action_take_xp,
                        ),
                    )
                }
            }
        },
    )
}
