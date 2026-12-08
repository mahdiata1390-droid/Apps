package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.ai.*
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.AiMessageEntity
import com.nexora.app.data.db.FinanceType
import com.nexora.app.data.db.TransactionEntity
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.*
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AssistantScreen(container: AppContainer, settings: AppSettings, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val messages by container.aiMessageDao.observeAll().collectAsStateWithLifecycle(emptyList())
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var actions by remember { mutableStateOf<List<AssistantAction>>(emptyList()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(messages.size) { if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1) }

    fun send(prompt: String) {
        val text = prompt.trim()
        if (text.isEmpty() || busy || !settings.aiEnabled) return
        input = ""
        errorText = null
        scope.launch {
            busy = true
            try {
                container.aiMessageDao.insert(AiMessageEntity(role = "user", content = text))
                val snapshot = loadSnapshot(container)
                val localReply = LocalAssistant(snapshot, settings.persian, settings.simpleMode, settings.profileName).answer(text)
                val reply = if (settings.aiUseCloud && settings.cloudAiConfigured) {
                    CloudAssistant(settings).complete(cloudSystemPrompt(settings.persian), "${cloudContext(snapshot, settings.persian, settings.aiAllowFinance)}\n\n$text").fold({ AssistantReply(it, fromCloud = true) }, { errorText = s.aiError; localReply })
                } else localReply
                actions = reply.actions
                container.aiMessageDao.insert(AiMessageEntity(role = "assistant", content = reply.text, fromCloud = reply.fromCloud))
            } finally { busy = false }
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        PageHeader(s.aiTitle, s.aiSubtitle, onBack = onBack) {
            Pill(if (settings.aiUseCloud && settings.cloudAiConfigured) s.aiCloudMode else s.aiLocalMode, if (settings.aiUseCloud && settings.cloudAiConfigured) c.info else c.success)
            if (messages.isNotEmpty()) CircleIconButton(
                icon = Icons.Outlined.Delete,
                onClick = { scope.launch { container.aiMessageDao.deleteAll() }; actions = emptyList() },
                size = 34.dp,
                tint = c.textMuted,
            )
        }
        LazyColumn(state = listState, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item("banner") { InfoBanner(if (settings.aiUseCloud && settings.cloudAiConfigured) Icons.Outlined.Cloud else Icons.Outlined.Info, if (settings.aiUseCloud && settings.cloudAiConfigured) s.aiCloudNote else s.aiModeLocalNote, tint = if (settings.aiUseCloud && settings.cloudAiConfigured) c.info else c.success) }
            if (messages.isEmpty()) {
                item("welcome") { GlassCard(Modifier.fillMaxWidth(), glow = c.primary) { Row(verticalAlignment = Alignment.Top) { Icon(Icons.Outlined.Psychology, null, tint = c.glow); Spacer(Modifier.width(10.dp)); Text(s.aiWelcome, color = c.textSecondary) } } }
                item("suggestions") {
                    val prompts = if (settings.simpleMode) listOf(if (settings.persian) "کارهای امروز من چیه؟" else "What is on today?", if (settings.persian) "۵۰ هزار تومان درآمد داشتم" else "I earned 50", if (settings.persian) "کارهای عقب‌افتاده" else "Overdue tasks", if (settings.persian) "خلاصه مالی" else "Money summary") else listOf(s.quickOrganizeDay, s.quickWeeklyPlan, s.quickOverdue, s.quickProductivity, s.quickGoals, s.quickFinances, s.quickSummarize, s.quickNotes)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { prompts.chunked(2).forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { row.forEach { p -> GlassCard(Modifier.weight(1f), padding = 10.dp, onClick = { send(p) }) { Text(p, style = MaterialTheme.typography.labelMedium, color = c.textSecondary) } }; if (row.size == 1) Spacer(Modifier.weight(1f)) } } }
                }
            }
            items(messages, key = { it.id }) { message ->
                val user = message.role == "user"
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (user) Arrangement.End else Arrangement.Start) { Box(Modifier.fillMaxWidth(.92f).clip(RoundedCornerShape(18.dp)).background(if (user) c.primary.copy(.9f) else c.surface.copy(.85f)).padding(12.dp)) { Text(message.content, color = if (user) Color.White else c.textPrimary) } }
            }
            if (busy) item("busy") { Row(verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = c.primary); Spacer(Modifier.width(8.dp)); Text(s.aiThinking, color = c.textMuted) } }
            items(actions, key = { "action-${it.id}" }) { action ->
                GlassCard(Modifier.fillMaxWidth(), glow = c.glow) {
                    Text(action.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    Text(action.description, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                    Spacer(Modifier.height(8.dp))
                    IconTextButton(Icons.Outlined.Check, s.apply, onClick = {
                        scope.launch {
                            when (action.kind) {
                                ActionKind.ADD_TASKS -> container.tasks.addDrafts(action.drafts)
                                ActionKind.RESCHEDULE_OVERDUE -> container.tasks.rescheduleOverdueToToday()
                                ActionKind.ADD_TRANSACTION -> action.transactions.forEach { draft ->
                                    container.finance.saveTransaction(TransactionEntity(type = if (draft.income) FinanceType.INCOME.name else FinanceType.EXPENSE.name, amount = draft.amount, currency = settings.currency, category = draft.category, note = draft.note, date = System.currentTimeMillis()))
                                }
                            }
                            actions = emptyList()
                            container.aiMessageDao.insert(AiMessageEntity(role = "assistant", content = s.aiApplied))
                        }
                    })
                }
            }
            errorText?.let { item("error") { InfoBanner(Icons.Outlined.Info, it, tint = c.danger) } }
        }
        if (!settings.aiEnabled) Box(Modifier.padding(horizontal = 16.dp)) { InfoBanner(Icons.Outlined.Info, s.aiEnable, tint = c.warning) }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp).floatingGlass(RoundedCornerShape(26.dp), c.primary, 14.dp).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { NexoraTextField(input, { input = it }, s.aiPlaceholder, singleLine = false, minLines = 1, keyboardType = KeyboardType.Text) }
            Spacer(Modifier.width(8.dp))
            CircleIconButton(
                icon = Icons.AutoMirrored.Filled.Send,
                onClick = { send(input) },
                size = 48.dp,
                tint = if (input.isBlank() || busy) c.textMuted else Color.White,
            )
        }
    }
}

private suspend fun loadSnapshot(container: AppContainer) = AssistantSnapshot(container.taskDao.observeAll().first(), container.eventDao.observeAll().first(), container.habitDao.observeAll().first(), container.habitLogDao.observeAll().first(), container.goalDao.observeAll().first(), container.transactionDao.observeAll().first(), container.noteDao.observeAll().first(), container.projectDao.observeAll().first(), container.learningItemDao.observeAll().first(), container.studySessionDao.observeAll().first())
private fun cloudSystemPrompt(persian: Boolean) = if (persian) "فقط بر اساس داده‌های داده‌شده پاسخ بده و چیزی نساز." else "Answer only from supplied data and never invent facts."
private fun cloudContext(snapshot: AssistantSnapshot, persian: Boolean, allowFinance: Boolean): String = buildString { appendLine("date=${Fmt.date(Dates.now(), persian)}"); appendLine("open_tasks=${snapshot.tasks.count { !it.completed }}"); appendLine("events=${snapshot.events.size}"); appendLine("habits=${snapshot.habits.size}"); appendLine(if (allowFinance) "transactions=${snapshot.transactions.size}" else "finance=withheld") }
