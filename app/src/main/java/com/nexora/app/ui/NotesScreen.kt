package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PushPin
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.NoteEntity
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.ChoiceChips
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.ConfirmDialog
import com.nexora.app.design.GlassCard
import com.nexora.app.design.IconAction
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.design.SearchField
import com.nexora.app.design.SegmentedControl
import com.nexora.app.design.NexoraButton
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun NotesScreen(container: AppContainer, settings: AppSettings, onOpenNote: (Long) -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    val notes by container.noteDao.observeAll().collectAsStateWithLifecycle(emptyList())
    var query by remember { mutableStateOf("") }

    val filtered = notes.filter { it.title.contains(query, true) || it.content.contains(query, true) || it.tags.contains(query, true) }
    val pinned = filtered.filter { it.isPinned }
    val others = filtered.filterNot { it.isPinned }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(s.notesNav, "${notes.size} ${s.entries}") {
            CircleIconButton(Icons.Outlined.Add, { onOpenNote(-1L) }, size = 40.dp, tint = c.primary)
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            SearchField(query, { query = it }, s.search)
        }
        Spacer(Modifier.height(10.dp))
        if (filtered.isEmpty()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                EmptyCard(Icons.Outlined.EditNote, s.emptyNotes, s.emptyNotesDesc, s.newNote) { onOpenNote(-1L) }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PageBottomPadding,
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (pinned.isNotEmpty()) {
                    item { Text(s.pinnedNotes, style = MaterialTheme.typography.titleSmall, color = c.textMuted, modifier = Modifier.padding(horizontal = 16.dp)) }
                    items(pinned, key = { "pin-${it.id}" }) { note ->
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            NoteCard(note, persian, onClick = { onOpenNote(note.id) }, onFavorite = {
                                scope.launch { container.notes.toggleFavorite(note) }
                            })
                        }
                    }
                }
                if (others.isNotEmpty()) {
                    item { Text(s.allNotes, style = MaterialTheme.typography.titleSmall, color = c.textMuted, modifier = Modifier.padding(horizontal = 16.dp)) }
                    items(others, key = { it.id }) { note ->
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            NoteCard(note, persian, onClick = { onOpenNote(note.id) }, onFavorite = {
                                scope.launch { container.notes.toggleFavorite(note) }
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteCard(note: NoteEntity, persian: Boolean, onClick: () -> Unit, onFavorite: () -> Unit) {
    val c = LocalNexoraColors.current
    val s = LocalStrings.current
    GlassCard(Modifier.fillMaxWidth(), glow = if (note.isFavorite) c.warning else null, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.isPinned) {
                        Icon(Icons.Outlined.PushPin, contentDescription = null, tint = c.primary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        note.title.ifBlank { note.content.take(40) },
                        style = MaterialTheme.typography.titleSmall,
                        color = c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (note.content.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        note.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (note.category.isNotBlank()) Pill(note.category, c.info)
                    Text(Fmt.relative(note.updatedAt, persian), style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                }
            }
            IconAction(
                icon = if (note.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                onClick = onFavorite,
                tint = if (note.isFavorite) c.warning else c.textMuted
            )
        }
    }
}

@Composable
fun JournalScreen(container: AppContainer, settings: AppSettings, onOpenEntry: (Long) -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val persian = settings.persian
    val entries by container.noteDao.observeByJournal(true).collectAsStateWithLifecycle(emptyList())
    val todayEntry = entries.firstOrNull { it.dateKey == Dates.dayKey(Dates.now()) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(s.journalNav, "${entries.size} ${s.entries}") {
            CircleIconButton(Icons.Outlined.Add, { onOpenEntry(-1L) }, size = 40.dp, tint = c.primary)
        }
        if (entries.isEmpty()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                EmptyCard(Icons.Outlined.MenuBook, s.emptyJournal, s.emptyJournalDesc, s.newJournalEntry) { onOpenEntry(-1L) }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PageBottomPadding,
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (todayEntry == null) {
                    item {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            NexoraButton(s.newJournalEntry, { onOpenEntry(-1L) }, Modifier.fillMaxWidth(), icon = Icons.Outlined.Add)
                        }
                    }
                }
                items(entries, key = { it.id }) { entry ->
                    GlassCard(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        onClick = { onOpenEntry(entry.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    entry.title.ifBlank { Fmt.date(entry.createdAt, persian) },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.textPrimary
                                )
                                Text(Fmt.date(entry.createdAt, persian), style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                            }
                            if (entry.mood.isNotBlank()) Pill(moodLabel(entry.mood, s), c.glow)
                        }
                        if (entry.content.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                entry.content,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun moodLabel(mood: String, s: com.nexora.app.i18n.AppStrings): String = when (mood) {
    "GREAT" -> s.moodGreat
    "GOOD" -> s.moodGood
    "LOW" -> s.moodLow
    "BAD" -> s.moodBad
    else -> s.moodNeutral
}

@Composable
fun NoteEditorScreen(
    container: AppContainer,
    settings: AppSettings,
    noteId: Long,
    journal: Boolean,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val persian = settings.persian

    val existing by container.notes.note(if (noteId > 0) noteId else -1L).collectAsStateWithLifecycle(initialValue = null)
    var title by remember(noteId) { mutableStateOf("") }
    var content by remember(noteId) { mutableStateOf("") }
    var category by remember(noteId) { mutableStateOf("") }
    var tags by remember(noteId) { mutableStateOf("") }
    var mood by remember(noteId) { mutableStateOf(if (journal) "GOOD" else "") }
    var favorite by remember(noteId) { mutableStateOf(false) }
    var pinned by remember(noteId) { mutableStateOf(false) }
    var loaded by remember(noteId) { mutableStateOf(noteId <= 0) }
    var confirmDelete by remember { mutableStateOf(false) }
    var dirty by remember(noteId) { mutableStateOf(false) }

    LaunchedEffect(existing) {
        val note = existing
        if (!loaded && note != null && note.id == noteId) {
            title = note.title
            content = note.content
            category = note.category
            tags = note.tags
            mood = note.mood
            favorite = note.isFavorite
            pinned = note.isPinned
            loaded = true
        }
    }

    fun persist(keepOpen: Boolean) {
        if (title.isBlank() && content.isBlank()) {
            onBack()
            return
        }
        val base = existing ?: NoteEntity(title = "", isJournal = journal)
        scope.launch {
            container.notes.save(
                base.copy(
                    title = title.trim(),
                    content = content,
                    category = category.trim(),
                    tags = tags.trim(),
                    isJournal = journal,
                    isFavorite = favorite,
                    isPinned = pinned,
                    mood = mood,
                )
            )
            toast(context, s.noteSaved)
            dirty = false
            if (!keepOpen) onBack()
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        PageHeader(
            if (journal) s.journalEntry else if (noteId > 0) s.editNote else s.newNote,
            if (journal) Fmt.date(Dates.now(), persian) else null,
            onBack = {
                if (dirty) persist(false) else onBack()
            }
        ) {
            CircleIconButton(
                if (favorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                { favorite = !favorite; dirty = true },
                size = 36.dp,
                tint = if (favorite) c.warning else c.textMuted
            )
            Spacer(Modifier.width(6.dp))
            CircleIconButton(
                Icons.Outlined.PushPin,
                { pinned = !pinned; dirty = true },
                size = 36.dp,
                tint = if (pinned) c.primary else c.textMuted
            )
            if (noteId > 0) {
                Spacer(Modifier.width(6.dp))
                CircleIconButton(Icons.Outlined.Delete, { confirmDelete = true }, size = 36.dp, tint = c.danger)
            }
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                NexoraTextField(title, { title = it; dirty = true }, s.noteTitle, singleLine = true)
            }
            if (journal) {
                item {
                    Text(s.mood, style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                    Spacer(Modifier.height(6.dp))
                    val moods = listOf("GREAT", "GOOD", "NEUTRAL", "LOW", "BAD")
                    val labels = listOf(s.moodGreat, s.moodGood, s.moodNeutral, s.moodLow, s.moodBad)
                    ChoiceChips(labels, moods.indexOf(mood).coerceAtLeast(0), { mood = moods[it]; dirty = true })
                }
            }
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(c.surface.copy(alpha = 0.4f))
                        .padding(12.dp)
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = content,
                        onValueChange = { content = it; dirty = true },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.textPrimary),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(c.primary),
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        decorationBox = { inner ->
                            if (content.isEmpty()) {
                                Text(s.noteBody, style = MaterialTheme.typography.bodyLarge, color = c.textMuted)
                            }
                            inner()
                        }
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f)) {
                        NexoraTextField(category, { category = it; dirty = true }, s.category)
                    }
                    Box(Modifier.weight(1f)) {
                        NexoraTextField(tags, { tags = it; dirty = true }, s.tags)
                    }
                }
            }
            item {
                Text(
                    "${content.trim().split(" ").count { it.isNotBlank() }} ${s.itemCount} · ${content.length}",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    com.nexora.app.design.GhostButton(s.cancel, onBack, Modifier.weight(1f))
                    NexoraButton(
                        s.save,
                        { persist(false) },
                        Modifier.weight(1f),
                        enabled = title.isNotBlank() || content.isNotBlank()
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = s.deleteNote,
            message = s.deleteNoteMessage,
            confirmLabel = s.delete,
            dismissLabel = s.cancel,
            onConfirm = {
                scope.launch {
                    container.notes.delete(noteId)
                    onBack()
                }
            },
            onDismiss = { confirmDelete = false }
        )
    }
}
