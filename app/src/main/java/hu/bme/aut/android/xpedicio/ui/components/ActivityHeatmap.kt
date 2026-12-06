package hu.bme.aut.android.xpedicio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.xpedicio.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import kotlin.math.ceil

/** Number of color steps above zero. */
private const val LEVELS = 4

/**
 * GitHub-style heatmap of how many times something happened each day over the last [weeks]
 * weeks: one column per week (Monday on top), darker cells for busier days. Month names run
 * along the top, every other weekday along the side, and today is outlined. Tapping a cell
 * shows that day's count below the map.
 *
 * @param baseColor the color of the busiest days, e.g. red for actions that take XP away.
 * @param describe the text shown for a selected day, from its date and count.
 */
@Composable
fun ActivityHeatmap(
    countsByDate: Map<LocalDate, Int>,
    describe: @Composable (LocalDate, Int) -> String,
    modifier: Modifier = Modifier,
    baseColor: Color = MaterialTheme.colorScheme.primary,
    today: LocalDate = LocalDate.now(),
    weeks: Int = 17,
) {
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val selectedColor = MaterialTheme.colorScheme.onSurface
    val todayColor = MaterialTheme.colorScheme.outline
    val cell = 14.dp
    val gap = 3.dp
    val step = cell + gap
    val labelWidth = 28.dp
    val locale = LocalConfiguration.current.locales[0]

    val startMonday = today
        .minusWeeks((weeks - 1).toLong())
        .minusDays((today.dayOfWeek.value - 1).toLong())
    val max = countsByDate.filterKeys { !it.isBefore(startMonday) }.values.maxOrNull() ?: 0

    fun levelOf(count: Int): Int =
        if (count <= 0 || max == 0) 0 else ceil(count * LEVELS.toDouble() / max).toInt()

    fun colorOf(level: Int): Color =
        if (level == 0) emptyColor else lerp(emptyColor, baseColor, 0.25f + 0.75f * level / LEVELS)

    var selected by rememberSaveable { mutableStateOf(today) }
    val scroll = rememberScrollState()
    // Start scrolled to the end, so the current week is in view.
    LaunchedEffect(scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }

    val activeDays = countsByDate.count { (date, count) -> count > 0 && !date.isBefore(startMonday) }
    val summary = pluralStringResource(R.plurals.heatmap_summary, activeDays, activeDays, weeks)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row {
            // Weekday names: Monday, Wednesday, Friday, so they fit next to 14 dp rows.
            Column(
                modifier = Modifier
                    .width(labelWidth)
                    .clearAndSetSemantics { },
            ) {
                Spacer(Modifier.height(step))
                DayOfWeek.entries.forEach { day ->
                    Box(Modifier.height(step), contentAlignment = Alignment.CenterStart) {
                        if (day.value % 2 == 1 && day != DayOfWeek.SUNDAY) {
                            LegendText(day.getDisplayName(TextStyle.SHORT_STANDALONE, locale))
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .horizontalScroll(scroll)
                    .semantics { contentDescription = summary },
            ) {
                Column {
                    // Month names above the first week that starts in that month.
                    Box(Modifier.height(step).width(step * weeks)) {
                        (0 until weeks).forEach { column ->
                            val monday = startMonday.plusWeeks(column.toLong())
                            // The first column is labelled too, unless the next month starts right after it.
                            if (column == 0 && monday.dayOfMonth <= 17 || column > 0 && monday.dayOfMonth <= 7) {
                                Box(Modifier.offset(x = step * column)) {
                                    LegendText(
                                        monday.month.getDisplayName(TextStyle.SHORT_STANDALONE, locale),
                                    )
                                }
                            }
                        }
                    }
                    Canvas(
                        modifier = Modifier
                            .size(width = step * weeks, height = step * 7)
                            .pointerInput(startMonday) {
                                detectTapGestures { position ->
                                    val column = (position.x / step.toPx()).toInt()
                                    val row = (position.y / step.toPx()).toInt().coerceIn(0, 6)
                                    val day = startMonday.plusDays(column * 7L + row)
                                    if (!day.isAfter(today)) selected = day
                                }
                            },
                    ) {
                        val cellPx = cell.toPx()
                        val stepPx = step.toPx()
                        val radius = CornerRadius(cellPx * 0.2f)
                        var day = startMonday
                        while (!day.isAfter(today)) {
                            val offset = (day.toEpochDay() - startMonday.toEpochDay()).toInt()
                            val topLeft = Offset((offset / 7) * stepPx, (offset % 7) * stepPx)
                            drawRoundRect(
                                color = colorOf(levelOf(countsByDate[day] ?: 0)),
                                topLeft = topLeft,
                                size = Size(cellPx, cellPx),
                                cornerRadius = radius,
                            )
                            if (day == today || day == selected) {
                                val width = if (day == selected) 2.dp.toPx() else 1.dp.toPx()
                                drawRoundRect(
                                    color = if (day == selected) selectedColor else todayColor,
                                    topLeft = topLeft - Offset(width / 2, width / 2),
                                    size = Size(cellPx + width, cellPx + width),
                                    cornerRadius = radius,
                                    style = Stroke(width),
                                )
                            }
                            day = day.plusDays(1)
                        }
                    }
                }
            }
        }

        Text(
            text = selected.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)) +
                " · " + describe(selected, countsByDate[selected] ?: 0),
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.clearAndSetSemantics { },
            ) {
                LegendText(stringResource(R.string.heatmap_less))
                (0..LEVELS).forEach { level ->
                    Box(
                        Modifier
                            .size(10.dp)
                            .background(colorOf(level), RoundedCornerShape(2.dp)),
                    )
                }
                LegendText(stringResource(R.string.heatmap_more))
            }
        }
    }
}
