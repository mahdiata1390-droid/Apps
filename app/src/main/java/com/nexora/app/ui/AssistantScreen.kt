package com.nexora.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.ai.ActionKind
import com.nexora.app.ai.AssistantAction
import com.nexora.app.ai.AssistantReply
import com.nexora.app.ai.AssistantSnapshot
import com.nexora.app.ai.CloudAssistant
import com.nexora.app.ai.LocalAssistant
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.AiMessageEntity
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.GlassCard
import com.nexora.app.design.InfoBanner
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.design.floatingGlass
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AssistantScreen(container: AppContainer, settings: AppSettings, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian
    val listState = rememberLazyListState()

    val messages by container.aiMessageDao.observeAll().collectAsStateWithLifecycle(emptyList())
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var actions by remember { mutableStateOf<List<AssistantAction>>(emptyList()) }
    var applied by remember { mutableStateOf(false) }
    var cloudUsed by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    fun send(prompt: String) {
        val text = prompt.trim()
        if (text.isEmpty() || busy || !settings.aiEnabled) return
        input = ""
        errorText = null
        applied = false
        scope.launch {
            busy = true
            container.aiMessageDao.insert(AiMessageEntity(role = "user", content = text))
            val snapshot = loadSnapshot(container)
            val localReply = LocalAssistant(snapshot, persian).answer(text)
            val reply: AssistantReply = if (settings.aiEnabled && settings.aiUseCloud && settings.cloudAiConfigured) {
                val system = cloudSystemPrompt(persian)
                val context = cloudContext(snapshot, persian, settings.aiAllowFinance)
                val prefix = if (persian) "درخواست کاربر" else "User request"
                CloudAssistant(settings).complete(system, "$context\n\n$prefix: $text")
                    .fold(
                        onSuccess = { AssistantReply(text = it, fromCloud = true) },
                        onFailure = {
                            errorText = s.aiError
                            localReply
                        }
                    )
            } else localReply
            actions = reply.actions
            cloudUsed = reply.fromCloud
            container.aiMessageDao.insert(
                AiMessageEntity(role = "assistant", content = reply.text, fromCloud = reply.fromCloud)
            )
            busy = false
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        PageHeader(s.aiTitle, s.aiSubtitle, onBack = onBack) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (settings.aiUseCloud && settings.cloudAiConfigured) c.info.copy(alpha = 0.16f) else c.success.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (settings.aiUseCloud && settings.cloudAiConfigured) Icons.Outlined.Cloud else Icons.Outlined.Memory,
                        contentDescription = null,
                        tint = if (settings.aiUseCloud && settings.cloudAiConfigured) c.info else c.success,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (settings.aiUseCloud && settings.cloudAiConfigured) s.aiCloudMode else s.aiLocalMode,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (settings.aiUseCloud && settings.cloudAiConfigured) c.info else c.success
                    )
                }
            }
            if (messages.isNotEmpty()) {
                Spacer(Modifier.width(6.dp))
                Box {
                    com.nexora.app.design.CircleIconButton(Icons.Outlined.Delete, {
                        scope.launch { container.aiMessageDao.deleteAll() }
                        actions = emptyList()
                    }, size = 34.dp, tint = c.textMuted)
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "banner") {
                InfoBanner(
                    icon = if (settings.aiUseCloud && settings.cloudAiConfigured) Icons.Outlined.Cloud else Icons.Outlined.Info,
                    text = if (settings.aiUseCloud && settings.cloudAiConfigured) s.aiCloudNote else s.aiModeLocalNote,
                    tint = if (settings.aiUseCloud && settings.cloudAiConfigured) c.info else c.success
                )
            }
            if (messages.isEmpty()) {
                item(key = "welcome") {
                    GlassCard(Modifier.fillMaxWidth(), glow = c.primary) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.Psychology, contentDescription = null, tint = c.glow, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(s.aiWelcome, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                        }
                    }
                }
                item(key = "suggestions-title") {
                    Text(s.aiSuggestions, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    Spacer(Modifier.height(4.dp))
                }
                item(key = "suggestions") {
                    val prompts = listOf(
                        s.quickOrganizeDay, s.quickWeeklyPlan, s.quickOverdue, s.quickProductivity,
                        s.quickGoals, s.quickFinances, s.quickSummarize, s.quickNotes
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        prompts.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                row.forEach { prompt ->
                                    Box(Modifier.weight(1f)) {
                                        GlassCard(Modifier.fillMaxWidth(), padding = 10.dp, onClick = { send(prompt) }) {
                                            Text(prompt, style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                                        }
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            items(messages, key = { it.id }) { message ->
                val fromUser = message.role == "user"
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.92f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (fromUser) c.primary.copy(alpha = 0.9f) else c.surface.copy(alpha = 0.85f))
                            .padding(12.dp)
                    ) {
                        Column {
                            if (!fromUser && message.fromCloud) {
                                Pill(s.aiCloudMode, c.info)
                                Spacer(Modifier.height(6.dp))
                            }
                            Text(
                                message.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (fromUser) Color.White else c.textPrimary
                            )
                        }
                    }
                }
            }
            if (busy) {
                item(key = "busy") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = c.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(s.aiThinking, style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                    }
                }
            }
            if (actions.isNotEmpty()) {
                items(actions, key = { "action-${it.id}" }) { action ->
                    GlassCard(Modifier.fillMaxWidth(), glow = c.glow) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = c.glow, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(action.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                Text(action.description, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            com.nexora.app.design.IconTextButton(
                                icon = Icons.Outlined.Check,
                                text = if (applied) s.aiApplied else s.apply,
                                onClick = {
                                    scope.launch {
                                        if (action.kind == ActionKind.ADD_TASKS && !applied) {
                                            container.tasks.addDrafts(action.drafts)
                                            applied = true
                                            actions = emptyList()
                                            container.aiMessageDao.insert(
                                                AiMessageEntity(role = "assistant", content = s.aiApplied)
                                            )
                                        } else if (action.kind == ActionKind.RESCHEDULE_OVERDUE) {
                                            container.tasks.rescheduleOverdueToToday()
                                            applied = true
                                            actions = emptyList()
                                        }
                                    }
                                }
                            )
                            if (action.drafts.isNotEmpty()) {
                                Pill("${action.drafts.size} ${s.tasks}", c.primary)
                            }
                        }
                    }
                }
            }
            if (errorText != null) {
                item(key = "error") { InfoBanner(Icons.Outlined.Info, errorText!!, tint = c.danger) }
            }
            if (cloudUsed) {
                item(key = "generated") {
                    Text(s.aiGenerated, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                }
            }
        }

        if (!settings.aiEnabled) {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                InfoBanner(Icons.Outlined.Info, s.aiEnable + " — " + s.settings, tint = c.warning)
            }
        }
        // Floating glass composer, iOS 26 style. Sits above the system navigation bar.
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .floatingGlass(RoundedCornerShape(26.dp), c.primary, 14.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) {
                NexoraTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = s.aiPlaceholder,
                    singleLine = false,
                    minLines = 1,
                    keyboardType = KeyboardType.Text
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (input.isBlank() || busy) c.surfaceHigh else c.primary),
                contentAlignment = Alignment.Center
            ) {
                com.nexora.app.design.CircleIconButton(
                    icon = Icons.AutoMirrored.Filled.Send,
                    onClick = { if (settings.aiEnabled) send(input) },
                    tint = if (input.isBlank() || busy) c.textMuted else Color.White,
                    size = 48.dp
                )
            }
        }
    }
}

