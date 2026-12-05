package com.nexora.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.TrendingUp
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.BarChart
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
import com.nexora.app.domain.Habits
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(container: AppContainer, settings: AppSettings, onNavigate: (String) -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val persian = settings.persian
    val scope = rememberCoroutineScope()

    val tasks by container.taskDao.observeMain().collectAsStateWithLifecycle(emptyList())
    val events by container.eventDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val goals by container.goalDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val milestones by container.goalMilestoneDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val habits by container.habitDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val habitLogs by container.habitLogDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val transactions by container.transactionDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val notes by container.noteDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val projects by container.projectDao.observeAll().collectAsStateWithLifecycle(emptyList())

    val now = Dates.now()
    val hour = Dates.toLocalDateTime(now).hour
    val greeting = when {
        hour < 12 -> s.greetingMorning
        hour < 17 -> s.greetingAfternoon
        hour < 22 -> s.greetingEvening
        else -> s.greetingNight
    }

    val todaysTasks = tasks.filter { it.dueAt != null && Dates.isToday(it.dueAt!!) }
    val doneToday = todaysTasks.count { it.completed }
    val openToday = todaysTasks.filter { !it.completed }
    val overdue = tasks.count { !it.completed && it.dueAt != null && it.dueAt!! < now && !Dates.isToday(it.dueAt!!) }
    val todayEvents = events.filter { Dates.isToday(it.startAt) }.sortedBy { it.startAt }
    val nextEvent = todayEvents.firstOrNull { it.endAt >= now } ?: todayEvents.firstOrNull()
    val activeGoals = goals.filter { !it.completed }
    val habitDoneToday = habits.count { habit -> habitLogs.any { it.habitId == habit.id && it.dateKey == Dates.dayKey(now) } }
    val monthStart = Dates.startOfMonth(now)
    val monthEnd = Dates.addMonths(monthStart, 1) - 1
    val finance = Analytics.financeSummary(transactions, monthStart, monthEnd, settings.currency)
    val weekRatios = (6 downTo 0).map { offset ->
        val day = Dates.addDays(Dates.todayStart(), -offset.toLong())
        tasks.count { it.completed && it.completedAt != null && Dates.isSameDay(it.completedAt!!, day) }.toFloat()
    }
    val weekLabels = (6 downTo 0).map { Fmt.weekdayShort(Dates.addDays(Dates.todayStart(), -it.toLong()), persian) }

    var quickTitle by remember { mutableStateOf("") }
    val moduleRows = allModules(s).chunked(2)

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(greeting, style = MaterialTheme.typography.headlineLarge, color = c.textPrimary)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${Fmt.weekdayShort(now, persian)} · ${Fmt.date(now, persian)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textMuted
                        )
                    }
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = c.glow, modifier = Modifier.size(22.dp))
                    }
                }
            }

            item {
                GlassCard(Modifier.fillMaxWidth(), glow = c.primary) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DonutChart(
                            progress = if (todaysTasks.isEmpty()) 0f else doneToday.toFloat() / todaysTasks.size,
                            size = 104.dp,
                            stroke = 11.dp,
                            centerLabel = "$doneToday/${todaysTasks.size}",
                            centerSub = s.today
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.dailyProgress, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Pill("${openToday.size} ${s.upcoming}", c.info)
                                Spacer(Modifier.width(6.dp))
                                if (overdue > 0) Pill("$overdue ${s.overdue}", c.danger, filled = true)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                if (openToday.isEmpty() && todaysTasks.isNotEmpty()) s.noTasksToday
                                else "${doneToday} ${s.completedOfTotal} ${todaysTasks.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textMuted
                            )
                        }
                    }
                }
            }

            item {
                GlassCard(Modifier.fillMaxWidth(), padding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = c.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f)) {
                            NexoraTextField(
                                value = quickTitle,
                                onValueChange = { quickTitle = it },
                                label = s.quickAddTask,
                                singleLine = true
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            IconTextButton(
                                icon = Icons.Outlined.TaskAlt,
                                text = "",
                                onClick = {
                                    val title = quickTitle.trim()
                                    if (title.isNotEmpty()) {
                                        scope.launch {
                                            container.tasks.addQuick(title, Dates.todayStart() + 12 * 3600_000L)
                                            quickTitle = ""
                                        }
                                    }
                                },
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(s.tasks, Icons.Outlined.TaskAlt, c.primary, Modifier.weight(1f)) { onNavigate(Route.TASKS) }
                    QuickAction(s.calendar, Icons.Outlined.CalendarMonth, c.secondary, Modifier.weight(1f)) { onNavigate(Route.CALENDAR) }
                    QuickAction(s.notesNav, Icons.Outlined.EditNote, c.info, Modifier.weight(1f)) { onNavigate(Route.NOTES) }
                    QuickAction(s.finance, Icons.Outlined.AccountBalanceWallet, c.success, Modifier.weight(1f)) { onNavigate(Route.FINANCE) }
                }
            }

            item { SectionHeader(s.todaysTasks, action = s.viewAll, onAction = { onNavigate(Route.TASKS) }) }
            if (todaysTasks.isEmpty()) {
                item {
                    EmptyCard(Icons.Outlined.TaskAlt, s.noTasksToday, s.emptyTasksDesc, actionLabel = s.addFirstTask) { onNavigate(Route.TASKS) }
                }
            } else {
                items(todaysTasks.take(5), key = { "task-${it.id}" }) { task ->
                    TaskCard(
                        task = task,
                        persian = persian,
                        onToggle = { scope.launch { container.tasks.setCompleted(task, !task.completed) } },
                        onClick = { onNavigate(Route.TASKS) },
                        showDelete = false
                    )
                }
            }

            item { SectionHeader(s.calendar, action = s.viewAll, onAction = { onNavigate(Route.CALENDAR) }) }
            item {
                GlassCard(Modifier.fillMaxWidth(), glow = c.secondary) {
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
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.secondary.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Event, contentDescription = null, tint = c.secondary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nextEvent?.title ?: "", style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    nextEvent?.let { "${Fmt.time(it.startAt, persian)} – ${Fmt.time(it.endAt, persian)}" } ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted
                                )
                            }
                            Pill("${todayEvents.size} ${s.eventsToday}", c.secondary)
                        }
                    }
                }
            }

            item { SectionHeader(s.habits, action = s.viewAll, onAction = { onNavigate(Route.HABITS) }) }
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    if (habits.isEmpty()) {
                        Text(s.noHabitsYet, style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProgressRing(
                                progress = if (habits.isEmpty()) 0f else habitDoneToday.toFloat() / habits.size,
                                size = 54.dp,
                                stroke = 6.dp,
                                color = c.success
                            )
                            Spacer(Modifier.width(14.dp))
                            Text(
                                "$habitDoneToday/${habits.size} ${s.checkIns}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.textPrimary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            habits.take(6).forEach { habit ->
                                val doneTodayHabit = habitLogs.any { it.habitId == habit.id && it.dateKey == Dates.dayKey(now) }
                                Row(
                                    Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (doneTodayHabit) c.success.copy(alpha = 0.18f) else c.surfaceHigh)
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .then(Modifier),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Outlined.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = if (doneTodayHabit) c.success else c.textMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        habit.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (doneTodayHabit) c.success else c.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (activeGoals.isNotEmpty()) {
                item { SectionHeader(s.activeGoals, action = s.viewAll, onAction = { onNavigate(Route.GOALS) }) }
                items(activeGoals.take(3), key = { "goal-${it.id}" }) { goal ->
                    val goalMilestones = milestones.filter { it.goalId == goal.id }
                    val progress = if (goalMilestones.isEmpty()) 0f else goalMilestones.count { it.done }.toFloat() / goalMilestones.size
                    GlassCard(Modifier.fillMaxWidth(), onClick = { onNavigate(Route.goal(goal.id)) }, padding = 13.dp) {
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

            item { SectionHeader(s.financialOverview, action = s.viewAll, onAction = { onNavigate(Route.FINANCE) }) }
            item {
                GlassCard(Modifier.fillMaxWidth(), glow = c.success, onClick = { onNavigate(Route.FINANCE) }) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(s.totalBalance, style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                            Text(
                                Fmt.money(finance.balance, settings.currency, persian),
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (finance.balance >= 0) c.success else c.danger
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(s.totalIncome, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                            Text(Fmt.money(finance.income, settings.currency, persian), style = MaterialTheme.typography.bodyMedium, color = c.success)
                            Text(s.totalExpense, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                            Text(Fmt.money(finance.expense, settings.currency, persian), style = MaterialTheme.typography.bodyMedium, color = c.danger)
                        }
                    }
                }
            }

            item { SectionHeader(s.weeklyStats) }
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    BarChart(values = weekRatios, labels = weekLabels, height = 120.dp)
                }
            }

            item {
                GlassCard(Modifier.fillMaxWidth(), glow = c.glow, onClick = { onNavigate(Route.ASSISTANT) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(c.primary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Psychology, contentDescription = null, tint = c.glow)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.aiTitle, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Text(
                                when {
                                    overdue > 0 -> "${overdue} ${s.overdue} · ${s.quickOrganizeDay}"
                                    openToday.isNotEmpty() -> "${openToday.size} ${s.tasks} · ${s.quickProductivity}"
                                    else -> s.aiWelcome
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = c.primary)
                    }
                }
            }

            item { SectionHeader(s.allModules, action = s.manageAll, onAction = { onNavigate(Route.MORE) }) }
            items(moduleRows) { row ->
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

@Composable
private fun QuickAction(label: String, icon: ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalNexoraColors.current
    GlassCard(modifier = modifier, padding = 10.dp, glow = tint, onClick = onClick) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSecondary, maxLines = 1)
        }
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
    return listOf(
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
