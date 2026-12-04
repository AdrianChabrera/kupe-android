package app.kupe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import app.kupe.ui.theme.TripDaysGreen
import app.kupe.utils.DAY_MS
import app.kupe.utils.DayRange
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

private val OtherTripColor = TripDaysGreen.copy(alpha = 0.3f)

private enum class DayKind { Free, OwnTrip, OtherTrip }

@Composable
fun KupeDatePickerDialog(
    initialMillis: Long?,
    minMillis: Long?,
    maxMillis: Long?,
    ownRange: DayRange?,
    otherRanges: List<DayRange>,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val locale = currentLocale()
    val scope = rememberCoroutineScope()
    val minDay = remember(minMillis) { minMillis?.div(DAY_MS) }
    val maxDay = remember(maxMillis) { maxMillis?.div(DAY_MS) }

    fun kindOf(epochDay: Long): DayKind = when {
        ownRange != null && epochDay in ownRange -> DayKind.OwnTrip
        otherRanges.any { epochDay in it } -> DayKind.OtherTrip
        else -> DayKind.Free
    }

    fun isSelectable(date: LocalDate): Boolean {
        val day = date.toEpochDay()
        val inBounds = (minDay == null || day >= minDay) && (maxDay == null || day <= maxDay)
        val allowedKind = when (kindOf(day)) {
            DayKind.Free -> true
            DayKind.OwnTrip -> day == ownRange?.start || day == ownRange?.end
            DayKind.OtherTrip -> false
        }
        return inBounds && allowedKind
    }

    var selected by remember {
        mutableStateOf(
            initialMillis
                ?.let { LocalDate.ofEpochDay(it / DAY_MS) }
                ?.takeIf { isSelectable(it) }
        )
    }

    val startMonth = remember { YearMonth.now().minusMonths(120) }
    val endMonth = remember { YearMonth.now().plusMonths(120) }
    val calendarState = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = (selected?.let { YearMonth.from(it) }
            ?: initialMillis?.let { YearMonth.from(LocalDate.ofEpochDay(it / DAY_MS)) }
            ?: YearMonth.now())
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
                        val kind = kindOf(day.date.toEpochDay())
                        DayCell(
                            day = day,
                            kind = kind,
                            isSelected = day.date == selected,
                            isEnabled = isSelectable(day.date),
                            onClick = { selected = day.date },
                        )
                    },
                )

                if (ownRange != null) {
                    LegendItem(Blush, stringResource(R.string.calendar_legend_this_trip))
                }
                if (otherRanges.isNotEmpty()) {
                    LegendItem(OtherTripColor, stringResource(R.string.calendar_legend_other_trips))
                }
            }
        },
    )
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun DayCell(
    day: CalendarDay,
    kind: DayKind,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
) {
    if (day.position != DayPosition.MonthDate) {
        Box(Modifier.aspectRatio(1f))
        return
    }
    val background = when {
        isSelected -> Coral
        kind == DayKind.OwnTrip -> Blush
        kind == DayKind.OtherTrip -> OtherTripColor
        else -> Color.Transparent
    }
    val textAlpha = when {
        isEnabled -> 1f
        kind != DayKind.Free -> 0.6f
        else -> 0.3f
    }
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = isEnabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = Ink.copy(alpha = textAlpha),
        )
    }
}