package hu.bme.aut.android.xpedicio.ui.components

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.xpedicio.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle

/** How a day looks in [HabitCalendar]. */
private enum class DayStatus { DONE, MISSED, TODAY_OPEN, OFF }

/**
 * A month calendar of one habit: done days are filled circles (neighboring done days are
 * joined, so streaks stand out), missed scheduled days are outlined, today is ringed, and days
 * the habit was not scheduled stay plain. The arrows page between the months since the habit
 * was created.
 */
@Composable
fun HabitCalendar(
    activeDays: Set<DayOfWeek>,
    createdAt: LocalDate,
    completedDates: Set<LocalDate>,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val firstMonth = YearMonth.from(minOf(createdAt, today))
    val lastMonth = YearMonth.from(today)
    var month by rememberSaveable { mutableStateOf(lastMonth) }

    fun statusOf(day: LocalDate): DayStatus = when {
        day in completedDates -> DayStatus.DONE
        day.isAfter(today) || day.isBefore(createdAt) || day.dayOfWeek !in activeDays ->
            DayStatus.OFF
        day == today -> DayStatus.TODAY_OPEN
        else -> DayStatus.MISSED
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MonthHeader(
            month = month,
            canGoBack = month > firstMonth,
            canGoForward = month < lastMonth,
            onBack = { month = month.minusMonths(1) },
            onForward = { month = month.plusMonths(1) },
        )
        WeekdayHeader()
        AnimatedContent(
            targetState = month,
            transitionSpec = {
                val forward = targetState > initialState
                slideInHorizontally { if (forward) it / 3 else -it / 3 } + fadeIn() togetherWith
                    slideOutHorizontally { if (forward) -it / 3 else it / 3 } + fadeOut()
            },
            label = "calendarMonth",
        ) { shown ->
            Column {
                MonthGrid(shown, today, ::statusOf)
                val scheduled = (1..shown.lengthOfMonth())
                    .map(shown::atDay)
                    .filter { statusOf(it) != DayStatus.OFF || it in completedDates }
                    .filter { !it.isAfter(today) }
                val done = scheduled.count { it in completedDates }
                Text(
                    text = pluralStringResource(
                        R.plurals.calendar_month_summary,
                        scheduled.size,
                        done,
                        scheduled.size,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
        CalendarLegend()
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    // The locale's own order: "December 2026" in English, "2026. december" in Hungarian.
    val pattern = DateFormat.getBestDateTimePattern(locale, "yyyyLLLL")
    val title = month.format(DateTimeFormatter.ofPattern(pattern, locale))
        .replaceFirstChar { it.titlecase(locale) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, enabled = canGoBack) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.calendar_previous_month),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onForward, enabled = canGoForward) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.calendar_next_month),
            )
        }
    }
}

@Composable
private fun WeekdayHeader() {
    val locale = LocalConfiguration.current.locales[0]
    Row(modifier = Modifier.fillMaxWidth()) {
        DayOfWeek.entries.forEach { day ->
            Text(
                text = day.getDisplayName(TextStyle.SHORT_STANDALONE, locale),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .clearAndSetSemantics { },
            )
        }
    }
}

@Composable
private fun MonthGrid(month: YearMonth, today: LocalDate, statusOf: (LocalDate) -> DayStatus) {
    val first = month.atDay(1)
    val leadingBlanks = first.dayOfWeek.value - 1
    val cells = leadingBlanks + month.lengthOfMonth()
    val rows = (cells + 6) / 7
    val doneLabel = stringResource(R.string.calendar_done)
    val missedLabel = stringResource(R.string.calendar_missed)
    val dateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
        .withLocale(LocalConfiguration.current.locales[0])

    Column {
        repeat(rows) { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val dayNumber = row * 7 + column - leadingBlanks + 1
                    if (dayNumber !in 1..month.lengthOfMonth()) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        val date = month.atDay(dayNumber)
                        val status = statusOf(date)
                        // Done days next to each other in the row are joined into one band.
                        val joinLeft = status == DayStatus.DONE && column > 0 &&
                            dayNumber > 1 && statusOf(date.minusDays(1)) == DayStatus.DONE
                        val joinRight = status == DayStatus.DONE && column < 6 &&
                            dayNumber < month.lengthOfMonth() &&
                            statusOf(date.plusDays(1)) == DayStatus.DONE
                        val description = date.format(dateFormat) + when (status) {
                            DayStatus.DONE -> ", $doneLabel"
                            DayStatus.MISSED -> ", $missedLabel"
                            else -> ""
                        }
                        DayCell(
                            day = dayNumber,
                            status = status,
                            isToday = date == today,
                            joinLeft = joinLeft,
                            joinRight = joinRight,
                            modifier = Modifier
                                .weight(1f)
                                .clearAndSetSemantics { contentDescription = description },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    status: DayStatus,
    isToday: Boolean,
    joinLeft: Boolean,
    joinRight: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val band = colors.primary.copy(alpha = 0.35f)
    val circle = 34.dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .drawBehind {
                val height = circle.toPx() * 0.7f
                val top = (size.height - height) / 2
                if (joinLeft) {
                    drawRect(band, Offset(0f, top), Size(size.width / 2, height))
                }
                if (joinRight) {
                    drawRect(band, Offset(size.width / 2, top), Size(size.width / 2, height))
                }
            },
    ) {
        DayCircle(day, status, isToday, circle)
    }
}

@Composable
private fun DayCircle(day: Int, status: DayStatus, isToday: Boolean, size: Dp) {
    val colors = MaterialTheme.colorScheme
    var modifier = Modifier.size(size)
    val textColor: Color
    when (status) {
        DayStatus.DONE -> {
            modifier = modifier.background(colors.primary, CircleShape)
            textColor = colors.onPrimary
        }
        DayStatus.MISSED -> {
            modifier = modifier.border(1.5.dp, colors.outline, CircleShape)
            textColor = colors.onSurfaceVariant
        }
        DayStatus.TODAY_OPEN -> textColor = colors.primary
        DayStatus.OFF -> textColor = colors.onSurfaceVariant.copy(alpha = 0.45f)
    }
    if (isToday) {
        modifier = Modifier
            .size(size + 6.dp)
            .border(2.dp, colors.primary, CircleShape)
            .padding(3.dp)
            .then(modifier)
    }
    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Text(
            text = day.toString(),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isToday || status == DayStatus.DONE) FontWeight.Bold else null,
            color = textColor,
        )
    }
}

@Composable
private fun CalendarLegend() {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.semantics(mergeDescendants = true) { },
    ) {
        Box(Modifier.size(12.dp).background(colors.primary, CircleShape))
        LegendText(stringResource(R.string.calendar_done))
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(12.dp).border(1.5.dp, colors.outline, CircleShape))
        LegendText(stringResource(R.string.calendar_missed))
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(12.dp).border(2.dp, colors.primary, CircleShape))
        LegendText(stringResource(R.string.calendar_today))
    }
}

@Composable
internal fun LegendText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
