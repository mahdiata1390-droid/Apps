package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.HabitEntity
import com.nexora.app.data.db.HabitFrequency
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.ChoiceChips
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.ConfirmDialog
import com.nexora.app.design.GlassCard
import com.nexora.app.design.HeatmapRow
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraProgressBar
import com.nexora.app.design.NexoraSwitchRow
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.design.PremiumHeroCard
import com.nexora.app.design.PremiumMetric
import com.nexora.app.design.PremiumPageTitle
import com.nexora.app.domain.Habits
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun HabitsScreen(container: AppContainer, settings: AppSettings) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian
    val todayKey = Dates.dayKey(Dates.now())

    val habits by container.habitDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val logs by container.habitLogDao.observeAll().collectAsStateWithLifecycle(emptyList())

    var editing by remember { mutableStateOf<HabitEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val doneTodayIds = remember(logs, todayKey) {
        logs.asSequence().filter { it.dateKey == todayKey }.map { it.habitId }.toSet()
    }
    val doneToday = remember(habits, doneTodayIds) { habits.count { it.id in doneTodayIds } }
    val bestStreak = remember(habits, logs) {
        habits.maxOfOrNull { Habits.stats(it, logs).currentStreak } ?: 0
    }
    val avgRate = remember(habits, logs) {
        if (habits.isEmpty()) 0 else (habits.sumOf { Habits.stats(it, logs).completionRate.toDouble() } / habits.size * 100).toInt()
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "title") {
                PremiumPageTitle(s.habits, "$doneToday/${habits.size} ${s.today}") {
                    CircleIconButton(Icons.Outlined.Add, { editing = null; showEditor = true }, size = 44.dp, tint = c.primary)
                }
            }

            item(key = "hero") {
                PremiumHeroCard(
                    eyebrow = s.today,
                    value = "$doneToday/${habits.size}",
                    supporting = if (habits.isEmpty()) s.emptyHabitsDesc else "$avgRate% · ${s.last30Days}",
                    icon = Icons.Outlined.LocalFireDepartment,
                    footer = {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PremiumMetric(s.habitStreakLabel, "$bestStreak", c.warning, Modifier.weight(1f))
                            PremiumMetric(s.today, "$doneToday", c.success, Modifier.weight(1f))
                            PremiumMetric(s.all, "${habits.size}", c.info, Modifier.weight(1f))
                        }
                    }
                )
            }

            if (habits.isEmpty()) {
                item(key = "empty") {
                    EmptyCard(Icons.Outlined.LocalFireDepartment, s.emptyHabits, s.emptyHabitsDesc, s.addFirstHabit) {
                        editing = null; showEditor = true
                    }
                }
            } else {
                items(habits, key = { it.id }) { habit ->
                    val stats = Habits.stats(habit, logs)
                    val isDone = habit.id in doneTodayIds
                    val color = runCatching { Color(android.graphics.Color.parseColor(habit.colorHex)) }.getOrDefault(c.primary)
                    GlassCard(
                        Modifier.fillMaxWidth(),
                        glow = if (isDone) c.success else color,
                        onClick = { editing = habit; showEditor = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(if (isDone) c.success.copy(alpha = 0.22f) else color.copy(alpha = 0.14f))
                                    .border(1.dp, (if (isDone) c.success else color).copy(alpha = 0.32f), CircleShape)
                                    .clickable { scope.launch { container.habits.toggle(habit.id) } },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (isDone) Icons.Outlined.Check else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isDone) c.success else color,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(habit.name, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1)
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Pill("${stats.currentStreak} ${s.habitStreakLabel}", c.warning)
                                    Pill("${stats.weekDone}/${stats.weekTarget} ${s.thisWeek}", color)
                                }
                            }
                            Text(
                                "${(stats.completionRate * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isDone) c.success else c.textMuted
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        NexoraProgressBar(stats.completionRate, color = if (isDone) c.success else color)
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(s.last30Days, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                            Spacer(Modifier.width(8.dp))
                            HeatmapRow(stats.last30.takeLast(13), cellSize = 15.dp, color = if (isDone) c.success else color)
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        HabitEditorSheet(habit = editing, persian = persian, onDismiss = { showEditor = false })
    }
}

@Composable
private fun DayToggle(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalNexoraColors.current
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (selected) c.primary.copy(alpha = 0.22f) else c.surface.copy(alpha = 0.5f))
            .border(1.dp, if (selected) c.primary else c.border, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) c.glow else c.textMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun HabitEditorSheet(habit: HabitEntity?, persian: Boolean, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val container = LocalAppContainer.current

    var name by remember(habit?.id) { mutableStateOf(habit?.name ?: "") }
    var description by remember(habit?.id) { mutableStateOf(habit?.description ?: "") }
    var frequency by remember(habit?.id) { mutableStateOf(habit?.frequency ?: HabitFrequency.DAILY.name) }
    var days by remember(habit?.id) {
        mutableStateOf(habit?.daysOfWeek?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.toSet() ?: emptySet())
    }
    var target by remember(habit?.id) { mutableStateOf(habit?.targetPerWeek ?: 7) }
    var reminderEnabled by remember(habit?.id) { mutableStateOf(habit?.reminderMinuteOfDay != null) }
    var reminderHour by remember(habit?.id) { mutableStateOf((habit?.reminderMinuteOfDay ?: 480) / 60) }
    var confirmDelete by remember { mutableStateOf(false) }

    val frequencies = listOf(HabitFrequency.DAILY.name, HabitFrequency.WEEKLY.name, HabitFrequency.CUSTOM.name)
    val dayOptions: List<Pair<String, Int>> = if (persian) {
        listOf("ش" to 6, "ی" to 7, "د" to 1, "س" to 2, "چ" to 3, "پ" to 4, "ج" to 5)
    } else {
        listOf("M" to 1, "T" to 2, "W" to 3, "T" to 4, "F" to 5, "S" to 6, "S" to 7)
    }

    EditorSheet(if (habit == null) s.newHabit else s.editHabit, onDismiss) {
        NexoraTextField(name, { name = it }, s.habitName, isError = name.isBlank())
        Spacer(Modifier.height(10.dp))
        NexoraTextField(description, { description = it }, s.description, singleLine = false, minLines = 2)
        Spacer(Modifier.height(14.dp))
        Text(s.frequency, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(listOf(s.daily, s.weekly, s.custom), frequencies.indexOf(frequency), { frequency = frequencies[it] })
        if (frequency != HabitFrequency.DAILY.name) {
            Spacer(Modifier.height(12.dp))
            Text(s.daysOfWeek, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                dayOptions.forEach { (label, value) ->
                    DayToggle(label, days.contains(value)) {
                        days = if (days.contains(value)) days - value else days + value
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("${s.targetPerWeek}: $target", style = MaterialTheme.typography.labelLarge, color = c.textMuted)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..7).forEach { value ->
                    DayToggle("$value", target == value) { target = value }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        NexoraSwitchRow(s.reminder, reminderEnabled, { reminderEnabled = it })
        if (reminderEnabled) {
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(6, 8, 9, 12, 15, 18, 20, 21).forEach { hour ->
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (reminderHour == hour) c.primary.copy(alpha = 0.2f) else c.surface.copy(alpha = 0.4f))
                            .border(1.dp, if (reminderHour == hour) c.primary else c.border, RoundedCornerShape(50))
                            .clickable { reminderHour = hour }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(Fmt.time(hour, 0, persian), style = MaterialTheme.typography.labelMedium, color = if (reminderHour == hour) c.glow else c.textSecondary)
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = name.isNotBlank(),
            onSave = {
                val base = habit ?: HabitEntity(name = "")
                scope.launch {
                    container.habits.save(
                        base.copy(
                            name = name.trim(),
                            description = description.trim(),
                            frequency = frequency,
                            daysOfWeek = days.sorted().joinToString(","),
                            targetPerWeek = if (frequency == HabitFrequency.DAILY.name) 7 else target,
                            reminderMinuteOfDay = if (reminderEnabled) reminderHour * 60 else null,
                        )
                    )
                    toast(context, s.habitSaved)
                    onDismiss()
                }
            },
            onCancel = onDismiss
        )
        if (habit != null) {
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

    if (confirmDelete && habit != null) {
        ConfirmDialog(
            title = s.deleteHabit,
            message = s.deleteHabitMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch { container.habits.delete(habit.id) }
                onDismiss()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}
