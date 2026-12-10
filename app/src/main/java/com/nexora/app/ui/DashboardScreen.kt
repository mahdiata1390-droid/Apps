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
import androidx.compose.material.icons.outlined.DirectionsRun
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
import com.nexora.app.design.ActivityRingsCard
import com.nexora.app.design.BarChart
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.FinanceBankCard
import com.nexora.app.design.FocusTodayCard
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
    val workouts by container.workoutDao.observeAll().collectAsStateWithLifecycle(emptyList())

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
    val focusTask = remember(openToday) { openToday.firstOrNull()?.title }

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
    val bankBalance = remember(finance, settings.currency, persian) {
        Fmt.money(finance.balance, settings.currency, persian)
    }
    val bankIncome = remember(finance, settings.currency, persian) {
        Fmt.money(finance.income, settings.currency, persian)
    }
    val bankExpense = remember(finance, settings.currency, persian) {
        Fmt.money(finance.expense, settings.currency, persian)
    }

    val weekStart = remember(todayStart) { Dates.addDays(todayStart, -6) }
    val weekWorkouts = remember(workouts, weekStart) { workouts.filter { it.date >= weekStart } }
    val weekMinutes = remember(weekWorkouts) { weekWorkouts.sumOf { it.minutes } }
    val weekCalories = remember(weekWorkouts) { weekWorkouts.sumOf { it.calories } }

    val weekRatios = remember(tasks, todayStart) {
        (6 downTo 0).map { offset ->
            val day = Dates.addDays(todayStart, -offset.toLong())
            tasks.count { it.completed && it.completedAt != null && Dates.isSameDay(it.completedAt!!, day) }.toFloat()
        }
    }
    val weekLabels = remember(persian, todayStart) {
        (6 downTo 0).map { Fmt.weekdayShort(Dates.addDays(todayStart, -it.toLong()), persian) }
    }

    val aiInsight = remember(overdue, openToday, habitDoneToday, habits, finance) {
        when {
            overdue > 0 -> "$overdue کار عقب‌افتاده داری"
            openToday.isNotEmpty() -> "${openToday.size} کار برای امروز باقی مانده"
            habits.isNotEmpty() && habitDoneToday < habits.size -> "${habits.size - habitDoneToday} عادت امروز هنوز انجام نشده"
            finance.balance < 0 -> "موجودی منفی است، هزینه‌ها را بررسی کن"
            else -> if (persian) "روز خوبی داری ، به برنامه‌ات پایبند بمان" else "Great day ahead, keep it up!"
        }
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
            // header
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

            // focus today card (replaces generic hero)
            item(key = "focus") {
                FocusTodayCard(
                    title = if (persian) "تمرکز امروز" else "Today's focus",
                    focusTask = focusTask,
                    completed = doneToday,
                    total = todaysTasks.size,
                    overdue = overdue,
                    onClick = { onNavigate(Route.TASKS) },
                    completedLabel = if (persian) "انجام‌شده" else "Done",
                    remainingLabel = if (persian) "باقی‌مانده" else "Left",
                    overdueLabel = if (persian) "عقب‌افتاده" else "Late",
                    emptyMessage = if (persian) "روز خلوتی پیش رو داری" else "A free day ahead!",
                    finishedMessage = if (persian) "همه کارها انجام شدند🎉" else "All done today! 🎉",
                )
            }

            // quick actions
            item(key = "quick-actions") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(if (persian) "وظایف" else "Tasks", Icons.Outlined.TaskAlt, c.primary, Modifier.weight(1f)) { onNavigate(Route.TASKS) }
                    QuickAction(if (persian) "تقویم" else "Calendar", Icons.Outlined.CalendarMonth, c.secondary, Modifier.weight(1f)) { onNavigate(Route.CALENDAR) }
                    QuickAction(if (persian) "ورزش" else "Fitness", Icons.Outlined.DirectionsRun, c.info, Modifier.weight(1f)) { onNavigate(Route.FITNESS) }
                    QuickAction(if (persian) "مالی" else "Finance", Icons.Outlined.AccountBalanceWallet, c.success, Modifier.weight(1f)) { onNavigate(Route.FINANCE) }
                }
            }

            // AI insight card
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
                            Text(
                                if (persian) "دستیار هوشمند" else "AI Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.textPrimary
                            )
                            Text(
                                aiInsight,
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

            // quick add
            item(key = "quick-add") {
                GlassCard(Modifier.fillMaxWidth(), padding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = c.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f)) {
                            NexoraTextField(
                                value = quickTitle,
                                onValueChange = { quickTitle = it },
                                label = if (persian) "افزودن کار سریع" else "Quick add task",
                                singleLine = true
                            )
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

            // today tasks
            item(key = "tasks-header") { SectionHeader(if (persian) "کارهای امروز" else "Today's tasks", action = if (persian) "همه" else "All", onAction = { onNavigate(Route.TASKS) }) }
            if (todaysTasks.isEmpty()) {
                item(key = "tasks-empty") {
                    EmptyCard(
                        icon = Icons.Outlined.TaskAlt,
                        title = if (persian) "کاری برای امروز نداری" else "No tasks today",
                        message = if (persian) "یک کار اضافه کن" else "Add your first task",
                        actionLabel = if (persian) "افزودن" else "Add"
                    ) { onNavigate(Route.TASKS) }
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

            // calendar
            item(key = "calendar-header") { SectionHeader(if (persian) "تقویم" else "Calendar", action = if (persian) "همه" else "All", onAction = { onNavigate(Route.CALENDAR) }) }
            item(key = "calendar-card") {
                GlassCard(Modifier.fillMaxWidth(), glow = c.secondary, onClick = { onNavigate(Route.CALENDAR) }) {
                    if (todayEvents.isEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Event, contentDescription = null, tint = c.textMuted)
                            Spacer(Modifier.width(10.dp))
                            Text(if (persian) "رویدادی برای امروز نداری" else "No events today", style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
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
                            Pill("${todayEvents.size}", c.info)
                        }
                    }
                }
            }

            // habits
            item(key = "habits-header") { SectionHeader(if (persian) "عادت‌ها" else "Habits", action = if (persian) "همه" else "All", onAction = { onNavigate(Route.HABITS) }) }
            item(key = "habits-card") {
                GlassCard(Modifier.fillMaxWidth(), glow = c.success) {
                    if (habits.isEmpty()) {
                        Text(if (persian) "هنوز عادتی نداری" else "No habits yet", style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProgressRing(progress = if (habits.isEmpty()) 0f else habitDoneToday.toFloat() / habits.size, size = 54.dp, stroke = 6.dp, color = c.success)
                            Spacer(Modifier.width(14.dp))
                            Text("$habitDoneToday/${habits.size} ${if (persian) "چک‌این" else "check-ins"}", style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                        }
                    }
                }
            }

            // finance bank card
            item(key = "finance-header") { SectionHeader(if (persian) "مالی" else "Finance", action = if (persian) "جزییات" else "Details", onAction = { onNavigate(Route.FINANCE) }) }
            item(key = "finance-card") {
                Box(Modifier.clickable { onNavigate(Route.FINANCE) }) {
                    FinanceBankCard(
                        balance = bankBalance,
                        income = bankIncome,
                        expense = bankExpense,
                        persian = persian,
                    )
                }
            }

            // fitness activity rings (advanced only)
            if (!simple) {
                item(key = "fitness-header") { SectionHeader(if (persian) "ورزش" else "Fitness", action = if (persian) "جزییات" else "Details", onAction = { onNavigate(Route.FITNESS) }) }
                item(key = "fitness-rings") {
                    Box(Modifier.clickable { onNavigate(Route.FITNESS) }) {
                        ActivityRingsCard(
                            minutes = weekMinutes,
                            calories = weekCalories,
                            sessions = weekWorkouts.size,
                            persian = persian,
                        )
                    }
                }
            }

            // goals (advanced only)
            if (!simple && activeGoals.isNotEmpty()) {
                item(key = "goals-header") { SectionHeader(if (persian) "اهداف فعال" else "Active goals", action = if (persian) "همه" else "All", onAction = { onNavigate(Route.GOALS) }) }
                items(activeGoals.take(2), key = { "goal-${it.id}" }) { goal ->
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
                    }
                }
            }

            // weekly chart + modules (advanced only)
            if (!simple) {
                item(key = "week-header") { SectionHeader(if (persian) "کارهای هفته" else "Weekly tasks") }
                item(key = "week-chart") {
                    GlassCard(Modifier.fillMaxWidth()) { BarChart(values = weekRatios, labels = weekLabels, height = 120.dp) }
                }
                item(key = "modules-header") { SectionHeader(if (persian) "ماژول‌ها" else "Modules", action = if (persian) "همه" else "All", onAction = { onNavigate(Route.MORE) }) }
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
            ModuleEntry(s.projects, s.projectsSubtitle, Icons.Outlined.FolderOpen, c.warning, Route.PROJECTS),
            ModuleEntry(s.learning, s.learningSubtitle, Icons.Outlined.MenuBook, c.secondary, Route.LEARNING),
            ModuleEntry(s.life, s.lifeSubtitle, Icons.Outlined.Settings, c.info, Route.LIFE),
            ModuleEntry(s.analytics, s.analyticsSubtitle, Icons.Outlined.Analytics, c.primary, Route.ANALYTICS),
            ModuleEntry(s.shopping, s.shoppingSubtitle, Icons.Outlined.ShoppingCart, c.danger, Route.MORE),
        )
    }
}
