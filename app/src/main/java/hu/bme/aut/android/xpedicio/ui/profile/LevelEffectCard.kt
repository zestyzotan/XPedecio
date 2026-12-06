package hu.bme.aut.android.xpedicio.ui.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

private val CardCorner = 12.dp

/**
 * A card decorated according to [tier]: a colored border, a glow around it, streaks running
 * along the border, and stars, embers, light sweeps, explosions and a nebula inside, as the
 * tier allows. Without a tier it is a plain card.
 */
@Composable
fun LevelEffectCard(
    tier: LevelTier?,
    modifier: Modifier = Modifier,
    /** Makes the card clickable; null leaves it a plain card. */
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val time by effectTime(enabled = tier != null)
    val shape = RoundedCornerShape(CardCorner)

    Box(
        modifier = modifier.drawBehind {
            if (tier != null && tier.glow > 0) drawGlow(tier, time)
        },
    ) {
        val cardContent: @Composable ColumnScope.() -> Unit = {
            Box {
                if (tier != null) {
                    val stars = remember(tier) { Particles(tier.sparkles, seed = 7) }
                    val embers = remember(tier) { Particles(tier.embers, seed = 13) }
                    Canvas(Modifier.matchParentSize()) {
                        if (tier.nebula) drawNebula(tier, time)
                        if (tier.shimmer) drawShimmer(time)
                        drawSparkles(tier, stars, time)
                        drawEmbers(tier, embers, time)
                        if (tier.burstEvery > 0f) drawBurst(tier, time)
                    }
                }
                Column(content = content)
            }
        }
        if (onClick != null) {
            Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = shape, content = cardContent)
        } else {
            Card(modifier = Modifier.fillMaxWidth(), shape = shape, content = cardContent)
        }
        if (tier != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .drawBehind {
                        drawTierBorder(tier, time)
                        if (tier.comets > 0) drawComets(tier, time)
                    },
            )
        }
    }
}

/**
 * Seconds since the effects started, advancing every frame while the screen is at least
 * started, so nothing is animated in the background.
 */
@Composable
private fun effectTime(enabled: Boolean) = run {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    produceState(0f, enabled, lifecycle) {
        if (!enabled) return@produceState
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val start = withFrameNanos { it } -
                (value * 1_000_000_000L).toLong()
            while (true) {
                withFrameNanos { now ->
                    value = (now - start) / 1_000_000_000f
                }
            }
        }
    }
}

/** Fixed random positions and rhythms, so the particles do not jump between frames. */
private class Particles(count: Int, seed: Int) {
    private val random = Random(seed)
    val x = FloatArray(count) { random.nextFloat() }
    val y = FloatArray(count) { random.nextFloat() }
    val speed = FloatArray(count) { 0.6f + random.nextFloat() }
    val phase = FloatArray(count) { random.nextFloat() * 2f * PI.toFloat() }
    val size get() = x.size
}

private fun LevelTier.color(index: Int) = colors[index.mod(colors.size)]

/** A palette going around the card, turning slowly. */
private fun LevelTier.sweepBrush(center: Offset, time: Float): Brush {
    val shift = time * 0.08f
    val steps = 36
    val stops = Array(steps + 1) { i ->
        val t = i / steps.toFloat()
        val position = (t + shift) * colors.size
        val from = colors[floor(position).toInt().mod(colors.size)]
        val to = colors[(floor(position).toInt() + 1).mod(colors.size)]
        t to lerp(from, to, position - floor(position))
    }
    return Brush.sweepGradient(*stops, center = center)
}

private fun DrawScope.cornerPx() = CardCorner.toPx()

