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
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.ShoppingCart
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
import com.nexora.app.data.db.LifeItemEntity
import com.nexora.app.data.db.LifeType
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.ChoiceChips
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.ConfirmDialog
import com.nexora.app.design.GlassCard
import com.nexora.app.design.IconAction
import com.nexora.app.design.InfoBanner
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraSwitchRow
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.i18n.AppStrings
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
private fun lifeTypeLabel(type: String, s: AppStrings): String = when (type) {
    LifeType.SHOPPING.name -> s.shoppingList
    LifeType.ERRAND.name -> s.errands
    LifeType.FREE_TIME.name -> s.freeTime
    LifeType.ROUTINE.name -> s.routines
    else -> s.activities
}

@Composable
fun LifeScreen(container: AppContainer, settings: AppSettings) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    val items by container.lifeItemDao.observeAll().collectAsStateWithLifecycle(emptyList())
    var filter by remember { mutableStateOf(0) }
    var showEditor by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<LifeItemEntity?>(null) }

    val types = listOf(LifeType.SHOPPING.name, LifeType.ERRAND.name, LifeType.FREE_TIME.name, LifeType.ROUTINE.name, LifeType.ACTIVITY.name)
    val labels = listOf(s.all) + types.map { lifeTypeLabel(it, s) }
    val filtered = if (filter == 0) items else items.filter { it.type == types[filter - 1] }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(s.lifeManager, "${items.count { !it.done }}/${items.size} ${s.itemCount}") {
            CircleIconButton(Icons.Outlined.Add, { showEditor = true }, size = 40.dp, tint = c.primary)
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            ChoiceChips(labels, filter, { filter = it })
            Spacer(Modifier.height(8.dp))
            InfoBanner(Icons.Outlined.DirectionsRun, s.lifeHint, tint = c.info)
        }
        Spacer(Modifier.height(10.dp))
        if (filtered.isEmpty()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                EmptyCard(Icons.Outlined.ShoppingCart, s.noLifeItems, s.noLifeItemsDesc, s.addLifeItem) { showEditor = true }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PageBottomPadding,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    GlassCard(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        padding = 12.dp,
                        glow = if (item.done) c.success else null
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(26.dp).clip(CircleShape).clickable {
                                    scope.launch { container.life.toggle(item) }
                                },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (item.done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (item.done) c.success else c.textMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (item.done) c.textMuted else c.textPrimary,
                                    textDecoration = if (item.done) TextDecoration.LineThrough else null
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Pill(lifeTypeLabel(item.type, s), c.info)
                                    item.dueAt?.let { Pill(Fmt.date(it, persian, false), c.textMuted) }
                                }
                            }
                            IconAction(Icons.Outlined.Delete, { deleting = item }, c.textMuted)
                        }
                        if (item.note.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(item.note, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        LifeEditorSheet(types, persian, { showEditor = false })
    }
    deleting?.let { item ->
        ConfirmDialog(
            title = s.delete,
            message = item.title,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = { scope.launch { container.life.delete(item) } },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun LifeEditorSheet(types: List<String>, persian: Boolean, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val container = LocalAppContainer.current
    val context = androidx.compose.ui.platform.LocalContext.current

    var title by remember { mutableStateOf("") }
    var typeIndex by remember { mutableStateOf(0) }
    var note by remember { mutableStateOf("") }
    var dueAt by remember { mutableStateOf<Long?>(null) }
    var createTask by remember { mutableStateOf(true) }
    var pickDate by remember { mutableStateOf(false) }

    EditorSheet(s.addLifeItem, onDismiss) {
        NexoraTextField(title, { title = it }, s.lifeItemTitle, isError = title.isBlank())
        Spacer(Modifier.height(12.dp))
        Text(s.lifeItemType, style = MaterialTheme.typography.labelLarge, color = c.textMuted)
        Spacer(Modifier.height(8.dp))
        ChoiceChips(types.map { lifeTypeLabel(it, s) }, typeIndex, { typeIndex = it })
        Spacer(Modifier.height(10.dp))
        NexoraTextField(note, { note = it }, s.notes, singleLine = false, minLines = 2)
        Spacer(Modifier.height(10.dp))
        GlassCard(Modifier.fillMaxWidth(), padding = 12.dp, onClick = { pickDate = true }) {
            Text(s.dueDate, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            Text(
                dueAt?.let { Fmt.date(it, persian) } ?: s.optional,
                style = MaterialTheme.typography.bodyMedium,
                color = if (dueAt == null) c.textMuted else c.textPrimary
            )
        }
        Spacer(Modifier.height(10.dp))
        NexoraSwitchRow(s.lifeToTask, createTask, { createTask = it })
        Spacer(Modifier.height(18.dp))
        FormActions(
            saveLabel = s.save,
            cancelLabel = s.cancel,
            enabled = title.isNotBlank(),
            onSave = {
                scope.launch {
                    container.life.addWithTask(
                        LifeItemEntity(
                            title = title.trim(),
                            type = types[typeIndex],
                            note = note.trim(),
                            dueAt = dueAt,
                        ),
                        createTask
                    )
                    toast(context, s.lifeSaved)
                    onDismiss()
                }
            },
            onCancel = onDismiss
        )
    }

    if (pickDate) {
        DateTimePickerDialog(dueAt ?: Dates.now(), persian, includeTime = true, onDismiss = { pickDate = false }) {
            dueAt = it; pickDate = false
        }
    }
}
