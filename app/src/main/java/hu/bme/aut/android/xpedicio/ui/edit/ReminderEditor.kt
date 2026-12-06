package hu.bme.aut.android.xpedicio.ui.edit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.domain.ReminderPlan
import hu.bme.aut.android.xpedicio.model.ReminderMode
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

private fun LocalTime.formatted(): String = format(TimeFormat)

/** Which time the open time picker sets. */
private enum class PickerTarget { ENABLE, START, END, ADD }

/**
 * The reminder part of the habit form: off, or once a day, repeating at an interval between
 * two times, or at a list of times.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ReminderEditor(
    state: HabitEditUiState,
    onEnable: (LocalTime) -> Unit,
    onDisable: () -> Unit,
    onModeChange: (ReminderMode) -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onEndChange: (LocalTime) -> Unit,
    onIntervalChange: (Int) -> Unit,
    onTimeAdd: (LocalTime) -> Unit,
    onTimeRemove: (LocalTime) -> Unit,
) {
    var picker by rememberSaveable { mutableStateOf<PickerTarget?>(null) }
    var editingInterval by rememberSaveable { mutableStateOf(false) }

    if (!state.reminderEnabled) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.edit_reminder_none),
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(onClick = { picker = PickerTarget.ENABLE }) {
                Text(stringResource(R.string.edit_reminder_set))
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ReminderMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = state.reminderMode == mode,
                        onClick = { onModeChange(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index, ReminderMode.entries.size),
                        // No check mark, so the labels fit.
                        icon = {},
                    ) {
                        Text(stringResource(mode.labelRes), maxLines = 1)
                    }
                }
            }

            AnimatedContent(
                targetState = state.reminderMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "reminderMode",
            ) { mode ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (mode) {
                        ReminderMode.ONCE -> TimeRow(
                            label = stringResource(R.string.reminder_time),
                            time = state.reminderTime,
                            onClick = { picker = PickerTarget.START },
                        )

                        ReminderMode.INTERVAL -> {
                            TimeRow(
                                label = stringResource(R.string.reminder_start),
                                time = state.reminderTime,
                                onClick = { picker = PickerTarget.START },
                            )
                            TimeRow(
                                label = stringResource(R.string.reminder_end),
                                time = state.reminderEndTime,
                                onClick = { picker = PickerTarget.END },
                            )
                            Text(
                                text = stringResource(R.string.reminder_every),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ReminderPlan.INTERVAL_OPTIONS.forEach { minutes ->
                                    FilterChip(
                                        selected = state.reminderIntervalMinutes == minutes,
                                        onClick = { onIntervalChange(minutes) },
                                        label = { Text(intervalLabel(minutes)) },
                                    )
                                }
                                // Any other interval, typed in; shows it once chosen.
                                val isCustom =
                                    state.reminderIntervalMinutes !in ReminderPlan.INTERVAL_OPTIONS
                                FilterChip(
                                    selected = isCustom,
                                    onClick = { editingInterval = true },
                                    label = {
                                        Text(
                                            if (isCustom) {
                                                intervalLabel(state.reminderIntervalMinutes)
                                            } else {
                                                stringResource(R.string.reminder_interval_custom)
                                            },
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                                        )
                                    },
                                )
                            }
                        }

                        ReminderMode.TIMES -> FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            state.reminderTimes.forEach { time ->
                                val label = time.formatted()
                                InputChip(
                                    selected = false,
                                    onClick = { onTimeRemove(time) },
                                    label = { Text(label) },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = stringResource(
                                                R.string.reminder_remove_time,
                                                label,
                                            ),
                                            modifier = Modifier.size(InputChipDefaults.IconSize),
                                        )
                                    },
                                )
                            }
                            AssistChip(
                                onClick = { picker = PickerTarget.ADD },
                                label = { Text(stringResource(R.string.reminder_add_time)) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(InputChipDefaults.IconSize),
                                    )
                                },
                            )
                        }
                    }
                }
            }

            ReminderSummary(state)

            TextButton(onClick = onDisable) {
                Text(stringResource(R.string.reminder_turn_off))
            }
        }
    }

    if (editingInterval) {
        IntervalDialog(
            initialMinutes = state.reminderIntervalMinutes,
            onConfirm = {
                onIntervalChange(it)
                editingInterval = false
            },
            onDismiss = { editingInterval = false },
        )
    }

    picker?.let { target ->
        TimePickerDialog(
            initial = when (target) {
                PickerTarget.END -> state.reminderEndTime
                PickerTarget.ADD -> state.reminderTimes.lastOrNull()?.plusHours(1)
                    ?: state.reminderTime
                else -> state.reminderTime
            },
            onConfirm = { time ->
                when (target) {
                    PickerTarget.ENABLE -> onEnable(time)
                    PickerTarget.START -> onTimeChange(time)
                    PickerTarget.END -> onEndChange(time)
                    PickerTarget.ADD -> onTimeAdd(time)
                }
                picker = null
            },
            onDismiss = { picker = null },
        )
    }
}

private val ReminderMode.labelRes: Int
    get() = when (this) {
        ReminderMode.ONCE -> R.string.reminder_mode_once
        ReminderMode.INTERVAL -> R.string.reminder_mode_interval
        ReminderMode.TIMES -> R.string.reminder_mode_times
    }

/** "30 perc", "2 óra" or "1 óra 15 perc". */
@Composable
private fun intervalLabel(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    val hoursText = pluralStringResource(R.plurals.reminder_interval_hours, hours, hours)
    val minutesText = stringResource(R.string.reminder_interval_minutes, rest)
    return when {
        hours == 0 -> minutesText
        rest == 0 -> hoursText
        else -> "$hoursText $minutesText"
    }
}

