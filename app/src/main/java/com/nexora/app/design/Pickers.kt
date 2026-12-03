package com.nexora.app.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.core.PersianCalendar
import com.nexora.app.i18n.LocalStrings
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Month calendar grid. Supports Gregorian and Persian (Jalaali) calendars.
 * [selected] is epoch millis; [marked] maps day-of-month index to a dot color.
 */
@Composable
fun MonthGrid(
    monthAnchor: Long,
    selected: Long?,
    persian: Boolean,
    onSelectDate: (Long) -> Unit,
    modifier: Modifier = Modifier,
    marked: Map<Long, Color> = emptyMap(),
    onMonthChange: (Long) -> Unit = {},
) {
    val c = LocalNexoraColors.current
    val s = LocalStrings.current
    val anchor = Dates.toLocalDate(monthAnchor)
    val jalali = PersianCalendar.toJalali(anchor)
    val monthLabel = Fmt.monthYear(monthAnchor, persian)
    val weekStartDay = if (persian) DayOfWeek.SATURDAY else DayOfWeek.MONDAY

    val firstDate: LocalDate = if (persian) PersianCalendar.toGregorian(jalali.year, jalali.month, 1) else anchor.withDayOfMonth(1)
    val daysCount = if (persian) PersianCalendar.monthLength(jalali.year, jalali.month) else anchor.lengthOfMonth()
    val leading = (firstDate.dayOfWeek.value - weekStartDay.value + 7) % 7
    val weekdayLabels = if (persian) {
        Fmt.faWeekdaysForDate()
    } else {
        val all = Fmt.enWeekdaysShort
        (0 until 7).map { all[(weekStartDay.value - 1 + it) % 7] }
    }

    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                onClick = {
                    onMonthChange(
                        if (persian) {
                            val (y, m) = if (jalali.month == 1) jalali.year - 1 to 12 else jalali.year to jalali.month - 1
                            val nextFirst = PersianCalendar.toGregorian(y, m, 1)
                            Dates.fromDate(nextFirst)
                        } else Dates.fromDate(anchor.minusMonths(1).withDayOfMonth(1))
                    )
                },
                size = 34.dp
            )
            Text(monthLabel, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
            CircleIconButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                onClick = {
                    onMonthChange(
                        if (persian) {
                            val (y, m) = if (jalali.month == 12) jalali.year + 1 to 1 else jalali.year to jalali.month + 1
                            val nextFirst = PersianCalendar.toGregorian(y, m, 1)
                            Dates.fromDate(nextFirst)
                        } else Dates.fromDate(anchor.plusMonths(1).withDayOfMonth(1))
                    )
                },
                size = 34.dp
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            weekdayLabels.forEach {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        var dayIndex = 0
        val totalCells = leading + daysCount
        val rows = (totalCells + 6) / 7
        repeat(rows) { row ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { col ->
                    val cellIndex = row * 7 + col
                    if (cellIndex < leading || cellIndex >= totalCells) {
                        Box(Modifier.weight(1f).height(44.dp))
                    } else {
                        val dayNumber = cellIndex - leading + 1
                        val date = if (persian) {
                            PersianCalendar.toGregorian(jalali.year, jalali.month, dayNumber)
                        } else {
                            anchor.withDayOfMonth(dayNumber)
                        }
                        val millis = Dates.fromDate(date)
                        val isSelected = selected != null && Dates.toLocalDate(selected) == date
                        val isToday = date == LocalDate.now()
                        Box(
                            Modifier
                                .weight(1f)
                                .height(44.dp)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) c.primary else if (isToday) c.primary.copy(alpha = 0.12f) else Color.Transparent)
                                .border(
                                    if (isToday && !isSelected) 1.dp else 0.dp,
                                    if (isToday && !isSelected) c.primary.copy(alpha = 0.5f) else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectDate(millis) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    Fmt.digits(dayNumber.toString(), persian),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isSelected) Color.White else c.textPrimary
                                )
                                if (marked[millis] != null) {
                                    Box(Modifier.size(4.dp).clip(CircleShape).background(if (isSelected) Color.White else marked[millis]!!))
                                }
                            }
                        }
                        dayIndex++
                    }
                }
            }
        }
    }
}

/** Bottom sheet content: pick a date (and optionally a time). */
@Composable
fun DateTimeSheetContent(
    initialMillis: Long?,
    persian: Boolean,
    includeTime: Boolean,
    onCancel: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    val c = LocalNexoraColors.current
    val s = LocalStrings.current
    val base = initialMillis ?: Dates.now()
    val initialDateTime = Dates.toLocalDateTime(base)
    var selectedDate by remember { mutableStateOf(initialDateTime.toLocalDate()) }
    var monthAnchor by remember { mutableStateOf(Dates.startOfMonth(base)) }
    var hour by remember { mutableIntStateOf(if (initialMillis != null) initialDateTime.hour else 9) }
    var minute by remember { mutableIntStateOf(if (initialMillis != null) initialDateTime.minute else 0) }

    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(s.date, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
            Pill(Fmt.date(Dates.fromDate(selectedDate), persian), c.glow)
        }
        Spacer(Modifier.height(12.dp))
        MonthGrid(
            monthAnchor = monthAnchor,
            selected = Dates.fromDate(selectedDate),
            persian = persian,
            onSelectDate = { selectedDate = Dates.toLocalDate(it) },
            onMonthChange = { monthAnchor = it }
        )
        if (includeTime) {
            Spacer(Modifier.height(14.dp))
            Text(s.time, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.surface.copy(alpha = 0.5f))
                        .border(1.dp, c.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.hour, style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Fmt.digits(String.format("%02d", hour), persian), color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
                        IconAction(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            onClick = { hour = (hour + 1) % 24 },
                            tint = c.primary
                        )
                    }
                }
                Row(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.surface.copy(alpha = 0.5f))
                        .border(1.dp, c.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.minute, style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Fmt.digits(String.format("%02d", minute), persian), color = c.textPrimary, style = MaterialTheme.typography.titleMedium)
                        IconAction(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            onClick = { minute = (minute + 5) % 60 },
                            tint = c.primary
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(6, 8, 9, 12, 14, 17, 20, 22).forEach { preset ->
                    val selected = hour == preset
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) c.primary.copy(alpha = 0.2f) else c.surface.copy(alpha = 0.4f))
                            .border(1.dp, if (selected) c.primary else c.border, RoundedCornerShape(50))
                            .clickable { hour = preset; minute = 0 }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(Fmt.time(preset, 0, persian), style = MaterialTheme.typography.labelMedium, color = if (selected) c.glow else c.textSecondary)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostButton(s.cancel, onCancel, Modifier.weight(1f))
            NexoraButton(
                s.confirm,
                onClick = {
                    val millis = if (includeTime) {
                        Dates.fromDate(selectedDate, LocalTime.of(hour, minute))
                    } else {
                        Dates.fromDate(selectedDate)
                    }
                    onConfirm(millis)
                },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}
