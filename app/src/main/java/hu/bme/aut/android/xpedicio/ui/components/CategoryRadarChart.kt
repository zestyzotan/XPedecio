package hu.bme.aut.android.xpedicio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** One axis of [CategoryRadarChart]. */
data class RadarEntry(val label: String, val value: Int)

@Composable
fun CategoryRadarChart(
    entries: List<RadarEntry>,
    modifier: Modifier = Modifier,
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val strokeColor = MaterialTheme.colorScheme.primary
    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = labelColor)

    val maxValue = (entries.maxOfOrNull { it.value } ?: 0).coerceAtLeast(1)

    Canvas(modifier) {
        val count = entries.size
        if (count < 3) return@Canvas

        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = (minOf(size.width, size.height) / 2f) * 0.72f

        fun vertex(index: Int, fraction: Float): Offset {
            val angle = (-PI / 2 + index * 2 * PI / count).toFloat()
            return Offset(
                center.x + cos(angle) * radius * fraction,
                center.y + sin(angle) * radius * fraction,
            )
        }

        listOf(0.33f, 0.66f, 1f).forEach { ring ->
            val ringPath = Path()
            for (i in 0 until count) {
                val point = vertex(i, ring)
                if (i == 0) ringPath.moveTo(point.x, point.y) else ringPath.lineTo(point.x, point.y)
            }
            ringPath.close()
            drawPath(ringPath, color = gridColor, style = Stroke(width = 1.dp.toPx()))
        }

        for (i in 0 until count) {
            drawLine(gridColor, center, vertex(i, 1f), strokeWidth = 1.dp.toPx())
        }

        val dataPath = Path()
        for (i in 0 until count) {
            val fraction = (entries[i].value.toFloat() / maxValue).coerceIn(0f, 1f)
            val point = vertex(i, fraction)
            if (i == 0) dataPath.moveTo(point.x, point.y) else dataPath.lineTo(point.x, point.y)
        }
        dataPath.close()
        drawPath(dataPath, color = fillColor)
        drawPath(dataPath, color = strokeColor, style = Stroke(width = 2.dp.toPx()))

        for (i in 0 until count) {
            val point = vertex(i, 1.12f)
            val layout = textMeasurer.measure(entries[i].label, style = labelStyle)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    point.x - layout.size.width / 2f,
                    point.y - layout.size.height / 2f,
                ),
            )
        }
    }
}
