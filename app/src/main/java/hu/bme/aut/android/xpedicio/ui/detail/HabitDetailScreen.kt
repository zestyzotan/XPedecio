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
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.data.Habit
import hu.bme.aut.android.xpedicio.ui.components.HabitCalendar
import hu.bme.aut.android.xpedicio.ui.components.categoriesLabel
import hu.bme.aut.android.xpedicio.ui.icons.HabitIcons
import kotlin.math.roundToInt

/** A habit's statistics and month calendar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: HabitDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val habit = state.habit

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(habit?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    if (habit != null) {
                        IconButton(onClick = { onEdit(habit.id) }) {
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
        if (habit == null) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HabitHeader(habit)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    title = stringResource(R.string.detail_current_streak),
                    value = pluralStringResource(R.plurals.detail_streak_days, state.currentStreak, state.currentStreak),
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    title = stringResource(R.string.detail_longest_streak),
                    value = pluralStringResource(R.plurals.detail_streak_days, state.longestStreak, state.longestStreak),
                    modifier = Modifier.weight(1f),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RateCard(
                    title = stringResource(R.string.detail_weekly_rate),
                    rate = state.weeklyRate,
                    modifier = Modifier.weight(1f),
                )
                RateCard(
                    title = stringResource(R.string.detail_monthly_rate),
                    rate = state.monthlyRate,
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = stringResource(R.string.detail_activity),
                style = MaterialTheme.typography.titleMedium,
            )
            HabitCalendar(
                activeDays = habit.activeDays,
                createdAt = habit.createdAt,
                completedDates = state.completedDates,
                today = state.today,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun HabitHeader(habit: Habit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = HabitIcons.iconFor(habit.iconKey),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )
        Column {
            Text(habit.name, style = MaterialTheme.typography.titleLarge)
            Text(
                text = categoriesLabel(habit.categories) +
                    " · " +
                    stringResource(R.string.xp_amount, habit.baseXp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
internal fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun RateCard(title: String, rate: Float, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Text(
                text = stringResource(R.string.detail_percent, (rate * 100).roundToInt()),
                style = MaterialTheme.typography.headlineSmall,
            )
            LinearProgressIndicator(
                progress = { rate },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
