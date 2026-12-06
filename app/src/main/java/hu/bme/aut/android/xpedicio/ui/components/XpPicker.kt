package hu.bme.aut.android.xpedicio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.domain.XpCalculator
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs

private val ItemWidth = 56.dp

/**
 * A horizontal number wheel for choosing an XP value. Swipe it sideways and it snaps to the
 * number in the middle; tap the middle number to type a value instead, or tap any other
 * number to roll to it.
 */
@Composable
fun XpPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = XpCalculator.XP_RANGE,
) {
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (value.coerceIn(range) - range.first),
    )
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    var showInput by remember { mutableStateOf(false) }

    // True while the wheel rolls by itself (to a loaded, typed or tapped value). The numbers
    // passing through the middle meanwhile are not selections and must not be reported,
    // otherwise they would overwrite the value the wheel is rolling to.
    var isAutoScrolling by remember { mutableStateOf(false) }

    suspend fun rollTo(index: Int) {
        isAutoScrolling = true
        try {
            // Jump close to far-away targets first, so the roll stays short.
            val distance = index - listState.firstVisibleItemIndex
            if (abs(distance) > 15) {
                listState.scrollToItem(if (distance > 0) index - 15 else index + 15)
            }
            listState.animateScrollToItem(index)
        } finally {
            isAutoScrolling = false
        }
    }

    // The item whose center is closest to the middle of the wheel.
    val centeredIndex by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo
                .minByOrNull { abs(it.offset + it.size / 2 - center) }
                ?.index
                ?: listState.firstVisibleItemIndex
        }
    }

    // Report every number that rolls into the middle, with a light tick.
    LaunchedEffect(listState) {
        snapshotFlow { centeredIndex }
            .distinctUntilChanged()
            .drop(1)
            .collect { index ->
                if (!isAutoScrolling) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    currentOnValueChange(range.first + index)
                }
            }
    }

    // Roll to values set from outside (loading a habit, typing a number). While the user is
    // dragging, the value follows the wheel, so there is nothing to do.
    LaunchedEffect(value) {
        val target = value.coerceIn(range) - range.first
        if (target != centeredIndex && (isAutoScrolling || !listState.isScrollInProgress)) {
            rollTo(target)
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            contentAlignment = Alignment.Center,
        ) {
            val sidePadding = (maxWidth - ItemWidth) / 2
            val itemWidthPx = with(LocalDensity.current) {
                ItemWidth.toPx()
            }

            // Highlight behind the selected number.
            Box(
                modifier = Modifier
                    .width(ItemWidth + 8.dp)
                    .fillMaxHeight()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            )

            LazyRow(
                state = listState,
                flingBehavior = rememberSnapFlingBehavior(listState),
                contentPadding = PaddingValues(horizontal = sidePadding),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(count = range.last - range.first + 1) { index ->
                    val isCentered = index == centeredIndex
                    Box(
                        modifier = Modifier
                            .width(ItemWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                // Numbers shrink and fade towards the edges of the wheel.
                                val info = listState.layoutInfo
                                val item = info.visibleItemsInfo.firstOrNull { it.index == index }
                                if (item != null) {
                                    val center = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                                    val distance =
                                        abs(item.offset + item.size / 2f - center) / itemWidthPx
                                    val scale = (1f - distance * 0.12f).coerceIn(0.6f, 1f)
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = (1f - distance * 0.22f).coerceIn(0.15f, 1f)
                                }
                            }
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                if (isCentered) showInput = true
                                else scope.launch {
                                    rollTo(index)
                                    currentOnValueChange(range.first + index)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = (range.first + index).toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCentered) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
        Text(
            text = stringResource(R.string.xp_picker_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }

    if (showInput) {
        XpInputDialog(
            initial = value,
            range = range,
            onConfirm = { typed ->
                showInput = false
                onValueChange(typed)
            },
            onDismiss = { showInput = false },
        )
    }
}

@Composable
private fun XpInputDialog(
    initial: Int,
    range: IntRange,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialText = initial.toString()
    var text by remember {
        mutableStateOf(TextFieldValue(initialText, selection = TextRange(0, initialText.length)))
    }
    val parsed = text.text.toIntOrNull()
    val isValid = parsed != null && parsed in range
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.xp_input_title)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { new ->
                    if (new.text.length <= 3 && new.text.all { it.isDigit() }) text = new
                },
                suffix = { Text("XP") },
                singleLine = true,
                isError = !isValid,
                supportingText = {
                    Text(stringResource(R.string.xp_input_range, range.first, range.last))
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (isValid) onConfirm(parsed!!) }),
                modifier = Modifier.focusRequester(focusRequester),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(parsed!!) }, enabled = isValid) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
