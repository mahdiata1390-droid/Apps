package com.nexora.app.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.ai.*
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.core.VoiceInput
import com.nexora.app.data.db.*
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
    val context = LocalContext.current
    val messages by container.aiMessageDao.observeAll().collectAsStateWithLifecycle(emptyList())
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var actions by remember { mutableStateOf<List<AssistantAction>>(emptyList()) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var listening by remember { mutableStateOf(false) }
    val voice = remember { VoiceInput(context) }
    val cloudMode = settings.aiUseCloud && settings.cloudAiConfigured

    DisposableEffect(Unit) { onDispose { voice.close() } }
    LaunchedEffect(messages.size, busy, actions.size) {
        val extra = (if (busy) 1 else 0) + actions.size
        if (messages.isNotEmpty()) listState.animateScrollToItem((messages.size + extra).coerceAtLeast(1) - 1)
    }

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
                val reply = if (cloudMode) {
                    CloudAssistant(settings).complete(
                        cloudSystemPrompt(settings.persian),
                        "${cloudContext(snapshot, settings.persian, settings.aiAllowFinance)}\n\n$text",
                    ).fold({ AssistantReply(it, fromCloud = true) }, { errorText = s.aiError; localReply })
                } else localReply
                actions = reply.actions
                container.aiMessageDao.insert(AiMessageEntity(role = "assistant", content = reply.text, fromCloud = reply.fromCloud))
            } finally {
                busy = false
            }
        }
    }

    val voiceUnavailable = if (settings.persian) "تشخیص گفتار در دسترس نیست." else "Voice input is unavailable."
    fun startVoice() {
        if (listening) { listening = false; voice.stop(); return }
        scope.launch {
            listening = true
            val ok = voice.start(
                onPartial = { input = it },
                onFinal = { text -> listening = false; if (text.isNotBlank()) input = text },
                onError = { listening = false; errorText = voiceUnavailable },
            )
            if (!ok) listening = false
        }
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startVoice() else errorText = voiceUnavailable
    }
    fun toggleVoice() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startVoice()
        else micPermission.launch(Manifest.permission.RECORD_AUDIO)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        PageHeader(s.aiTitle, s.aiSubtitle, onBack = onBack) {
            Pill(if (cloudMode) s.aiCloudMode else s.aiLocalMode, if (cloudMode) c.info else c.success)
            if (messages.isNotEmpty()) CircleIconButton(icon = Icons.Outlined.Delete, onClick = { scope.launch { container.aiMessageDao.deleteAll() }; actions = emptyList() }, size = 34.dp, tint = c.textMuted)
        }
        LazyColumn(state = listState, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item("command-deck") {
                AssistantCommandDeck(
                    title = if (listening) (if (settings.persian) "دارم گوش می‌دم" else "Listening") else s.aiTitle,
                    subtitle = when {
                        listening -> if (settings.persian) "صحبت کن؛ متن روی کادر پایین ظاهر می‌شود." else "Speak now; the transcript appears below."
                        cloudMode -> s.aiCloudNote
                        else -> s.aiModeLocalNote
                    },
                    listening = listening,
                    cloud = cloudMode,
                )
            }
            if (messages.isEmpty()) {
                item("welcome") {
                    GlassCard(Modifier.fillMaxWidth(), glow = c.primary) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.Psychology, null, tint = c.glow)
                            Spacer(Modifier.width(10.dp))
                            Text(s.aiWelcome, color = c.textSecondary)
                        }
                    }
                }
                item("suggestions") {
                    val prompts = if (settings.simpleMode) listOf(
                        if (settings.persian) "کارهای امروز من چیه؟" else "What is on today?",
                        if (settings.persian) "۳۰ دقیقه پیاده‌روی کردم" else "I walked for 30 minutes",
                        if (settings.persian) "۵۰ هزار تومان درآمد داشتم" else "I earned 50",
                        if (settings.persian) "خلاصه مالی" else "Money summary",
                    ) else listOf(s.quickOrganizeDay, s.quickWeeklyPlan, s.quickOverdue, s.quickProductivity, s.quickGoals, s.quickFinances, s.quickSummarize, s.quickNotes)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        prompts.chunked(2).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { p ->
                                    GlassCard(Modifier.weight(1f), padding = 10.dp, onClick = { send(p) }) {
                                        Text(p, style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            items(messages, key = { it.id }) { message ->
                val user = message.role == "user"
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (user) Arrangement.End else Arrangement.Start) {
                    Box(
                        Modifier
                            .fillMaxWidth(.92f)
                            .clip(RoundedCornerShape(if (user) 22.dp else 24.dp))
                            .background(
                                if (user) Brush.linearGradient(listOf(c.primary, c.primaryDeep))
                                else Brush.linearGradient(listOf(c.surfaceHigh.copy(.92f), c.surface.copy(.86f)))
                            )
                            .padding(13.dp)
                    ) {
                        if (user) Text(message.content, color = Color.White)
                        else TypewriterText(message.content, color = c.textPrimary, enabled = message.id == messages.lastOrNull()?.id)
                    }
                }
            }
            if (busy) item("busy") { GlassCard(padding = 12.dp, glow = c.primary) { Row(verticalAlignment = Alignment.CenterVertically) { TypingIndicator(); Spacer(Modifier.width(10.dp)); Text(s.aiThinking, color = c.textMuted) } } }
            if (listening) item("listening") { InfoBanner(Icons.Outlined.Mic, if (settings.persian) "در حال شنیدن… دوباره روی میکروفون بزنید تا تمام شود." else "Listening… tap the microphone again to finish.", tint = c.glow) }
            itemsIndexed(actions, key = { _, action -> "action-${action.id}" }) { index, action ->
                GlassCard(Modifier.fillMaxWidth().staggeredReveal(index), glow = c.glow) {
                    Text(action.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    Text(action.description, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                    Spacer(Modifier.height(8.dp))
                    IconTextButton(Icons.Outlined.Check, s.apply, onClick = { scope.launch { when (action.kind) { ActionKind.ADD_TASKS -> container.tasks.addDrafts(action.drafts); ActionKind.RESCHEDULE_OVERDUE -> container.tasks.rescheduleOverdueToToday(); ActionKind.ADD_TRANSACTION -> action.transactions.forEach { draft -> container.finance.saveTransaction(TransactionEntity(type = if (draft.income) FinanceType.INCOME.name else FinanceType.EXPENSE.name, amount = draft.amount, currency = settings.currency, category = draft.category, note = draft.note, date = System.currentTimeMillis())) }; ActionKind.ADD_WORKOUT -> action.workouts.forEach { draft -> container.workouts.save(WorkoutEntity(title = draft.title, type = draft.type, minutes = draft.minutes, note = draft.note, date = System.currentTimeMillis())) }; ActionKind.ADD_EVENT -> action.events.forEach { draft -> container.calendar.save(EventEntity(title = draft.title, startAt = draft.startAt, endAt = draft.endAt, reminderMinutes = draft.reminderMinutes)) }; ActionKind.ADD_GOAL -> action.goals.forEach { draft -> container.goals.save(GoalEntity(title = draft.title, targetDate = draft.targetDate, priority = draft.priority, term = draft.term)) } }; actions = emptyList(); container.aiMessageDao.insert(AiMessageEntity(role = "assistant", content = s.aiApplied)) } })
                }
            }
            errorText?.let { item("error") { InfoBanner(Icons.Outlined.Info, it, tint = c.danger) } }
        }
        if (!settings.aiEnabled) Box(Modifier.padding(horizontal = 16.dp)) { InfoBanner(Icons.Outlined.Info, s.aiEnable, tint = c.warning) }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp).floatingGlass(RoundedCornerShape(26.dp), c.primary, 14.dp).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton(icon = if (listening) Icons.Outlined.Stop else Icons.Outlined.Mic, onClick = { toggleVoice() }, size = 44.dp, tint = if (listening) c.danger else c.textSecondary)
            Spacer(Modifier.width(6.dp))
            Box(Modifier.weight(1f)) { NexoraTextField(input, { input = it }, s.aiPlaceholder, singleLine = false, minLines = 1, keyboardType = KeyboardType.Text) }
            Spacer(Modifier.width(8.dp))
            CircleIconButton(icon = Icons.AutoMirrored.Filled.Send, onClick = { send(input) }, size = 48.dp, tint = if (input.isBlank() || busy) c.textMuted else Color.White)
        }
    }
}

private suspend fun loadSnapshot(container: AppContainer) = AssistantSnapshot(container.taskDao.observeAll().first(), container.eventDao.observeAll().first(), container.habitDao.observeAll().first(), container.habitLogDao.observeAll().first(), container.goalDao.observeAll().first(), container.transactionDao.observeAll().first(), container.noteDao.observeAll().first(), container.projectDao.observeAll().first(), container.learningItemDao.observeAll().first(), container.studySessionDao.observeAll().first())
private fun cloudSystemPrompt(persian: Boolean) = if (persian) "فقط بر اساس داده‌های داده‌شده پاسخ بده و چیزی نساز." else "Answer only from supplied data and never invent facts."
private fun cloudContext(snapshot: AssistantSnapshot, persian: Boolean, allowFinance: Boolean): String = buildString { appendLine("date=${Fmt.date(Dates.now(), persian)}"); appendLine("open_tasks=${snapshot.tasks.count { !it.completed }}"); appendLine("events=${snapshot.events.size}"); appendLine("habits=${snapshot.habits.size}"); appendLine(if (allowFinance) "transactions=${snapshot.transactions.size}" else "finance=withheld") }
