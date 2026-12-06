package hu.bme.aut.android.xpedicio.ui.edit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.model.Category
import hu.bme.aut.android.xpedicio.ui.components.XpPicker
import java.time.DayOfWeek
import java.time.format.TextStyle

/** Form for creating or editing a habit. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitEditScreen(
    onDone: () -> Unit,
    viewModel: HabitEditViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (state.isEditing) R.string.edit_title_edit
                            else R.string.edit_title_new,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    if (state.isEditing) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.action_delete),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        // Build the form only once the item is loaded, with its real values, so nothing
        // jumps around (and the XP wheel does not roll); then fade it in gently.
        AnimatedVisibility(
            visible = state.isLoaded,
            enter = fadeIn(tween(durationMillis = 350, delayMillis = 100)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text(stringResource(R.string.edit_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                SectionLabel(stringResource(R.string.edit_icon_label))
                IconPicker(selectedKey = state.iconKey, onSelect = viewModel::onIconChange)

                SectionLabel(stringResource(R.string.edit_category_label))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Category.entries.forEach { category ->
                        FilterChip(
                            selected = category in state.categories,
                            onClick = { viewModel.onToggleCategory(category) },
                            label = { Text(stringResource(category.displayNameRes)) },
                        )
                    }
                }

                SectionLabel(stringResource(R.string.edit_xp_label))
                XpPicker(value = state.baseXp, onValueChange = viewModel::onXpChange)

                SectionLabel(stringResource(R.string.edit_days_label))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val locale = LocalConfiguration.current.locales[0]
                    DayOfWeek.values().forEach { day ->
                        FilterChip(
                            selected = day in state.activeDays,
                            onClick = { viewModel.onToggleDay(day) },
                            label = {
                                Text(day.getDisplayName(TextStyle.SHORT, locale))
                            },
                        )
                    }
                }

                SectionLabel(stringResource(R.string.edit_reminder_label))
                ReminderEditor(
                    state = state,
                    onEnable = viewModel::onReminderEnable,
                    onDisable = viewModel::onReminderDisable,
                    onModeChange = viewModel::onReminderModeChange,
                    onTimeChange = viewModel::onReminderTimeChange,
                    onEndChange = viewModel::onReminderEndChange,
                    onIntervalChange = viewModel::onReminderIntervalChange,
                    onTimeAdd = viewModel::onReminderTimeAdd,
                    onTimeRemove = viewModel::onReminderTimeRemove,
                )

                Button(
                    onClick = { viewModel.save(onDone) },
                    enabled = state.canSave,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.delete(onDone)
                }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
internal fun SectionLabel(text: String) {
    Text(text = text, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
}
