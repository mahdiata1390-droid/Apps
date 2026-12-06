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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TaskAlt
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.ChecklistItem
import com.nexora.app.data.db.Priority
import com.nexora.app.data.db.Recurrence
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.ChoiceChips
import com.nexora.app.design.ConfirmDialog
import com.nexora.app.design.GlassCard
import com.nexora.app.design.IconAction
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.PremiumHeroCard
import com.nexora.app.design.PremiumMetric
import com.nexora.app.design.PremiumPageTitle
import com.nexora.app.design.SearchField
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.launch

private enum class TaskFilter { TODAY, UPCOMING, ALL, OVERDUE, COMPLETED }

@Composable
fun TasksScreen(container: AppContainer, settings: AppSettings) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    val tasks by container.taskDao.observeMain().collectAsStateWithLifecycle(emptyList())

    var filter by remember { mutableStateOf(TaskFilter.TODAY) }
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<TaskEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<TaskEntity?>(null) }

    val now = Dates.now()
    val todayStart = Dates.todayStart()

    val todayTasks = remember(tasks, todayStart) {
        tasks.filter { it.dueAt != null && Dates.isToday(it.dueAt!!) }
    }
    val doneToday = remember(todayTasks) { todayTasks.count { it.completed } }
    val overdueAll = remember(tasks, todayStart) {
        tasks.filter { !it.completed && it.dueAt != null && it.dueAt!! < now && !Dates.isToday(it.dueAt!!) }
    }
    val openCount = remember(tasks) { tasks.count { !it.completed } }

    val filtered = remember(tasks, filter, query, todayStart) {
        tasks.filter { task ->
            val matchesQuery = query.isBlank() ||
                task.title.contains(query, true) || task.description.contains(query, true) ||
                task.category.contains(query, true) || task.tags.contains(query, true)
            val matchesFilter = when (filter) {
                TaskFilter.TODAY -> task.dueAt != null && Dates.isToday(task.dueAt!!) && !task.completed
                TaskFilter.UPCOMING -> !task.completed && task.dueAt != null && task.dueAt!! > Dates.endOfDay(now)
                TaskFilter.ALL -> !task.completed
                TaskFilter.OVERDUE -> !task.completed && task.dueAt != null && task.dueAt!! < now && !Dates.isToday(task.dueAt!!)
                TaskFilter.COMPLETED -> task.completed
            }
            matchesQuery && matchesFilter
        }
    }
    val filterLabels = remember(s) { listOf(s.today, s.upcoming, s.all, s.overdue, s.completed) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "title") {
                PremiumPageTitle(s.tasks, "$openCount ${s.upcoming}") {
                    CircleIconButton(
                        Icons.Outlined.Add,
                        onClick = { editing = null; showEditor = true },
                        size = 44.dp,
                        tint = c.primary
                    )
                }
            }

            item(key = "hero") {
                PremiumHeroCard(
                    eyebrow = s.dailyProgress,
                    value = "$doneToday/${todayTasks.size}",
                    supporting = if (todayTasks.isEmpty()) s.emptyTasksDesc
                    else "$doneToday ${s.completedOfTotal} ${todayTasks.size}",
                    icon = Icons.Outlined.TaskAlt,
                    footer = {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PremiumMetric(s.today, "${todayTasks.count { !it.completed }}", c.info, Modifier.weight(1f))
                            PremiumMetric(s.overdue, "${overdueAll.size}", c.danger, Modifier.weight(1f))
                            PremiumMetric(s.completed, "${tasks.count { it.completed }}", c.success, Modifier.weight(1f))
                        }
                    }
                )
            }

            item(key = "search") {
                Column {
                    SearchField(query, { query = it }, s.searchTasks)
                    Spacer(Modifier.height(10.dp))
                    ChoiceChips(filterLabels, filter.ordinal, { filter = TaskFilter.entries[it] })
                }
            }

            if (overdueAll.isNotEmpty() && filter != TaskFilter.OVERDUE) {
                item(key = "overdue-banner") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.danger.copy(alpha = 0.12f))
                            .clickable { scope.launch { container.tasks.rescheduleOverdueToToday() } }
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${overdueAll.size} ${s.overdue} · ${s.rescheduleOverdue}",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.danger,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Outlined.Check, contentDescription = null, tint = c.danger, modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "empty") {
                    EmptyCard(Icons.Outlined.TaskAlt, s.emptyTasks, s.emptyTasksDesc, s.addFirstTask) {
                        editing = null; showEditor = true
                    }
                }
            } else {
                items(filtered, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        persian = persian,
                        onToggle = { scope.launch { container.tasks.setCompleted(task, !task.completed) } },
                        onClick = { editing = task; showEditor = true },
                        onDelete = { deleting = task }
                    )
                }
            }
        }
    }

    if (showEditor) {
        TaskEditorSheet(
            task = editing,
            persian = persian,
            onDismiss = { showEditor = false },
            onSaved = { showEditor = false }
        )
    }

    deleting?.let { task ->
        ConfirmDialog(
            title = s.deleteTask,
            message = s.deleteTaskMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = { scope.launch { container.tasks.delete(task.id) } },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
fun TaskEditorSheet(
    task: TaskEntity?,
    persian: Boolean,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
    presetGoalId: Long? = null,
    presetProjectId: Long? = null,
) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val container = LocalAppContainer.current

    var title by remember(task?.id) { mutableStateOf(task?.title ?: "") }
    var description by remember(task?.id) { mutableStateOf(task?.description ?: "") }
    var priority by remember(task?.id) { mutableStateOf(task?.priority ?: Priority.MEDIUM.name) }
    var dueAt by remember(task?.id) { mutableStateOf(task?.dueAt) }
    var reminderMinutes by remember(task?.id) { mutableStateOf(task?.reminderAt?.let { r -> task.dueAt?.let { d -> ((d - r) / 60000L).toInt() } } ?: 10) }
    var reminderEnabled by remember(task?.id) { mutableStateOf(task?.reminderAt != null) }
    var recurrence by remember(task?.id) { mutableStateOf(task?.recurrence ?: Recurrence.NONE.name) }
    var category by remember(task?.id) { mutableStateOf(task?.category ?: "") }
    var checklist by remember(task?.id) { mutableStateOf(task?.checklist ?: emptyList()) }
    var newItem by remember(task?.id) { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val priorityOptions = listOf(Priority.LOW.name, Priority.MEDIUM.name, Priority.HIGH.name, Priority.URGENT.name)
    val recurrenceOptions = listOf(Recurrence.NONE.name, Recurrence.DAILY.name, Recurrence.WEEKLY.name, Recurrence.MONTHLY.name)

    EditorSheet(if (task == null) s.newTask else s.editTask, onDismiss) {
        NexoraTextField(title, { title = it }, s.taskTitle, isError = title.isBlank())
        Spacer(Modifier.height(10.dp))
        NexoraTextField(description, { description = it }, s.description, singleLine = false, minLines = 3)
        Spacer(Modifier.height(14.dp))
        Text(s.priority, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(priorityOptions.map { priorityLabel(it, s) }, priorityOptions.indexOf(priority), { priority = priorityOptions[it] })
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassCard(Modifier.weight(1f), padding = 12.dp, onClick = { showDatePicker = true }) {
                Text(s.dueDate, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    dueAt?.let { "${Fmt.date(it, persian, includeYear = false)} · ${Fmt.time(it, persian)}" } ?: s.noDueDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (dueAt == null) c.textMuted else c.textPrimary
                )
            }
            if (dueAt != null) {
                IconAction(Icons.Outlined.Clear, { dueAt = null; reminderEnabled = false }, c.textMuted)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(s.reminder, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        val reminderLabels = listOf(s.noReminder, "10 ${s.minute}", "30 ${s.minute}", "1 ${s.hour}")
        ChoiceChips(reminderLabels, if (!reminderEnabled) 0 else listOf(10, 30, 60).indexOf(reminderMinutes).let { if (it < 0) 1 else it + 1 }, {
            reminderEnabled = it != 0
            reminderMinutes = when (it) { 1 -> 10; 2 -> 30; 3 -> 60; else -> 10 }
        })
        Spacer(Modifier.height(14.dp))
        Text(s.repeat, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(recurrenceOptions.map { recurrenceLabel(it, s) }, recurrenceOptions.indexOf(recurrence), { recurrence = recurrenceOptions[it] })
        Spacer(Modifier.height(14.dp))
        NexoraTextField(category, { category = it }, s.category)
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.checklist, style = MaterialTheme.typography.labelLarge, color = c.textMuted, modifier = Modifier.weight(1f))
            Text("${checklist.count { it.done }}/${checklist.size}", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
        }
        Spacer(Modifier.height(6.dp))
        checklist.forEachIndexed { index, item ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable {
                            checklist = checklist.toMutableList().also { it[index] = item.copy(done = !item.done) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (item.done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (item.done) c.success else c.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    item.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.done) c.textMuted else c.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconAction(Icons.Outlined.Clear, { checklist = checklist.toMutableList().also { it.removeAt(index) } }, c.textMuted, contentDescription = null, modifier = Modifier.size(28.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) {
                NexoraTextField(newItem, { newItem = it }, s.addSubtaskPlaceholder)
            }
            CircleIconButton(Icons.Outlined.Add, {
                if (newItem.isNotBlank()) {
                    checklist = checklist + ChecklistItem(newItem.trim())
                    newItem = ""
                }
            }, tint = c.primary, size = 44.dp)
        }
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = title.isNotBlank(),
            onSave = {
                val base = task ?: TaskEntity(title = "")
                val reminderAt = if (reminderEnabled && dueAt != null) dueAt!! - reminderMinutes * 60_000L else null
                val built = base.copy(
                    title = title.trim(),
                    description = description.trim(),
                    priority = priority,
                    dueAt = dueAt,
                    reminderAt = reminderAt,
                    recurrence = recurrence,
                    category = category.trim(),
                    checklist = checklist,
                    goalId = task?.goalId ?: presetGoalId,
                    projectId = task?.projectId ?: presetProjectId,
                )
                scope.launch {
                    container.tasks.save(built)
                    onSaved()
                }
                toast(context, s.taskSaved)
            },
            onCancel = onDismiss
        )
        if (task != null) {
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

    if (showDatePicker) {
        DateTimePickerDialog(
            initialMillis = dueAt ?: Dates.now(),
            persian = persian,
            includeTime = true,
            onDismiss = { showDatePicker = false },
            onConfirm = { dueAt = it; showDatePicker = false }
        )
    }

    if (confirmDelete && task != null) {
        ConfirmDialog(
            title = s.deleteTask,
            message = s.deleteTaskMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch { container.tasks.delete(task.id) }
                onSaved()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}
