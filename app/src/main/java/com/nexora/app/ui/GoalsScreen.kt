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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.GoalEntity
import com.nexora.app.data.db.GoalTerm
import com.nexora.app.data.db.Priority
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.ChoiceChips
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.ConfirmDialog
import com.nexora.app.design.GlassCard
import com.nexora.app.design.IconAction
import com.nexora.app.design.IconTextButton
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraProgressBar
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.design.PremiumHeroCard
import com.nexora.app.design.PremiumMetric
import com.nexora.app.design.PremiumPageTitle
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun GoalsScreen(container: AppContainer, settings: AppSettings, onOpenGoal: (Long) -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    val goals by container.goalDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val milestones by container.goalMilestoneDao.observeAll().collectAsStateWithLifecycle(emptyList())

    var filter by remember { mutableStateOf(0) }
    var editing by remember { mutableStateOf<GoalEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<GoalEntity?>(null) }

    // Group milestones once per data change instead of filtering the full list for every row.
    val milestonesByGoal = remember(milestones) { milestones.groupBy { it.goalId } }
    val filtered = remember(goals, filter) {
        when (filter) {
            1 -> goals.filter { !it.completed }
            2 -> goals.filter { it.completed }
            else -> goals
        }
    }
    val activeCount = remember(goals) { goals.count { !it.completed } }
    val doneCount = goals.size - activeCount
    val milestoneDone = remember(milestones) { milestones.count { it.done } }

    Box(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "title") {
                PremiumPageTitle(
                    title = s.goals,
                    subtitle = "$activeCount ${s.goalsActive}",
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    CircleIconButton(Icons.Outlined.Add, { editing = null; showEditor = true }, size = 42.dp, tint = c.primary)
                }
            }
            item(key = "hero") {
                PremiumHeroCard(
                    eyebrow = s.goals,
                    value = "$doneCount/${goals.size}",
                    supporting = "$activeCount ${s.goalsActive}",
                    icon = Icons.Outlined.Flag,
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PremiumMetric(s.active, activeCount.toString(), c.warning, Modifier.weight(1f))
                        PremiumMetric(s.completed, doneCount.toString(), c.success, Modifier.weight(1f))
                        PremiumMetric(s.milestones, "$milestoneDone/${milestones.size}", c.secondary, Modifier.weight(1f))
                    }
                }
            }
            item(key = "filters") {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    ChoiceChips(listOf(s.all, s.active, s.completed), filter, { filter = it })
                }
            }
            if (filtered.isEmpty()) {
                item(key = "empty") {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        EmptyCard(Icons.Outlined.Flag, s.emptyGoals, s.emptyGoalsDesc, s.addFirstGoal) {
                            editing = null; showEditor = true
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { goal ->
                    val goalMilestones = milestonesByGoal[goal.id].orEmpty()
                    val goalDone = goalMilestones.count { it.done }
                    val progress = if (goalMilestones.isEmpty()) 0f else goalDone.toFloat() / goalMilestones.size
                    val accent = if (goal.completed) c.success else c.warning
                    GlassCard(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        glow = accent,
                        onClick = { onOpenGoal(goal.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Flag, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    goal.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.textPrimary,
                                    textDecoration = if (goal.completed) TextDecoration.LineThrough else null,
                                    maxLines = 1
                                )
                                if (goal.description.isNotBlank()) {
                                    Text(goal.description, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1)
                                }
                            }
                            Pill(
                                if (goal.term == GoalTerm.LONG.name) s.longTerm else s.shortTerm,
                                accent
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        NexoraProgressBar(progress, color = accent)
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "$goalDone/${goalMilestones.size} ${s.milestones}",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted
                            )
                            goal.targetDate?.let {
                                Text(
                                    "${Fmt.date(it, persian, false)} · ${Dates.daysBetween(Dates.now(), it)} ${s.daysLeftShort}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        GoalEditorSheet(goal = editing, persian = persian, onDismiss = { showEditor = false })
    }

    deleting?.let { goal ->
        ConfirmDialog(
            title = s.deleteGoal,
            message = s.deleteGoalMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = { scope.launch { container.goals.delete(goal.id) } },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
fun GoalEditorSheet(goal: GoalEntity?, persian: Boolean, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val container = LocalAppContainer.current

    var title by remember(goal?.id) { mutableStateOf(goal?.title ?: "") }
    var description by remember(goal?.id) { mutableStateOf(goal?.description ?: "") }
    var term by remember(goal?.id) { mutableStateOf(goal?.term ?: GoalTerm.SHORT.name) }
    var priority by remember(goal?.id) { mutableStateOf(goal?.priority ?: Priority.MEDIUM.name) }
    var targetDate by remember(goal?.id) { mutableStateOf(goal?.targetDate) }
    var category by remember(goal?.id) { mutableStateOf(goal?.category ?: "") }
    var pickDate by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val terms = listOf(GoalTerm.SHORT.name, GoalTerm.LONG.name)
    val priorities = listOf(Priority.LOW.name, Priority.MEDIUM.name, Priority.HIGH.name, Priority.URGENT.name)

    EditorSheet(if (goal == null) s.newGoal else s.editGoal, onDismiss) {
        NexoraTextField(title, { title = it }, s.goalTitle, isError = title.isBlank())
        Spacer(Modifier.height(10.dp))
        NexoraTextField(description, { description = it }, s.description, singleLine = false, minLines = 2)
        Spacer(Modifier.height(14.dp))
        Text(s.goalTerm, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(listOf(s.shortTerm, s.longTerm), terms.indexOf(term), { term = terms[it] })
        Spacer(Modifier.height(14.dp))
        Text(s.priority, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(priorities.map { priorityLabel(it, s) }, priorities.indexOf(priority), { priority = priorities[it] })
        Spacer(Modifier.height(14.dp))
        GlassCard(Modifier.fillMaxWidth(), padding = 12.dp, onClick = { pickDate = true }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.targetDate, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        targetDate?.let { Fmt.date(it, persian) } ?: s.noDueDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (targetDate == null) c.textMuted else c.textPrimary
                    )
                }
                if (targetDate != null) {
                    IconAction(Icons.Outlined.Delete, { targetDate = null }, c.textMuted)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        NexoraTextField(category, { category = it }, s.category)
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = title.isNotBlank(),
            onSave = {
                val base = goal ?: GoalEntity(title = "")
                scope.launch {
                    container.goals.save(
                        base.copy(
                            title = title.trim(),
                            description = description.trim(),
                            term = term,
                            priority = priority,
                            targetDate = targetDate,
                            category = category.trim(),
                        )
                    )
                    toast(context, s.goalCompleted)
                    onDismiss()
                }
            },
            onCancel = onDismiss
        )
        if (goal != null) {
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

    if (pickDate) {
        DateTimePickerDialog(targetDate ?: Dates.now(), persian, includeTime = false, onDismiss = { pickDate = false }) {
            targetDate = it
            pickDate = false
        }
    }
    if (confirmDelete && goal != null) {
        ConfirmDialog(
            title = s.deleteGoal,
            message = s.deleteGoalMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch { container.goals.delete(goal.id) }
                onDismiss()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
fun GoalDetailScreen(container: AppContainer, settings: AppSettings, goalId: Long, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    val goal by container.goals.goal(goalId).collectAsStateWithLifecycle(initialValue = null)
    val milestones by container.goals.milestones(goalId).collectAsStateWithLifecycle(emptyList())
    val tasks by container.goals.tasks(goalId).collectAsStateWithLifecycle(emptyList())

    var showEditor by remember { mutableStateOf(false) }
    var newMilestone by remember { mutableStateOf("") }
    var newTask by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }

    val current = goal
    val progress = if (milestones.isEmpty()) 0f else milestones.count { it.done }.toFloat() / milestones.size

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(current?.title ?: s.goals, s.milestones, onBack = onBack) {
            if (current != null) {
                CircleIconButton(Icons.Outlined.Edit, { showEditor = true }, size = 38.dp, tint = c.primary)
                Spacer(Modifier.width(6.dp))
                CircleIconButton(Icons.Outlined.Delete, { confirmDelete = true }, size = 38.dp, tint = c.danger)
            }
        }
        if (current == null) {
            EmptyCard(Icons.Outlined.Flag, s.emptyGoals, s.emptyGoalsDesc)
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PageBottomPadding,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), glow = if (current.completed) c.success else c.warning) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(current.title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
                                if (current.description.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(current.description, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                                }
                            }
                            Pill(if (current.term == GoalTerm.LONG.name) s.longTerm else s.shortTerm, c.warning)
                        }
                        Spacer(Modifier.height(12.dp))
                        NexoraProgressBar(progress, color = if (current.completed) c.success else c.warning)
                        Spacer(Modifier.height(6.dp))
                        Text("${(progress * 100).toInt()}% · ${milestones.count { it.done }}/${milestones.size} ${s.milestones}", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconTextButton(
                                icon = if (current.completed) Icons.Outlined.RadioButtonUnchecked else Icons.Outlined.CheckCircle,
                                text = if (current.completed) s.markIncomplete else s.markComplete,
                                onClick = { scope.launch { container.goals.setCompleted(current, !current.completed) } },
                                tint = if (current.completed) c.textMuted else c.success
                            )
                            current.targetDate?.let {
                                Pill("${Fmt.date(it, persian, false)}", c.textMuted)
                            }
                        }
                    }
                }

                item { SectionRow(s.milestones, s.addMilestone) }
                items(milestones, key = { it.id }) { milestone ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        GlassCard(Modifier.fillMaxWidth(), padding = 11.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(26.dp).clip(CircleShape).clickable {
                                        scope.launch { container.goals.toggleMilestone(milestone) }
                                    },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (milestone.done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (milestone.done) c.success else c.textMuted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    milestone.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (milestone.done) c.textMuted else c.textPrimary,
                                    textDecoration = if (milestone.done) TextDecoration.LineThrough else null,
                                    modifier = Modifier.weight(1f)
                                )
                                IconAction(Icons.Outlined.Delete, { scope.launch { container.goals.deleteMilestone(milestone.id) } }, c.textMuted)
                            }
                        }
                    }
                }
                if (milestones.isEmpty()) {
                    item {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            Text(s.noMilestones, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                        }
                    }
                }
                item {
                    Row(
                        Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(Modifier.weight(1f)) {
                            NexoraTextField(newMilestone, { newMilestone = it }, s.milestoneTitle)
                        }
                        CircleIconButton(Icons.Outlined.Add, {
                            if (newMilestone.isNotBlank()) {
                                scope.launch {
                                    container.goals.addMilestone(goalId, newMilestone)
                                    newMilestone = ""
                                }
                            }
                        }, tint = c.primary, size = 44.dp)
                    }
                }

                item { SectionRow(s.linkedTasks) }
                items(tasks, key = { it.id }) { task ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        TaskCard(
                            task = task,
                            persian = persian,
                            onToggle = { scope.launch { container.tasks.setCompleted(task, !task.completed) } },
                            onClick = { },
                            onDelete = { scope.launch { container.tasks.delete(task.id) } }
                        )
                    }
                }
                if (tasks.isEmpty()) {
                    item {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            Text(s.noLinkedTasks, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                        }
                    }
                }
                item {
                    Row(
                        Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(Modifier.weight(1f)) {
                            NexoraTextField(newTask, { newTask = it }, s.taskTitle)
                        }
                        CircleIconButton(Icons.Outlined.Add, {
                            if (newTask.isNotBlank()) {
                                scope.launch {
                                    container.tasks.save(TaskEntity(title = newTask.trim(), goalId = goalId))
                                    newTask = ""
                                }
                            }
                        }, tint = c.primary, size = 44.dp)
                    }
                }
            }
        }
    }

    if (showEditor && current != null) {
        GoalEditorSheet(goal = current, persian = persian, onDismiss = { showEditor = false })
    }
    if (confirmDelete && current != null) {
        ConfirmDialog(
            title = s.deleteGoal,
            message = s.deleteGoalMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch {
                    container.goals.delete(current.id)
                    onBack()
                }
            },
            onDismiss = { confirmDelete = false }
        )
    }
}