private fun DrawScope.drawTierBorder(tier: LevelTier, time: Float) {
    val width = (if (tier.minLevel >= 100) 3.dp else 2.dp).toPx()
    val brush = when (tier.border) {
        TierBorder.Solid -> SolidColor(tier.colors.first())
        // A sheen sliding slowly along the border.
        TierBorder.Gradient -> {
            val x = time * size.width * 0.25f
            Brush.linearGradient(
                colors = listOf(tier.colors[1], tier.colors[0], tier.colors[2], tier.colors[0]),
                start = Offset(x, 0f),
                end = Offset(x + size.width * 0.8f, size.height),
                tileMode = TileMode.Mirror,
            )
        }
        TierBorder.Rainbow -> tier.sweepBrush(center, time)
    }
    drawRoundRect(
        brush = brush,
        topLeft = Offset(width / 2, width / 2),
        size = Size(size.width - width, size.height - width),
        cornerRadius = CornerRadius(cornerPx() - width / 2),
        style = Stroke(width),
    )
}

/** Soft light around the card, made of fading outlines; with glow 2 it breathes. */
private fun DrawScope.drawGlow(tier: LevelTier, time: Float) {
    val intensity = if (tier.glow >= 2) 0.65f + 0.35f * sin(time * 2.2f) else 0.8f
    val brush = if (tier.border == TierBorder.Rainbow) {
        tier.sweepBrush(center, time)
    } else {
        SolidColor(tier.colors.first())
    }
    val layers = 8
    val step = 1.6.dp.toPx()
    for (i in 1..layers) {
        val spread = i * step
        drawRoundRect(
            brush = brush,
            topLeft = Offset(-spread, -spread),
            size = Size(size.width + 2 * spread, size.height + 2 * spread),
            cornerRadius = CornerRadius(cornerPx() + spread),
            alpha = (0.34f * intensity * (1f - i / (layers + 1f))).coerceIn(0f, 1f),
            style = Stroke(step * 1.3f),
        )
    }
}

/** Bright heads with fading tails, chasing each other around the border. */
private fun DrawScope.drawComets(tier: LevelTier, time: Float) {
    val steps = 72
    val tail = 0.14f
    val stops = Array(steps + 1) { i ->
        val t = i / steps.toFloat()
        var best = 0f
        var bestComet = 0
        for (k in 0 until tier.comets) {
            val head = (time * 0.22f + k / tier.comets.toFloat()).mod(1f)
            // How far behind the head this point is, going backwards around the card.
            val behind = (head - t).mod(1f)
            val v = if (behind < tail) (1f - behind / tail).pow(1.6f) else 0f
            if (v > best) {
                best = v
                bestComet = k
            }
        }
        val headColor = lerp(tier.color(bestComet), Color.White, 0.15f)
        t to headColor.copy(alpha = best)
    }
    val brush = Brush.sweepGradient(*stops, center = center)
    for ((width, alpha) in listOf(8.dp to 0.45f, 3.5.dp to 1f)) {
        val px = width.toPx()
        drawRoundRect(
            brush = brush,
            topLeft = Offset(px / 2, px / 2),
            size = Size(size.width - px, size.height - px),
            cornerRadius = CornerRadius(cornerPx() - px / 2),
            alpha = alpha,
            style = Stroke(px, cap = StrokeCap.Round),
        )
    }
}

/** Colored clouds drifting slowly behind the content. */
private fun DrawScope.drawNebula(tier: LevelTier, time: Float) {
    val radius = max(size.width, size.height) * 0.55f
    repeat(3) { i ->
        val c = Offset(
            size.width * (0.5f + 0.38f * sin(time * 0.13f + i * 2.1f)),
            size.height * (0.5f + 0.45f * cos(time * 0.11f + i * 1.7f)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tier.color(i).copy(alpha = 0.26f), Color.Transparent),
                center = c,
                radius = radius,
            ),
            radius = radius,
            center = c,
        )
    }
}

/** A diagonal band of light crossing the card every few seconds. */
private fun DrawScope.drawShimmer(time: Float) {
    val period = 3.5f
    val progress = (time.mod(period)) / 1.1f
    if (progress >= 1f) return
    val band = size.width * 0.35f
    val x = -band + progress * (size.width + 2 * band)
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.32f), Color.Transparent),
            start = Offset(x, 0f),
            end = Offset(x + band, band * 0.5f),
        ),
    )
}

