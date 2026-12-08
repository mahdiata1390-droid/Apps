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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.BarChart
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.DonutChart
import com.nexora.app.design.GlassCard
import com.nexora.app.design.IconTextButton
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraProgressBar
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.design.ProgressRing
import com.nexora.app.design.SectionHeader
import com.nexora.app.i18n.LocalStrings
import com.nexora.app.domain.Analytics
import kotlinx.coroutines.launch

private val HeroShape = RoundedCornerShape(28.dp)

@Composable
fun DashboardScreen(container: AppContainer, settings: AppSettings, onNavigate: (String) -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val persian = settings.persian
    val simple = settings.simpleMode
    val scope = rememberCoroutineScope()

    val tasks by container.taskDao.observeMain().collectAsStateWithLifecycle(emptyList())
    val events by container.eventDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val goals by container.goalDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val milestones by container.goalMilestoneDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val habits by container.habitDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val habitLogs by container.habitLogDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val transactions by container.transactionDao.observeAll().collectAsStateWithLifecycle(emptyList())

    val now = Dates.now()
    val todayStart = Dates.todayStart()
    val todayKey = Dates.dayKey(now)

    val baseGreeting = remember(s, todayStart) {
        when (Dates.toLocalDateTime(now).hour) {
            in 0..11 -> s.greetingMorning
            in 12..16 -> s.greetingAfternoon
            in 17..21 -> s.greetingEvening
            else -> s.greetingNight
        }
    }
    val greeting = remember(baseGreeting, settings.profileName, persian) {
        val name = settings.profileName.trim()
        if (name.isBlank()) baseGreeting else if (persian) "$baseGreeting، $name" else "$baseGreeting, $name"
    }
    val headerDate = remember(persian, todayStart) { "${Fmt.weekdayShort(now, persian)} · ${Fmt.date(now, persian)}" }

    val todaysTasks = remember(tasks, todayStart) { tasks.filter { it.dueAt != null && Dates.isToday(it.dueAt!!) } }
    val doneToday = remember(todaysTasks) { todaysTasks.count { it.completed } }
    val openToday = remember(todaysTasks) { todaysTasks.filter { !it.completed } }
    val overdue = remember(tasks, todayStart) {
        tasks.count { !it.completed && it.dueAt != null && it.dueAt!! < now && !Dates.isToday(it.dueAt!!) }
    }
    val todayEvents = remember(events, todayStart) { events.filter { Dates.isToday(it.startAt) }.sortedBy { it.startAt } }
    val nextEvent = remember(todayEvents) { todayEvents.firstOrNull { it.endAt >= now } ?: todayEvents.firstOrNull() }
    val activeGoals = remember(goals) { goals.filter { !it.completed } }
    val habitsDoneTodayIds = remember(habitLogs, todayKey) {
        habitLogs.asSequence().filter { it.dateKey == todayKey }.map { it.habitId }.toSet()
    }
    val habitDoneToday = remember(habits, habitsDoneTodayIds) { habits.count { it.id in habitsDoneTodayIds } }
    val finance = remember(transactions, settings.currency, todayStart) {
        val monthStart = Dates.startOfMonth(now)
        Analytics.financeSummary(transactions, monthStart, Dates.addMonths(monthStart, 1) - 1, settings.currency)
    }
    val weekRatios = remember(tasks, todayStart) {
        (6 downTo 0).map { offset ->
            val day = Dates.addDays(todayStart, -offset.toLong())
            tasks.count { it.completed && it.completedAt != null && Dates.isSameDay(it.completedAt!!, day) }.toFloat()
        }
    }
    val weekLabels = remember(persian, todayStart) {
        (6 downTo 0).map { Fmt.weekdayShort(Dates.addDays(todayStart, -it.toLong()), persian) }
    }
    val heroBrush = remember(c) {
        Brush.linearGradient(
            listOf(
                c.primary.copy(alpha = 0.55f),
                c.primaryDeep.copy(alpha = 0.55f),
                c.secondary.copy(alpha = 0.35f),
            )
        )
    }
    val rimBrush = remember(c) {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.40f), c.glow.copy(alpha = 0.25f), Color.White.copy(alpha = 0.06f)))
    }

    var quickTitle by remember { mutableStateOf("") }
    val modules = allModules(s)
    val moduleRows = remember(modules) { modules.chunked(2) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ---------------------------------------------------------------- header
            item(key = "header") {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(c.glow, c.primary, c.primaryDeep)))
                            .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                            .clickable { onNavigate(Route.PROFILE) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            greeting,
                            style = MaterialTheme.typography.titleLarge,
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(headerDate, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 1)
                    }
                    CircleIconButton(Icons.Outlined.Search, onClick = { onNavigate(Route.SEARCH) }, size = 42.dp)
                    Spacer(Modifier.width(8.dp))
                    CircleIconButton(Icons.Outlined.Notifications, onClick = { onNavigate(Route.NOTIFICATIONS) }, size = 42.dp)
                }
            }

            // ---------------------------------------------------------------- hero progress
            item(key = "hero") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(HeroShape)
                        .background(heroBrush)
                        .border(1.dp, rimBrush, HeroShape)
                        .clickable { onNavigate(Route.TASKS) }
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.dailyProgress, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "$doneToday/${todaysTasks.size}",
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (openToday.isEmpty() && todaysTasks.isNotEmpty()) s.noTasksToday
                                else "$doneToday ${s.completedOfTotal} ${todaysTasks.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f),
                                maxLines = 2
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Pill("${openToday.size} ${s.upcoming}", c.info)
                                if (overdue > 0) {
                                    Spacer(Modifier.width(6.dp))
                                    Pill("$overdue ${s.overdue}", c.danger, filled = true)
                                }
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        DonutChart(
                            progress = if (todaysTasks.isEmpty()) 0f else doneToday.toFloat() / todaysTasks.size,
                            size = 108.dp,
                            stroke = 11.dp,
                            centerLabel = "${if (todaysTasks.isEmpty()) 0 else doneToday * 100 / todaysTasks.size}%",
                            centerSub = s.today
                        )
                    }
                }
            }

            // ---------------------------------------------------------------- quick actions
            item(key = "quick-actions") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(s.tasks, Icons.Outlined.TaskAlt, c.primary, Modifier.weight(1f)) { onNavigate(Route.TASKS) }
                    QuickAction(s.calendar, Icons.Outlined.CalendarMonth, c.secondary, Modifier.weight(1f)) { onNavigate(Route.CALENDAR) }
                    QuickAction(s.notesNav, Icons.Outlined.EditNote, c.info, Modifier.weight(1f)) { onNavigate(Route.NOTES) }
                    QuickAction(s.finance, Icons.Outlined.AccountBalanceWallet, c.success, Modifier.weight(1f)) { onNavigate(Route.FINANCE) }
                }
            }

            // ---------------------------------------------------------------- quick add
            item(key = "quick-add") {
                GlassCard(Modifier.fillMaxWidth(), padding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = c.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f)) {
                            NexoraTextField(value = quickTitle, onValueChange = { quickTitle = it }, label = s.quickAddTask, singleLine = true)
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(c.primary, c.primaryDeep))),
                            contentAlignment = Alignment.Center
                        ) {
                            IconTextButton(
                                icon = Icons.Outlined.TaskAlt,
                                text = "",
                                onClick = {
                                    val title = quickTitle.trim()
                                    if (title.isNotEmpty()) {
                                        quickTitle = ""
                                        scope.launch { container.tasks.addQuick(title, todayStart + 12 * 3600_000L) }
                                    }
                                },
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // ---------------------------------------------------------------- AI briefing
            item(key = "ai-card") {
                GlassCard(Modifier.fillMaxWidth(), glow = c.glow, onClick = { onNavigate(Route.ASSISTANT) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Brush.radialGradient(listOf(c.glow.copy(alpha = 0.7f), c.primary.copy(alpha = 0.35f)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Psychology, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.aiTitle, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Text(
                                when {
                                    overdue > 0 -> "$overdue ${s.overdue} · ${s.quickOrganizeDay}"
                                    openToday.isNotEmpty() -> "${openToday.size} ${s.tasks} · ${s.quickProductivity}"
                                    else -> s.aiWelcome
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = c.glow)
                    }
                }
            }

            // ---------------------------------------------------------------- tasks
            item(key = "tasks-header") { SectionHeader(s.todaysTasks, action = s.viewAll, onAction = { onNavigate(Route.TASKS) }) }
            if (todaysTasks.isEmpty()) {
                item(key = "tasks-empty") {
                    EmptyCard(Icons.Outlined.TaskAlt, s.noTasksToday, s.emptyTasksDesc, actionLabel = s.addFirstTask) { onNavigate(Route.TASKS) }
                }
            } else {
                items(todaysTasks.take(if (simple) 3 else 5), key = { "task-${it.id}" }) { task ->
                    TaskCard(
                        task = task,
                        persian = persian,
                        onToggle = { scope.launch { container.tasks.setCompleted(task, !task.completed) } },
                        onClick = { onNavigate(Route.TASKS) },
                        showDelete = false
                    )
                }
            }

            // ---------------------------------------------------------------- calendar
            item(key = "calendar-header") { SectionHeader(s.calendar, action = s.viewAll, onAction = { onNavigate(Route.CALENDAR) }) }
            item(key = "calendar-card") {
                GlassCard(Modifier.fillMaxWidth(), glow = c.secondary, onClick = { onNavigate(Route.CALENDAR) }) {
                    if (todayEvents.isEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Event, contentDescription = null, tint = c.textMuted)
                            Spacer(Modifier.width(10.dp))
                            Text(s.noEventsToday, style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .width(4.dp)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.verticalGradient(listOf(c.info, c.secondary)))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nextEvent?.title ?: "", style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    nextEvent?.let { "${Fmt.time(it.startAt, persian)} – ${Fmt.time(it.endAt, persian)}" } ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted
                                )
                            }
                            Pill("${todayEvents.size} ${s.eventsToday}", c.info)
                        }
                    }
                }
            }

            // ---------------------------------------------------------------- habits
            item(key = "habits-header") { SectionHeader(s.habits, action = s.viewAll, onAction = { onNavigate(Route.HABITS) }) }
            item(key = "habits-card") {
                GlassCard(Modifier.fillMaxWidth(), glow = c.success) {
                    if (habits.isEmpty()) {
                        Text(s.noHabitsYet, style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProgressRing(progress = habitDoneToday.toFloat() / habits.size, size = 54.dp, stroke = 6.dp, color = c.success)
                            Spacer(Modifier.width(14.dp))
                            Text("$habitDoneToday/${habits.size} ${s.checkIns}", style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            habits.take(6).forEach { habit ->
                                val doneTodayHabit = habit.id in habitsDoneTodayIds
                                Row(
                                    Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (doneTodayHabit) c.success.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, if (doneTodayHabit) c.success.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.10f), RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = if (doneTodayHabit) c.success else c.textMuted, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(habit.name, style = MaterialTheme.typography.labelMedium, color = if (doneTodayHabit) c.success else c.textSecondary, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // ---------------------------------------------------------------- goals (advanced only)
            if (!simple && activeGoals.isNotEmpty()) {
                item(key = "goals-header") { SectionHeader(s.activeGoals, action = s.viewAll, onAction = { onNavigate(Route.GOALS) }) }
                items(activeGoals.take(3), key = { "goal-${it.id}" }) { goal ->
                    val progress = remember(milestones, goal.id) {
                        val own = milestones.filter { it.goalId == goal.id }
                        if (own.isEmpty()) 0f else own.count { it.done }.toFloat() / own.size
                    }
                    GlassCard(Modifier.fillMaxWidth(), glow = c.warning, onClick = { onNavigate(Route.goal(goal.id)) }, padding = 13.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Flag, contentDescription = null, tint = c.warning, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(goal.title, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                        }
                        Spacer(Modifier.height(8.dp))
                        NexoraProgressBar(progress, color = c.warning)
                        goal.targetDate?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "${Fmt.date(it, persian, includeYear = false)} · ${Dates.daysBetween(now, it)} ${s.daysLeftShort}",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted
                            )
                        }
                    }
                }
            }

            // ---------------------------------------------------------------- finance
            item(key = "finance-header") { SectionHeader(s.financialOverview, action = s.viewAll, onAction = { onNavigate(Route.FINANCE) }) }
            item(key = "finance-card") {
                GlassCard(Modifier.fillMaxWidth(), glow = c.success, onClick = { onNavigate(Route.FINANCE) }) {
                    Text(s.totalBalance, style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                    Text(
                        Fmt.money(finance.balance, settings.currency, persian),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (finance.balance >= 0) c.textPrimary else c.danger
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MoneyChip(s.totalIncome, Fmt.money(finance.income, settings.currency, persian), c.success, Modifier.weight(1f))
                        MoneyChip(s.totalExpense, Fmt.money(finance.expense, settings.currency, persian), c.danger, Modifier.weight(1f))
                    }
                }
            }

            // ---------------------------------------------------------------- advanced only: week chart and modules
            if (!simple) {
                item(key = "week-header") { SectionHeader(s.weeklyStats) }
                item(key = "week-chart") {
                    GlassCard(Modifier.fillMaxWidth()) { BarChart(values = weekRatios, labels = weekLabels, height = 120.dp) }
                }

                item(key = "modules-header") { SectionHeader(s.allModules, action = s.manageAll, onAction = { onNavigate(Route.MORE) }) }
                items(moduleRows, key = { row -> "modules-${row.first().route}" }) { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { module ->
                            ModuleCard(
                                icon = module.icon,
                                title = module.title,
                                subtitle = module.subtitle,
                                tint = module.tint,
                                onClick = { onNavigate(module.route) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalNexoraColors.current
    GlassCard(modifier = modifier, padding = 10.dp, glow = tint, onClick = onClick, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(tint.copy(alpha = 0.45f), tint.copy(alpha = 0.10f))))
                    .border(1.dp, tint.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MoneyChip(label: String, value: String, tint: Color, modifier: Modifier) {
    val c = LocalNexoraColors.current
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(tint.copy(alpha = 0.10f))
            .border(1.dp, tint.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleSmall, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

data class ModuleEntry(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val route: String,
)

@Composable
fun allModules(s: com.nexora.app.i18n.AppStrings): List<ModuleEntry> {
    val c = LocalNexoraColors.current
    return remember(s, c) {
        listOf(
            ModuleEntry(s.tasks, s.emptyTasksDesc, Icons.Outlined.TaskAlt, c.primary, Route.TASKS),
            ModuleEntry(s.calendar, s.calendarPreview, Icons.Outlined.CalendarMonth, c.secondary, Route.CALENDAR),
            ModuleEntry(s.assistant, s.aiSubtitle, Icons.Outlined.Psychology, c.glow, Route.ASSISTANT),
            ModuleEntry(s.goals, s.activeGoals, Icons.Outlined.Flag, c.warning, Route.GOALS),
            ModuleEntry(s.habits, s.habitProgress, Icons.Outlined.LocalFireDepartment, c.success, Route.HABITS),
            ModuleEntry(s.finance, s.financialOverview, Icons.Outlined.AccountBalanceWallet, c.success, Route.FINANCE),
            ModuleEntry(s.notesNav, s.emptyNotesDesc, Icons.Outlined.EditNote, c.info, Route.NOTES),
            ModuleEntry(s.journalNav, s.emptyJournalDesc, Icons.Outlined.MenuBook, c.secondary, Route.JOURNAL),
            ModuleEntry(s.projectsNav, s.noProjectsDesc, Icons.Outlined.FolderOpen, c.primary, Route.PROJECTS),
            ModuleEntry(s.learningNav, s.noLearningDesc, Icons.Outlined.MenuBook, c.info, Route.LEARNING),
            ModuleEntry(s.life, s.lifeHint, Icons.Outlined.ShoppingCart, c.warning, Route.LIFE),
            ModuleEntry(s.analyticsNav, s.taskCompletionRate, Icons.Outlined.Analytics, c.glow, Route.ANALYTICS),
            ModuleEntry(s.notifications, s.notificationsCenter, Icons.Outlined.Notifications, c.danger, Route.NOTIFICATIONS),
            ModuleEntry(s.settings, s.aboutDesc, Icons.Outlined.Settings, c.textSecondary, Route.SETTINGS),
        )
    }
}
