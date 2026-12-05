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
import androidx.compose.material.icons.outlined.FolderOpen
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.Priority
import com.nexora.app.data.db.ProjectEntity
import com.nexora.app.data.db.ProjectStatus
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.ChoiceChips
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.ConfirmDialog
import com.nexora.app.design.GlassCard
import com.nexora.app.design.IconAction
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraProgressBar
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.i18n.AppStrings
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
private fun statusLabel(status: String, s: AppStrings): String = when (status) {
    ProjectStatus.ACTIVE.name -> s.active
    ProjectStatus.ON_HOLD.name -> s.onHold
    ProjectStatus.COMPLETED.name -> s.completedStatus
    else -> s.planning
}

@Composable
private fun statusColor(status: String): androidx.compose.ui.graphics.Color {
    val c = LocalNexoraColors.current
    return when (status) {
        ProjectStatus.ACTIVE.name -> c.success
        ProjectStatus.ON_HOLD.name -> c.warning
        ProjectStatus.COMPLETED.name -> c.info
        else -> c.primary
    }
}

@Composable
fun ProjectsScreen(container: AppContainer, settings: AppSettings, onOpenProject: (Long) -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    val projects by container.projectDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val milestones by container.projectMilestoneDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val allTasks by container.taskDao.observeAll().collectAsStateWithLifecycle(emptyList())

    var editing by remember { mutableStateOf<ProjectEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<ProjectEntity?>(null) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(s.projectsNav, "${projects.count { it.status == ProjectStatus.ACTIVE.name }} ${s.projectsActive}") {
            CircleIconButton(Icons.Outlined.Add, { editing = null; showEditor = true }, size = 40.dp, tint = c.primary)
        }
        if (projects.isEmpty()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                EmptyCard(Icons.Outlined.FolderOpen, s.noProjects, s.noProjectsDesc, s.newProject) {
                    editing = null; showEditor = true
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PageBottomPadding,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(projects, key = { it.id }) { project ->
                    val projectMilestones = milestones.filter { it.projectId == project.id }
                    val tasks = allTasks.filter { it.projectId == project.id }
                    val progress = when {
                        projectMilestones.isNotEmpty() -> projectMilestones.count { it.done }.toFloat() / projectMilestones.size
                        tasks.isNotEmpty() -> tasks.count { it.completed }.toFloat() / tasks.size
                        else -> 0f
                    }
                    GlassCard(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        glow = statusColor(project.status),
                        onClick = { onOpenProject(project.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(statusColor(project.status).copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.FolderOpen, contentDescription = null, tint = statusColor(project.status), modifier = Modifier.size(19.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(project.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1)
                                Text(
                                    "${tasks.count { it.completed }}/${tasks.size} ${s.projectTasks} · ${projectMilestones.count { it.done }}/${projectMilestones.size} ${s.milestones}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textMuted
                                )
                            }
                            IconAction(Icons.Outlined.Delete, { deleting = project }, c.textMuted)
                        }
                        Spacer(Modifier.height(9.dp))
                        NexoraProgressBar(progress, color = statusColor(project.status))
                        Spacer(Modifier.height(7.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Pill(statusLabel(project.status, s), statusColor(project.status), filled = true)
                            project.deadline?.let {
                                Pill(Fmt.date(it, persian, false), c.textMuted)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        ProjectEditorSheet(editing, persian, { showEditor = false })
    }
    deleting?.let { project ->
        ConfirmDialog(
            title = s.deleteProject,
            message = s.deleteProjectMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = { scope.launch { container.projects.delete(project.id) } },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
fun ProjectEditorSheet(project: ProjectEntity?, persian: Boolean, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val container = LocalAppContainer.current
    val context = androidx.compose.ui.platform.LocalContext.current

    var title by remember(project?.id) { mutableStateOf(project?.title ?: "") }
    var description by remember(project?.id) { mutableStateOf(project?.description ?: "") }
    var status by remember(project?.id) { mutableStateOf(project?.status ?: ProjectStatus.PLANNING.name) }
    var priority by remember(project?.id) { mutableStateOf(project?.priority ?: Priority.MEDIUM.name) }
    var deadline by remember(project?.id) { mutableStateOf(project?.deadline) }
    var notes by remember(project?.id) { mutableStateOf(project?.notes ?: "") }
    var pickDate by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val statuses = listOf(ProjectStatus.PLANNING.name, ProjectStatus.ACTIVE.name, ProjectStatus.ON_HOLD.name, ProjectStatus.COMPLETED.name)
    val priorities = listOf(Priority.LOW.name, Priority.MEDIUM.name, Priority.HIGH.name, Priority.URGENT.name)

    EditorSheet(if (project == null) s.newProject else s.editProject, onDismiss) {
        NexoraTextField(title, { title = it }, s.projectTitle, isError = title.isBlank())
        Spacer(Modifier.height(10.dp))
        NexoraTextField(description, { description = it }, s.projectDescription, singleLine = false, minLines = 2)
        Spacer(Modifier.height(12.dp))
        Text(s.status, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(statuses.map { statusLabel(it, s) }, statuses.indexOf(status), { status = statuses[it] })
        Spacer(Modifier.height(12.dp))
        Text(s.priority, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(priorities.map { priorityLabel(it, s) }, priorities.indexOf(priority), { priority = priorities[it] })
        Spacer(Modifier.height(12.dp))
        GlassCard(Modifier.fillMaxWidth(), padding = 12.dp, onClick = { pickDate = true }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.projectDeadline, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                    Text(
                        deadline?.let { Fmt.date(it, persian) } ?: s.optional,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (deadline == null) c.textMuted else c.textPrimary
                    )
                }
                if (deadline != null) IconAction(Icons.Outlined.Delete, { deadline = null }, c.textMuted)
            }
        }
        Spacer(Modifier.height(10.dp))
        NexoraTextField(notes, { notes = it }, s.projectNotes, singleLine = false, minLines = 3)
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = title.isNotBlank(),
            onSave = {
                val base = project ?: ProjectEntity(title = "")
                scope.launch {
                    container.projects.save(
                        base.copy(
                            title = title.trim(),
                            description = description.trim(),
                            status = status,
                            priority = priority,
                            deadline = deadline,
                            notes = notes,
                        )
                    )
                    toast(context, s.projectSaved)
                    onDismiss()
                }
            },
            onCancel = onDismiss
        )
        if (project != null) {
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
        DateTimePickerDialog(deadline ?: Dates.now(), persian, includeTime = false, onDismiss = { pickDate = false }) {
            deadline = it; pickDate = false
        }
    }
    if (confirmDelete && project != null) {
        ConfirmDialog(
            title = s.deleteProject,
            message = s.deleteProjectMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch { container.projects.delete(project.id) }
                onDismiss()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
fun ProjectDetailScreen(container: AppContainer, settings: AppSettings, projectId: Long, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    val project by container.projects.project(projectId).collectAsStateWithLifecycle(initialValue = null)
    val milestones by container.projects.milestones(projectId).collectAsStateWithLifecycle(emptyList())
    val tasks by container.projects.tasks(projectId).collectAsStateWithLifecycle(emptyList())

    var showEditor by remember { mutableStateOf(false) }
    var newMilestone by remember { mutableStateOf("") }
    var newTask by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }

    val current = project

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(current?.title ?: s.projectsNav, current?.let { statusLabel(it.status, s) }, onBack = onBack) {
            if (current != null) {
                CircleIconButton(Icons.Outlined.Edit, { showEditor = true }, size = 36.dp, tint = c.primary)
                Spacer(Modifier.width(6.dp))
                CircleIconButton(Icons.Outlined.Delete, { confirmDelete = true }, size = 36.dp, tint = c.danger)
            }
        }
        if (current == null) {
            EmptyCard(Icons.Outlined.FolderOpen, s.noProjects, s.noProjectsDesc)
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PageBottomPadding,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), glow = statusColor(current.status)) {
                        if (current.description.isNotBlank()) {
                            Text(current.description, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                            Spacer(Modifier.height(10.dp))
                        }
                        val statuses = listOf(ProjectStatus.PLANNING.name, ProjectStatus.ACTIVE.name, ProjectStatus.ON_HOLD.name, ProjectStatus.COMPLETED.name)
                        ChoiceChips(statuses.map { statusLabel(it, s) }, statuses.indexOf(current.status), { index ->
                            scope.launch { container.projects.save(current.copy(status = statuses[index])) }
                        })
                        current.deadline?.let {
                            Spacer(Modifier.height(10.dp))
                            Pill("${s.projectDeadline}: ${Fmt.date(it, persian)}", c.warning)
                        }
                    }
                }
                item { SectionRow(s.projectMilestones, s.addMilestone) }
                items(milestones, key = { it.id }) { milestone ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        GlassCard(Modifier.fillMaxWidth(), padding = 11.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(26.dp).clip(CircleShape).clickable {
                                        scope.launch { container.projects.toggleMilestone(milestone) }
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
                                IconAction(Icons.Outlined.Delete, { scope.launch { container.projects.deleteMilestone(milestone.id) } }, c.textMuted)
                            }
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
                                    container.projects.addMilestone(projectId, newMilestone)
                                    newMilestone = ""
                                }
                            }
                        }, tint = c.primary, size = 44.dp)
                    }
                }
                item { SectionRow(s.projectTasks) }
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
                            Text(s.noProjectTasks, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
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
                            NexoraTextField(newTask, { newTask = it }, s.addProjectTask)
                        }
                        CircleIconButton(Icons.Outlined.Add, {
                            if (newTask.isNotBlank()) {
                                scope.launch {
                                    container.tasks.save(TaskEntity(title = newTask.trim(), projectId = projectId))
                                    newTask = ""
                                }
                            }
                        }, tint = c.primary, size = 44.dp)
                    }
                }
                if (current.notes.isNotBlank()) {
                    item {
                        GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            Text(s.projectNotes, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            Text(current.notes, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showEditor && current != null) {
        ProjectEditorSheet(current, persian, { showEditor = false })
    }
    if (confirmDelete && current != null) {
        ConfirmDialog(
            title = s.deleteProject,
            message = s.deleteProjectMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch {
                    container.projects.delete(current.id)
                    onBack()
                }
            },
            onDismiss = { confirmDelete = false }
        )
    }
}