/** Four-pointed stars that mostly rest dim and flash up now and then. */
private fun DrawScope.drawSparkles(tier: LevelTier, stars: Particles, time: Float) {
    for (i in 0 until stars.size) {
        val wave = (sin(time * 2f * stars.speed[i] + stars.phase[i]) + 1f) / 2f
        val glow = wave.pow(3)
        val arm = (1.5f + 4.5f * glow).dp.toPx()
        val c = Offset(stars.x[i] * size.width, stars.y[i] * size.height)
        val color = lerp(tier.color(i), Color.White, 0.35f).copy(alpha = 0.25f + 0.75f * glow)
        val stroke = 1.2.dp.toPx()
        drawLine(color, c - Offset(arm, 0f), c + Offset(arm, 0f), stroke, StrokeCap.Round)
        drawLine(color, c - Offset(0f, arm), c + Offset(0f, arm), stroke, StrokeCap.Round)
        drawCircle(color, radius = stroke * 1.2f, center = c)
    }
}

/** Glowing specks rising from the bottom, swaying and fading out. */
private fun DrawScope.drawEmbers(tier: LevelTier, embers: Particles, time: Float) {
    for (i in 0 until embers.size) {
        val progress = (time * 0.12f * embers.speed[i] + embers.y[i]).mod(1f)
        val c = Offset(
            embers.x[i] * size.width + sin(time * 1.3f + embers.phase[i]) * 8.dp.toPx(),
            size.height * (1.05f - progress * 1.15f),
        )
        val alpha = sin(progress * PI.toFloat()) * 0.85f
        val radius = (1.2f + 1.6f * embers.speed[i]).dp.toPx()
        val color = tier.color(i)
        drawCircle(color.copy(alpha = alpha * 0.25f), radius = radius * 2.8f, center = c)
        drawCircle(lerp(color, Color.White, 0.3f).copy(alpha = alpha), radius = radius, center = c)
    }
}

/** Every few seconds an explosion somewhere in the card: a flash, sparks and a shockwave. */
private fun DrawScope.drawBurst(tier: LevelTier, time: Float) {
    val period = tier.burstEvery
    val cycle = floor(time / period).toInt()
    val local = time - cycle * period
    val duration = 1.3f
    if (local >= duration) return
    val p = local / duration
    val eased = 1f - (1f - p).pow(3)
    val random = Random(cycle * 31 + 7)
    val c = Offset(
        size.width * (0.2f + 0.6f * random.nextFloat()),
        size.height * (0.25f + 0.5f * random.nextFloat()),
    )
    val reach = min(size.width, size.height) * 0.9f

    if (p < 0.25f) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = (0.25f - p) * 3f), Color.Transparent),
                center = c,
                radius = reach * 0.35f,
            ),
            radius = reach * 0.35f,
            center = c,
        )
    }
    if (tier.shockwave) {
        drawCircle(
            color = tier.color(cycle).copy(alpha = (1f - p) * 0.7f),
            radius = reach * 1.2f * eased,
            center = c,
            style = Stroke((4.dp.toPx() * (1f - p)).coerceAtLeast(0.5f)),
        )
    }
    val sparks = 22
    for (j in 0 until sparks) {
        val angle = j * 2f * PI.toFloat() / sparks + random.nextFloat() * 0.25f
        val distance = reach * eased * (0.55f + 0.45f * random.nextFloat())
        val direction = Offset(cos(angle), sin(angle))
        val head = c + direction * distance
        val tailEnd = c + direction * (distance * 0.7f)
        val color = lerp(tier.color(j), Color.White, 0.2f).copy(alpha = 1f - p)
        drawLine(color, tailEnd, head, 2.2.dp.toPx() * (1f - p) + 0.5f, StrokeCap.Round)
    }
}
