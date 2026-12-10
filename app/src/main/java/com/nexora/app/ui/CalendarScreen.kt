package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.EventEntity
import com.nexora.app.data.db.Recurrence
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.ChoiceChips
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.ConfirmDialog
import com.nexora.app.design.DailyAgendaTimeline
import com.nexora.app.design.GlassCard
import com.nexora.app.design.InfoBanner
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.MonthGrid
import com.nexora.app.design.NexoraSwitchRow
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.design.PremiumHeroCard
import com.nexora.app.design.PremiumMetric
import com.nexora.app.design.PremiumPageTitle
import com.nexora.app.design.SegmentedControl
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.launch

private enum class CalView { DAY, WEEK, MONTH }

@Composable
fun CalendarScreen(container: AppContainer, settings: AppSettings) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    val events by container.eventDao.observeAll().collectAsStateWithLifecycle(emptyList())
    var selected by remember { mutableStateOf(Dates.todayStart()) }
    var monthAnchor by remember { mutableStateOf(Dates.startOfMonth(Dates.now())) }
    var view by remember { mutableStateOf(CalView.DAY) }
    var editing by remember { mutableStateOf<EventEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<EventEntity?>(null) }

    val marked = events.groupBy { Dates.startOfDay(it.startAt) }.mapValues { (_, list) ->
        runCatching { Color(android.graphics.Color.parseColor(list.first().colorHex)) }.getOrDefault(c.primary)
    }
    val todayCount = remember(events) { events.count { Dates.isToday(it.startAt) } }
    val upcomingCount = remember(events) { events.count { it.startAt >= Dates.now() } }
    val rangeEvents = when (view) {
        CalView.DAY -> events.filter { Dates.isSameDay(it.startAt, selected) }
        CalView.WEEK -> {
            val start = Dates.fromDate(Dates.weekStart(Dates.toLocalDate(selected), persian))
            events.filter { it.startAt in start..(start + 7L * 24 * 3600_000) }
        }
        CalView.MONTH -> {
            val start = Dates.startOfMonth(monthAnchor)
            val end = Dates.addMonths(start, 1)
            events.filter { it.startAt in start until end }
        }
    }.sortedBy { it.startAt }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "title") {
                PremiumPageTitle(s.calendar, "$todayCount ${s.eventsToday}") {
                    CircleIconButton(Icons.Outlined.Add, { editing = null; showEditor = true }, size = 44.dp, tint = c.primary)
                }
            }

            item(key = "hero") {
                PremiumHeroCard(
                    eyebrow = Fmt.monthYear(monthAnchor, persian),
                    value = "$todayCount",
                    supporting = "$upcomingCount ${s.upcoming}",
                    icon = Icons.Outlined.CalendarMonth,
                    footer = {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PremiumMetric(s.eventsToday, "$todayCount", c.info, Modifier.weight(1f))
                            PremiumMetric(s.upcoming, "$upcomingCount", c.secondary, Modifier.weight(1f))
                            PremiumMetric(s.all, "${events.size}", c.success, Modifier.weight(1f))
                        }
                    }
                )
            }

            item(key = "grid") {
                Column {
                    GlassCard(Modifier.fillMaxWidth()) {
                        MonthGrid(
                            monthAnchor = monthAnchor,
                            selected = selected,
                            persian = persian,
                            onSelectDate = { selected = it; monthAnchor = Dates.startOfMonth(it) },
                            marked = marked,
                            onMonthChange = { monthAnchor = it }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    SegmentedControl(
                        listOf(s.dayView, s.weekView, s.monthView),
                        view.ordinal,
                        { view = CalView.entries[it] },
                        Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "range-header") {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        when (view) {
                            CalView.DAY -> Fmt.date(selected, persian)
                            CalView.WEEK -> Fmt.monthYear(selected, persian)
                            CalView.MONTH -> Fmt.monthYear(monthAnchor, persian)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Text(
                        "${rangeEvents.size} ${s.itemCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.textMuted
                    )
                }
            }

            if (rangeEvents.isEmpty()) {
                item(key = "empty") {
                    EmptyCard(Icons.Outlined.Event, s.noEvents, s.noEventsDesc, s.addFirstEvent) {
                        editing = null
                        showEditor = true
                    }
                }
            } else if (view == CalView.DAY) {
                item(key = "day-timeline-${Dates.startOfDay(selected)}") {
                    DailyAgendaTimeline(
                        events = rangeEvents,
                        persian = persian,
                        modifier = Modifier.fillMaxWidth(),
                        onEventClick = { event ->
                            selected = Dates.startOfDay(event.startAt)
                            editing = event
                            showEditor = true
                        }
                    )
                }
            } else {
                items(rangeEvents, key = { it.id }) { event ->
                    EventCard(
                        event = event,
                        persian = persian,
                        onClick = {
                            selected = Dates.startOfDay(event.startAt)
                            editing = event
                            showEditor = true
                        },
                        onDelete = { deleting = event }
                    )
                }
            }
        }
    }

    if (showEditor) {
        EventEditorSheet(
            event = editing,
            persian = persian,
            defaultStart = if (editing == null) selected + 9 * 3600_000L else selected,
            onDismiss = { showEditor = false }
        )
    }

    deleting?.let { event ->
        ConfirmDialog(
            title = s.deleteEvent,
            message = s.deleteEventMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = { scope.launch { container.calendar.delete(event.id) } },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun EventCard(event: EventEntity, persian: Boolean, onClick: () -> Unit, onDelete: () -> Unit) {
    val c = LocalNexoraColors.current
    val color = runCatching { Color(android.graphics.Color.parseColor(event.colorHex)) }.getOrDefault(c.secondary)
    GlassCard(Modifier.fillMaxWidth(), glow = color, onClick = onClick, padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier
                    .width(4.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            ) { }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(event.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1)
                Spacer(Modifier.height(3.dp))
                Text(
                    if (event.allDay) "${Fmt.date(event.startAt, persian)} · ${LocalStrings.current.allDay}"
                    else "${Fmt.time(event.startAt, persian)} – ${Fmt.time(event.endAt, persian)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.textMuted
                )
                if (event.location.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(event.location, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1)
                    }
                }
            }
            if (event.category.isNotBlank()) Pill(event.category, color)
            Spacer(Modifier.width(4.dp))
            CircleIconButton(Icons.Outlined.Delete, onDelete, size = 32.dp, tint = c.textMuted)
        }
    }
}

@Composable
fun EventEditorSheet(
    event: EventEntity?,
    persian: Boolean,
    defaultStart: Long,
    onDismiss: () -> Unit,
) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val container = LocalAppContainer.current

    var title by remember(event?.id) { mutableStateOf(event?.title ?: "") }
    var description by remember(event?.id) { mutableStateOf(event?.description ?: "") }
    var startAt by remember(event?.id) { mutableStateOf(event?.startAt ?: startOfHour(defaultStart)) }
    var endAt by remember(event?.id) { mutableStateOf(event?.endAt ?: (startOfHour(defaultStart) + 3600_000L)) }
    var allDay by remember(event?.id) { mutableStateOf(event?.allDay ?: false) }
    var location by remember(event?.id) { mutableStateOf(event?.location ?: "") }
    var category by remember(event?.id) { mutableStateOf(event?.category ?: "") }
    var reminder by remember(event?.id) { mutableStateOf<Int?>(event?.reminderMinutes ?: 10) }
    var recurrence by remember(event?.id) { mutableStateOf(event?.recurrence ?: Recurrence.NONE.name) }
    var pickStart by remember { mutableStateOf(false) }
    var pickEnd by remember { mutableStateOf(false) }
    var conflicts by remember { mutableStateOf<List<EventEntity>>(emptyList()) }
    var confirmDelete by remember { mutableStateOf(false) }
    var slotMessage by remember { mutableStateOf<String?>(null) }

    val recurrenceOptions = listOf(Recurrence.NONE.name, Recurrence.DAILY.name, Recurrence.WEEKLY.name, Recurrence.MONTHLY.name)

    LaunchedEffect(startAt, endAt, allDay) {
        val probe = EventEntity(
            id = event?.id ?: 0L,
            title = "probe",
            startAt = startAt,
            endAt = endAt,
            allDay = allDay
        )
        conflicts = runCatching { container.calendar.findConflicts(probe) }.getOrDefault(emptyList())
    }

    EditorSheet(if (event == null) s.newEvent else s.editEvent, onDismiss) {
        NexoraTextField(title, { title = it }, s.eventTitle, isError = title.isBlank())
        Spacer(Modifier.height(10.dp))
        NexoraTextField(description, { description = it }, s.description, singleLine = false, minLines = 2)
        Spacer(Modifier.height(10.dp))
        NexoraSwitchRow(s.allDay, allDay, {
            allDay = it
            if (it) {
                startAt = Dates.startOfDay(startAt)
                endAt = Dates.endOfDay(startAt)
            }
        })
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassCard(Modifier.weight(1f), padding = 12.dp, onClick = { pickStart = true }) {
                Text(s.startDateTime, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (allDay) Fmt.date(startAt, persian) else "${Fmt.date(startAt, persian, false)} · ${Fmt.time(startAt, persian)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textPrimary
                )
            }
            GlassCard(Modifier.weight(1f), padding = 12.dp, onClick = { pickEnd = true }) {
                Text(s.endDateTime, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (allDay) Fmt.date(endAt, persian) else "${Fmt.date(endAt, persian, false)} · ${Fmt.time(endAt, persian)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textPrimary
                )
            }
        }
        if (endAt <= startAt) {
            Spacer(Modifier.height(6.dp))
            Text(s.endBeforeStart, style = MaterialTheme.typography.labelSmall, color = c.danger)
        }
        Spacer(Modifier.height(10.dp))
        NexoraTextField(location, { location = it }, s.location)
        Spacer(Modifier.height(10.dp))
        NexoraTextField(category, { category = it }, s.eventCategory)
        Spacer(Modifier.height(14.dp))
        Text(s.reminder, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(listOf(s.noReminder, "10 ${s.minute}", "30 ${s.minute}", "1 ${s.hour}"), when (reminder) {
            null -> 0
            30 -> 2
            60 -> 3
            else -> 1
        }, {
            reminder = when (it) { 0 -> null; 2 -> 30; 3 -> 60; else -> 10 }
        })
        Spacer(Modifier.height(12.dp))
        Text(s.repeat, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(recurrenceOptions.map { recurrenceLabel(it, s) }, recurrenceOptions.indexOf(recurrence), { recurrence = recurrenceOptions[it] })
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(c.primary.copy(alpha = 0.10f))
                .clickable {
                    scope.launch {
                        val slot = container.calendar.suggestSlot(60)
                        if (slot == null) {
                            slotMessage = s.noFreeSlot
                        } else {
                            startAt = slot
                            endAt = slot + 3600_000L
                            slotMessage = "${s.freeSlotFound}: ${Fmt.date(slot, persian, false)} · ${Fmt.time(slot, persian)}"
                        }
                    }
                }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = c.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(s.suggestSchedule, style = MaterialTheme.typography.labelLarge, color = c.primary)
        }
        slotMessage?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
        }
        if (conflicts.isNotEmpty() && endAt > startAt) {
            Spacer(Modifier.height(10.dp))
            InfoBanner(
                icon = Icons.Outlined.Warning,
                text = "${s.conflictWarning}: ${conflicts.joinToString { it.title }}",
                tint = c.warning
            )
        }
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = title.isNotBlank() && endAt > startAt,
            onSave = {
                val base = event ?: EventEntity(title = "", startAt = startAt, endAt = endAt)
                scope.launch {
                    container.calendar.save(
                        base.copy(
                            title = title.trim(),
                            description = description.trim(),
                            startAt = startAt,
                            endAt = endAt,
                            allDay = allDay,
                            location = location.trim(),
                            category = category.trim(),
                            reminderMinutes = reminder,
                            recurrence = recurrence,
                        )
                    )
                    toast(context, s.eventSaved)
                    onDismiss()
                }
            },
            onCancel = onDismiss
        )
        if (event != null) {
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.danger.copy(alpha = 0.12f))
                    .clickable { confirmDelete = true }
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = null, tint = c.danger, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.delete, style = MaterialTheme.typography.labelLarge, color = c.danger)
            }
        }
    }

    if (pickStart) {
        DateTimePickerDialog(startAt, persian, includeTime = !allDay, onDismiss = { pickStart = false }) {
            startAt = it
            if (endAt <= startAt) endAt = startAt + 3600_000L
            pickStart = false
        }
    }
    if (pickEnd) {
        DateTimePickerDialog(endAt, persian, includeTime = !allDay, onDismiss = { pickEnd = false }) {
            endAt = it
            pickEnd = false
        }
    }
    if (confirmDelete && event != null) {
        ConfirmDialog(
            title = s.deleteEvent,
            message = s.deleteEventMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch { container.calendar.delete(event.id) }
                onDismiss()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

private fun startOfHour(millis: Long): Long {
    val dt = Dates.toLocalDateTime(millis)
    return Dates.fromDate(dt.toLocalDate(), java.time.LocalTime.of(dt.hour, 0))
}