/** Typing in the interval of a repeating reminder, as hours and minutes. */
@Composable
private fun IntervalDialog(
    initialMinutes: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var hours by rememberSaveable { mutableStateOf((initialMinutes / 60).toString()) }
    var minutes by rememberSaveable { mutableStateOf((initialMinutes % 60).toString()) }
    val total = (hours.toIntOrNull() ?: 0) * 60 + (minutes.toIntOrNull() ?: 0)
    val valid = (minutes.toIntOrNull() ?: 0) < 60 && total in ReminderPlan.INTERVAL_RANGE
    val range = ReminderPlan.INTERVAL_RANGE
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reminder_interval_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NumberField(
                        value = hours,
                        onValueChange = { hours = it },
                        suffix = stringResource(R.string.reminder_interval_hour_unit),
                        isError = !valid,
                        modifier = Modifier.weight(1f),
                    )
                    NumberField(
                        value = minutes,
                        onValueChange = { minutes = it },
                        suffix = stringResource(R.string.reminder_interval_minute_unit),
                        isError = !valid,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = stringResource(
                        R.string.reminder_interval_range,
                        intervalLabel(range.first),
                        intervalLabel(range.last),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (valid) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(total) }, enabled = valid) {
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

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    suffix: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        // Digits only, at most three.
        onValueChange = { new -> if (new.length <= 3 && new.all { it.isDigit() }) onValueChange(new) },
        suffix = { Text(suffix) },
        isError = isError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

/** A label with the chosen time on a button that opens the time picker. */
@Composable
private fun TimeRow(label: String, time: LocalTime, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onClick) { Text(time.formatted()) }
    }
}

/** How many reminders a day, and when; or what is wrong with the settings. */
@Composable
private fun ReminderSummary(state: HabitEditUiState) {
    val error = when {
        state.isReminderValid -> null
        state.reminderMode == ReminderMode.INTERVAL -> stringResource(R.string.reminder_invalid_range)
        else -> stringResource(R.string.reminder_times_empty)
    }
    if (error != null) {
        Text(
            text = error,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
        return
    }
    val times = state.reminderTimesOfDay
    if (state.reminderMode == ReminderMode.ONCE || times.isEmpty()) return
    Text(
        text = pluralStringResource(
            R.plurals.reminder_summary,
            times.size,
            times.size,
            times.joinToString(", ") { it.formatted() },
        ),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initial: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val timeState = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(timeState.hour, timeState.minute)) }) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        text = { TimePicker(state = timeState) },
    )
}
