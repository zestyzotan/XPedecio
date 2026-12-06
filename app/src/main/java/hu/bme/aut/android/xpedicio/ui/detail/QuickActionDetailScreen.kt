package hu.bme.aut.android.xpedicio.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.data.QuickAction
import hu.bme.aut.android.xpedicio.ui.components.ActivityHeatmap
import hu.bme.aut.android.xpedicio.ui.components.categoriesLabel
import hu.bme.aut.android.xpedicio.ui.components.signedXp
import hu.bme.aut.android.xpedicio.ui.icons.HabitIcons

/** A quick action's statistics and activity heatmap. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: QuickActionDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val action = state.action

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(action?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    if (action != null) {
                        IconButton(onClick = { onEdit(action.id) }) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = stringResource(R.string.action_edit),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (action == null) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ActionHeader(action)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    title = stringResource(R.string.action_detail_today),
                    value = stringResource(R.string.action_detail_times, state.todayCount),
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    title = pluralStringResource(
                        R.plurals.action_detail_average,
                        state.averageDays,
                        state.averageDays,
                    ),
                    value = String.format(LocalConfiguration.current.locales[0], "%.1f×", state.dailyAverage),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    title = stringResource(R.string.action_detail_total),
                    value = stringResource(R.string.action_detail_times, state.totalCount),
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    title = stringResource(R.string.action_detail_total_xp),
                    value = signedXp(state.totalXp),
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = stringResource(R.string.detail_activity),
                style = MaterialTheme.typography.titleMedium,
            )
            ActivityHeatmap(
                countsByDate = state.countsByDate,
                today = state.today,
                baseColor = if (action.isPositive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                describe = { _, count ->
                    pluralStringResource(R.plurals.action_detail_day, count, count) +
                        " · " + signedXp(count * action.xpPerPress)
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ActionHeader(action: QuickAction) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = HabitIcons.iconFor(action.iconKey),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )
        Column {
            Text(action.name, style = MaterialTheme.typography.titleLarge)
            Text(
                text = categoriesLabel(action.categories) + " · " +
                    stringResource(R.string.action_detail_per_press, signedXp(action.xpPerPress)),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
