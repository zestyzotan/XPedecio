package hu.bme.aut.android.xpedicio.ui.levelup

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.domain.LevelChangeEvent
import hu.bme.aut.android.xpedicio.ui.icons.CategoryIcons
import kotlinx.coroutines.delay

private const val DISPLAY_MILLIS = 2_500L

/**
 * Shows queued level changes one after another as an animated banner at the top of the
 * screen. A level-up pops in with a bounce and a spinning star; a level loss drops in,
 * shakes and uses the error colors. Each banner disappears after [DISPLAY_MILLIS] or when
 * tapped.
 */
@Composable
fun LevelUpOverlay(
    modifier: Modifier = Modifier,
    viewModel: LevelUpViewModel = hiltViewModel(),
) {
    val pending by viewModel.pending.collectAsStateWithLifecycle()
    val current = pending.firstOrNull()

    LaunchedEffect(current) {
        if (current != null) {
            delay(DISPLAY_MILLIS)
            viewModel.dismissCurrent()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedContent(
            targetState = current,
            transitionSpec = {
                val enter = if (targetState?.isLevelUp == false) {
                    // Level loss: falls in from above and settles heavily.
                    fadeIn(tween(150)) + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    ) { -it * 2 }
                } else {
                    fadeIn(tween(200)) +
                        scaleIn(
                            initialScale = 0.4f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow,
                            ),
                        ) +
                        slideInVertically { -it }
                }
                enter togetherWith (fadeOut(tween(200)) + scaleOut(targetScale = 0.8f))
            },
            label = "levelChange",
        ) { event ->
            if (event != null) {
                if (event.isLevelUp) {
                    LevelUpBanner(event = event, onClick = viewModel::dismissCurrent)
                } else {
                    LevelDownBanner(event = event, onClick = viewModel::dismissCurrent)
                }
            }
        }
    }
}

@Composable
private fun LevelUpBanner(event: LevelChangeEvent, onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "levelUpIcon")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3_000, easing = LinearEasing)),
        label = "rotation",
    )
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    LevelBanner(
        title = stringResource(R.string.levelup_title),
        text = if (event.category == null) {
            stringResource(R.string.levelup_overall, event.newLevel)
        } else {
            stringResource(
                R.string.levelup_category,
                stringResource(event.category.displayNameRes),
                event.newLevel,
            )
        },
        icon = {
            Icon(
                imageVector = event.category?.let { CategoryIcons.iconFor(it) } ?: Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier
                    .size(36.dp)
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                        if (event.category == null) rotationZ = rotation
                    },
            )
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        onClick = onClick,
    )
}

@Composable
private fun LevelDownBanner(event: LevelChangeEvent, onClick: () -> Unit) {
    // The banner shakes once when it lands.
    val shake = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(250)
        listOf(14f, -12f, 9f, -6f, 3f, 0f).forEach { target ->
            shake.animateTo(target, tween(durationMillis = 55))
        }
    }
    // The icon keeps sinking and fading, like something slipping away.
    val transition = rememberInfiniteTransition(label = "levelDownIcon")
    val sink by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_200, easing = FastOutSlowInEasing)),
        label = "sink",
    )

    LevelBanner(
        title = stringResource(R.string.leveldown_title),
        text = if (event.category == null) {
            stringResource(R.string.leveldown_overall, event.newLevel)
        } else {
            stringResource(
                R.string.leveldown_category,
                stringResource(event.category.displayNameRes),
                event.newLevel,
            )
        },
        icon = {
            Icon(
                imageVector = event.category?.let { CategoryIcons.iconFor(it) }
                    ?: Icons.AutoMirrored.Filled.TrendingDown,
                contentDescription = null,
                modifier = Modifier
                    .size(36.dp)
                    .graphicsLayer {
                        translationY = sink * 8.dp.toPx()
                        alpha = 1f - sink * 0.6f
                    },
            )
        },
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        onClick = onClick,
        modifier = Modifier.offset { IntOffset(shake.value.dp.roundToPx(), 0) },
    )
}

@Composable
private fun LevelBanner(
    title: String,
    text: String,
    icon: @Composable () -> Unit,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            icon()
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(text = text, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
