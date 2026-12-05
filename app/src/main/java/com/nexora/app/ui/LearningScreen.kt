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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Timer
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.LearningItemEntity
import com.nexora.app.data.db.LearningType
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
import com.nexora.app.design.StatTile
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun LearningScreen(container: AppContainer, settings: AppSettings) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    val items by container.learningItemDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val sessions by container.studySessionDao.observeAll().collectAsStateWithLifecycle(emptyList())

    var editing by remember { mutableStateOf<LearningItemEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var loggingFor by remember { mutableStateOf<LearningItemEntity?>(null) }
    var deleting by remember { mutableStateOf<LearningItemEntity?>(null) }

    val totalMinutes = sessions.sumOf { it.minutes }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(s.learningNav, "${items.count { !it.completed }} ${s.itemsInProgress}") {
            CircleIconButton(Icons.Outlined.Add, { editing = null; showEditor = true }, size = 40.dp, tint = c.primary)
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(s.totalStudyTime, Fmt.duration(totalMinutes, persian), Modifier.weight(1f), Icons.Outlined.Timer, c.info)
                    StatTile(s.sessionsCount, Fmt.number(sessions.size, persian), Modifier.weight(1f), Icons.Outlined.MenuBook, c.primary)
                }
            }
            if (items.isEmpty()) {
                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        EmptyCard(Icons.Outlined.School, s.noLearning, s.noLearningDesc, s.newLearningItem) {
                            editing = null; showEditor = true
                        }
                    }
                }
            } else {
                items(items, key = { it.id }) { item ->
                    val ratio = if (item.totalUnits <= 0) 0f else item.completedUnits.toFloat() / item.totalUnits
                    val itemSessions = sessions.filter { it.itemId == item.id }
                    val minutes = itemSessions.sumOf { it.minutes }
                    GlassCard(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        glow = if (item.completed) c.success else if (item.type == LearningType.COURSE.name) c.info else c.primary,
                        onClick = { editing = item; showEditor = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background((if (item.completed) c.success else c.primary).copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (item.type == LearningType.COURSE.name) Icons.Outlined.School else Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = if (item.completed) c.success else c.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1)
                                Text(
                                    "${item.author.ifBlank { if (item.type == LearningType.COURSE.name) s.course else s.book }} · ${Fmt.duration(minutes, persian)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textMuted
                                )
                            }
                            Pill(
                                if (item.type == LearningType.COURSE.name) s.course else s.book,
                                if (item.type == LearningType.COURSE.name) c.info else c.primary
                            )
                            IconAction(Icons.Outlined.Delete, { deleting = item }, c.textMuted)
                        }
                        Spacer(Modifier.height(9.dp))
                        NexoraProgressBar(ratio, color = if (item.completed) c.success else c.primary)
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${Fmt.number(item.completedUnits, persian)}/${Fmt.number(item.totalUnits, persian)} " +
                                    (if (item.type == LearningType.COURSE.name) s.lessons else s.pages),
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted
                            )
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(c.primary.copy(alpha = 0.14f))
                                    .clickable {
                                        scope.launch {
                                            container.learning.updateProgress(item, item.completedUnits + 1)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("+1", style = MaterialTheme.typography.labelMedium, color = c.primary)
                            }
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(c.info.copy(alpha = 0.14f))
                                    .clickable { loggingFor = item }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(s.logStudy, style = MaterialTheme.typography.labelMedium, color = c.info)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        LearningEditorSheet(editing, persian, { showEditor = false })
    }
    loggingFor?.let { item ->
        LogStudyDialog(item, persian) { loggingFor = null }
    }
    deleting?.let { item ->
        ConfirmDialog(
            title = s.deleteLearningItem,
            message = s.deleteLearningItemMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = { scope.launch { container.learning.delete(item.id) } },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun LearningEditorSheet(item: LearningItemEntity?, persian: Boolean, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val container = LocalAppContainer.current
    val context = androidx.compose.ui.platform.LocalContext.current

    var title by remember(item?.id) { mutableStateOf(item?.title ?: "") }
    var type by remember(item?.id) { mutableStateOf(item?.type ?: LearningType.BOOK.name) }
    var author by remember(item?.id) { mutableStateOf(item?.author ?: "") }
    var total by remember(item?.id) { mutableStateOf(item?.totalUnits?.takeIf { it > 0 }?.toString() ?: "") }
    var completed by remember(item?.id) { mutableStateOf(item?.completedUnits?.toString() ?: "0") }
    var notes by remember(item?.id) { mutableStateOf(item?.notes ?: "") }
    var confirmDelete by remember { mutableStateOf(false) }

    val types = listOf(LearningType.BOOK.name, LearningType.COURSE.name)

    EditorSheet(if (item == null) s.newLearningItem else s.editLearningItem, onDismiss) {
        NexoraTextField(title, { title = it }, s.learningTitle, isError = title.isBlank())
        Spacer(Modifier.height(12.dp))
        ChoiceChips(listOf(s.book, s.course), types.indexOf(type), { type = types[it] })
        Spacer(Modifier.height(10.dp))
        NexoraTextField(author, { author = it }, s.authorLabel)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) {
                NexoraTextField(total, { total = it }, s.totalUnits, keyboardType = KeyboardType.Number)
            }
            Box(Modifier.weight(1f)) {
                NexoraTextField(completed, { completed = it }, s.completedUnits, keyboardType = KeyboardType.Number)
            }
        }
        Spacer(Modifier.height(10.dp))
        NexoraTextField(notes, { notes = it }, s.notes, singleLine = false, minLines = 2)
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = title.isNotBlank(),
            onSave = {
                val base = item ?: LearningItemEntity(title = "")
                scope.launch {
                    container.learning.save(
                        base.copy(
                            title = title.trim(),
                            type = type,
                            author = author.trim(),
                            totalUnits = total.toIntOrNull() ?: 0,
                            completedUnits = (completed.toIntOrNull() ?: 0).coerceAtMost(total.toIntOrNull() ?: 0),
                            notes = notes,
                        )
                    )
                    toast(context, s.learningSaved)
                    onDismiss()
                }
            },
            onCancel = onDismiss
        )
        if (item != null) {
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

    if (confirmDelete && item != null) {
        ConfirmDialog(
            title = s.deleteLearningItem,
            message = s.deleteLearningItemMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch { container.learning.delete(item.id) }
                onDismiss()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
private fun LogStudyDialog(item: LearningItemEntity, persian: Boolean, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val container = LocalAppContainer.current
    var minutes by remember { mutableStateOf("30") }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        androidx.compose.material3.Surface(
            shape = RoundedCornerShape(22.dp),
            color = c.surfaceHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text(s.studySession, style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                Spacer(Modifier.height(12.dp))
                NexoraTextField(minutes, { minutes = it }, s.studyMinutes, keyboardType = KeyboardType.Number)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 45, 60).forEach { preset ->
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(c.surface.copy(alpha = 0.6f))
                                .clickable { minutes = preset.toString() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(Fmt.duration(preset, persian), style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                FormActions(
                    saveLabel = s.save,
                    cancelLabel = s.cancel,
                    enabled = (minutes.toIntOrNull() ?: 0) > 0,
                    onSave = {
                        scope.launch {
                            container.learning.logSession(item.id, minutes.toIntOrNull() ?: 0)
                            onDismiss()
                        }
                    },
                    onCancel = onDismiss
                )
            }
        }
    }
}
