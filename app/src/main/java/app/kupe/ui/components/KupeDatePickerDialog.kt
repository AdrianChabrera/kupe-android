package app.kupe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.ui.theme.Blush
import app.kupe.ui.theme.Coral
import app.kupe.ui.theme.Ink
import app.kupe.utils.DAY_MS
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

@Composable
fun KupeDatePickerDialog(
    initialMillis: Long?,
    minMillis: Long?,
    highlightedDays: Set<Long>,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val locale = currentLocale()
    val scope = rememberCoroutineScope()
    val minDate = remember(minMillis) { minMillis?.let { LocalDate.ofEpochDay(it / DAY_MS) } }
    var selected by remember { mutableStateOf(initialMillis?.let { LocalDate.ofEpochDay(it / DAY_MS) }) }

    val startMonth = remember { YearMonth.now().minusMonths(120) }
    val endMonth = remember { YearMonth.now().plusMonths(120) }
    val calendarState = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = (selected?.let { YearMonth.from(it) } ?: YearMonth.now())
            .let { if (it < startMonth) startMonth else if (it > endMonth) endMonth else it },
        firstDayOfWeek = remember(locale) { firstDayOfWeekFromLocale(locale) },
    )
    val visibleMonth = calendarState.firstVisibleMonth.yearMonth
    val monthFormatter = remember(locale) { DateTimeFormatter.ofPattern("LLLL yyyy", locale) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = selected != null,
                onClick = { selected?.let { onConfirm(it.toEpochDay() * DAY_MS) } },
            ) { Text(stringResource(R.string.action_accept), color = Coral) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel), color = Ink) }
        },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        scope.launch { calendarState.animateScrollToMonth(visibleMonth.minusMonths(1)) }
                    }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null) }
                    Text(
                        text = visibleMonth.format(monthFormatter).replaceFirstChar { it.titlecase(locale) },
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = {
                        scope.launch { calendarState.animateScrollToMonth(visibleMonth.plusMonths(1)) }
                    }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) }
                }

                Row(Modifier.fillMaxWidth()) {
                    daysOfWeek(firstDayOfWeek = calendarState.firstDayOfWeek).forEach { dow ->
                        Text(
                            text = dow.getDisplayName(TextStyle.NARROW, locale),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                HorizontalCalendar(
                    state = calendarState,
                    dayContent = { day ->
                        DayCell(
                            day = day,
                            isSelected = day.date == selected,
                            isHighlighted = (day.date.toEpochDay()) in highlightedDays,
                            isEnabled = minDate == null || !day.date.isBefore(minDate),
                            onClick = { selected = day.date },
                        )
                    },
                )

                if (highlightedDays.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 12.dp),
                    ) {
                        Box(Modifier.size(12.dp).clip(CircleShape).background(Blush))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.calendar_legend_occupied),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun DayCell(
    day: CalendarDay,
    isSelected: Boolean,
    isHighlighted: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
) {
    if (day.position != DayPosition.MonthDate) {
        Box(Modifier.aspectRatio(1f))
        return
    }
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(
                when {
                    isSelected -> Coral
                    isHighlighted -> Blush
                    else -> Color.Transparent
                }
            )
            .clickable(enabled = isEnabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = Ink.copy(alpha = if (isEnabled) 1f else 0.3f),
        )
    }
}