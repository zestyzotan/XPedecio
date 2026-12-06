package hu.bme.aut.android.xpedicio.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.xpedicio.R
import kotlinx.coroutines.launch

/**
 * Today's progress as a ring around the app logo, with a "3/5" counter next to it. The ring
 * fills with a spring; when every habit is done it changes color, the logo jumps and a
 * glow ripples out of it.
 */
@Composable
fun DailyProgressRing(
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val fraction = if (total == 0) 0f else completed.toFloat() / total
    val allDone = total > 0 && completed == total
    val progress by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow,
        ),
        label = "dailyProgress",
    )
    val ringColor by animateColorAsState(
        if (allDone) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
        label = "ringColor",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    // Celebration when the last habit of the day is ticked off. Only a tick celebrates:
    // opening the app with everything already done (or loading the list) does not.
    val logoScale = remember { Animatable(1f) }
    val burst = remember { Animatable(0f) }
    val previous = remember { intArrayOf(-1, -1) } // completed, total
    LaunchedEffect(completed, total) {
        val (previousCompleted, previousTotal) = previous
        previous[0] = completed
        previous[1] = total
        if (allDone && previousTotal == total && previousCompleted in 0 until completed) {
            launch {
                logoScale.animateTo(1.35f, tween(160))
                logoScale.animateTo(
                    1f,
                    spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
                )
            }
            burst.snapTo(0f)
            burst.animateTo(1f, tween(700))
        }
    }

    val description = stringResource(R.string.today_progress, completed, total)
    Row(
        modifier = modifier
            .padding(end = 8.dp)
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AnimatedContent(
            targetState = completed,
            transitionSpec = {
                val up = targetState > initialState
                (slideInVertically { if (up) it else -it } + fadeIn()) togetherWith
                    (slideOutVertically { if (up) -it else it } + fadeOut())
            },
            label = "completedCount",
        ) { count ->
            Text(
                text = "$count/$total",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ringColor,
            )
        }

        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 4.dp.toPx()
                val inset = strokeWidth / 2
                val arcSize = Size(
                    size.width - strokeWidth,
                    size.height - strokeWidth,
                )
                val topLeft = Offset(inset, inset)
                // Glow ripple of the celebration.
                if (burst.value in 0.001f..0.999f) {
                    drawCircle(
                        color = ringColor.copy(alpha = 0.35f * (1f - burst.value)),
                        radius = size.minDimension / 2 * (1f + burst.value * 0.6f),
                    )
                }
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(strokeWidth),
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round),
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                tint = ringColor,
                modifier = Modifier
                    .size(44.dp)
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                    },
            )
        }
    }
}
