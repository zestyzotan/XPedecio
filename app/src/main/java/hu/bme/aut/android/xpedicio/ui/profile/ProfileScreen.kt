package hu.bme.aut.android.xpedicio.ui.profile

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.ui.components.CategoryRadarChart
import hu.bme.aut.android.xpedicio.ui.components.RadarEntry
import hu.bme.aut.android.xpedicio.ui.icons.CategoryIcons

/** The overall level, the category balance chart and the level of each category. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.profile_title)) }) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            // Padding inside the list, so the glow of the level card is not cut off.
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { OverallLevelCard(state) }
            if (state.categories.isNotEmpty()) {
                item {
                    val radarEntries = state.categories.map {
                        RadarEntry(stringResource(it.category.displayNameRes), it.xp)
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.profile_radar),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            CategoryRadarChart(
                                entries = radarEntries,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    text = stringResource(R.string.profile_categories),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(state.categories, key = { it.category.name }) { categoryLevel ->
                CategoryLevelRow(categoryLevel)
            }
        }
    }
}

/**
 * The overall level, decorated with the effects of the level's tier (see [LevelTiers]), and
 * the level where the next effects come. With the developer option on, tapping the card
 * previews the tiers one by one; after the last one it shows the user's own again.
 */
@Composable
private fun OverallLevelCard(state: ProfileUiState) {
    var previewIndex by rememberSaveable { mutableIntStateOf(-1) }
    LaunchedEffect(state.levelEffectPreview) {
        if (!state.levelEffectPreview) previewIndex = -1
    }
    val preview = LevelTiers.all.getOrNull(previewIndex)
    val tier = preview ?: LevelTiers.tierFor(state.level)
    val nextTier = LevelTiers.nextTier(state.level)
    LevelEffectCard(
        tier = tier,
        modifier = Modifier.fillMaxWidth(),
        onClick = if (state.levelEffectPreview) {
            { previewIndex = if (previewIndex + 1 < LevelTiers.all.size) previewIndex + 1 else -1 }
        } else {
            null
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val levelStyle = MaterialTheme.typography.headlineMedium
                // On a light card the palette's lightest colors are darkened, so the number
                // stays readable.
                val lightCard = MaterialTheme.colorScheme.surface.luminance() > 0.5f
                Text(
                    text = stringResource(R.string.profile_level, state.level),
                    style = if (tier?.gradientText == true) {
                        val colors = tier.colors.map {
                            if (lightCard && it.luminance() > 0.45f) lerp(it, Color.Black, 0.4f) else it
                        }
                        levelStyle.copy(brush = Brush.linearGradient(colors))
                    } else {
                        levelStyle
                    },
                )
                if (tier != null) TierBadge(tier)
            }
            val levelProgress by animateFloatAsState(
                targetValue = state.levelProgress,
                animationSpec = tween(durationMillis = 800),
                label = "levelProgress",
            )
            LinearProgressIndicator(
                progress = { levelProgress },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.profile_xp_to_next, state.xpToNextLevel),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.profile_total_xp, state.totalXp),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = if (preview != null) {
                    stringResource(R.string.profile_tier_preview, preview.minLevel)
                } else if (nextTier != null) {
                    stringResource(
                        R.string.profile_next_tier,
                        nextTier.minLevel,
                        stringResource(nextTier.nameRes),
                    )
                } else {
                    stringResource(R.string.profile_all_tiers)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** The tier's name on a pill tinted with its palette. */
@Composable
private fun TierBadge(tier: LevelTier) {
    val shape = RoundedCornerShape(50)
    Text(
        text = stringResource(tier.nameRes),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(
                Brush.horizontalGradient(tier.colors.map { it.copy(alpha = 0.3f) }),
                shape,
            )
            .border(1.dp, Brush.horizontalGradient(tier.colors), shape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

@Composable
private fun CategoryLevelRow(categoryLevel: CategoryLevel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = CategoryIcons.iconFor(categoryLevel.category),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(categoryLevel.category.displayNameRes),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Text(
                text = stringResource(R.string.profile_level, categoryLevel.level),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        val progress by animateFloatAsState(
            targetValue = categoryLevel.progress,
            animationSpec = tween(durationMillis = 800),
            label = "categoryProgress",
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.profile_total_xp, categoryLevel.xp),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