private suspend fun loadSnapshot(container: AppContainer): AssistantSnapshot = AssistantSnapshot(
    tasks = container.taskDao.observeAll().first(),
    events = container.eventDao.observeAll().first(),
    habits = container.habitDao.observeAll().first(),
    habitLogs = container.habitLogDao.observeAll().first(),
    goals = container.goalDao.observeAll().first(),
    transactions = container.transactionDao.observeAll().first(),
    notes = container.noteDao.observeAll().first(),
    projects = container.projectDao.observeAll().first(),
    learning = container.learningItemDao.observeAll().first(),
    studySessions = container.studySessionDao.observeAll().first(),
)

private fun cloudSystemPrompt(persian: Boolean): String = if (persian) {
    "تو دستیار NEXORA هستی. فقط بر اساس داده‌ای که در پیام کاربر آمده پاسخ بده، خلاصه و عملی باش و چیزی از خودت نساز."
} else {
    "You are the NEXORA assistant. Answer only from the data included in the user message, be concise and practical, and never invent items that are not present."
}

/** Builds the minimal context sent to a cloud provider. Notes are excluded unless finance is allowed. */
private fun cloudContext(snapshot: AssistantSnapshot, persian: Boolean, allowFinance: Boolean): String {
    val now = Dates.now()
    val open = snapshot.tasks.filter { !it.completed }
    val sb = StringBuilder()
    sb.appendLine("LOCAL DATA SUMMARY")
    sb.appendLine("date: ${Fmt.date(now, persian)}")
    sb.appendLine("open tasks: ${open.size}")
    open.take(20).forEach { task ->
        sb.appendLine("- ${task.title} [${task.priority}] ${task.dueAt?.let { Fmt.date(it, persian) } ?: "no due date"}")
    }
    sb.appendLine("events upcoming: ${snapshot.events.count { it.endAt >= now }}")
    sb.appendLine("habits: ${snapshot.habits.size}")
    val doneHabits = snapshot.habitLogs.count { it.dateKey == Dates.dayKey(now) }
    sb.appendLine("habit check-ins today: $doneHabits")
    sb.appendLine("active goals: ${snapshot.goals.count { !it.completed }}")
    sb.appendLine("projects: ${snapshot.projects.size}")
    sb.appendLine("learning items: ${snapshot.learning.size}")
    if (allowFinance) {
        val monthStart = Dates.startOfMonth(now)
        val monthEnd = Dates.addMonths(monthStart, 1) - 1
        val income = snapshot.transactions.filter { it.date in monthStart..monthEnd && it.type == "INCOME" }.sumOf { it.amount }
        val expense = snapshot.transactions.filter { it.date in monthStart..monthEnd && it.type == "EXPENSE" }.sumOf { it.amount }
        sb.appendLine("month income: $income, month expense: $expense")
    } else {
        sb.appendLine("financial data: withheld by user privacy setting")
    }
    return sb.toString()
}
