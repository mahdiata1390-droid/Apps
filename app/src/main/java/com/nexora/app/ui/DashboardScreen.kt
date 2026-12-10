package com.nexora.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Search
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
import com.nexora.app.design.CircleIconButton
import com.nexora.app.design.FinanceBankCard
import com.nexora.app.design.FocusTodayCard
import com.nexora.app.design.GlassCard
import com.nexora.app.design.IconTextButton
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.ModuleLaunchCard
import com.nexora.app.design.NexoraTextField
import com.nexora.app.design.Pill
import com.nexora.app.design.SectionHeader
import com.nexora.app.design.staggeredReveal
import com.nexora.app.domain.Analytics
import com.nexora.app.i18n.LocalStrings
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
    val workouts by container.workouts.workouts.collectAsStateWithLifecycle(emptyList())

    val now = Dates.now()
    val todayStart = Dates.todayStart()
    val todayKey = Dates.dayKey(now)
    val weekStart = remember(todayStart) { Dates.addDays(todayStart, -6) }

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
    val focusTask = remember(openToday) { openToday.sortedWith(compareBy({ it.priority }, { it.dueAt ?: Long.MAX_VALUE })).firstOrNull() }
    val overdue = remember(tasks, now, todayStart) {
        tasks.count { !it.completed && it.dueAt != null && it.dueAt!! < now && !Dates.isToday(it.dueAt!!) }
    }

    val todayEvents = remember(events, todayStart) { events.filter { Dates.isToday(it.startAt) }.sortedBy { it.startAt } }
    val nextEvent = remember(todayEvents, now) { todayEvents.firstOrNull { it.endAt >= now } ?: todayEvents.firstOrNull() }

    val habitsDoneTodayIds = remember(habitLogs, todayKey) {
        habitLogs.asSequence().filter { it.dateKey == todayKey }.map { it.habitId }.toSet()
    }
    val habitDoneToday = remember(habits, habitsDoneTodayIds) { habits.count { it.id in habitsDoneTodayIds } }

    val finance = remember(transactions, settings.currency, todayStart) {
        val monthStart = Dates.startOfMonth(now)
        Analytics.financeSummary(transactions, monthStart, Dates.addMonths(monthStart, 1) - 1, settings.currency)
    }

    val weekWorkouts = remember(workouts, weekStart) { workouts.filter { it.date >= weekStart } }
    val workoutMinutes = remember(weekWorkouts) { weekWorkouts.sumOf { it.minutes } }
    val workoutCalories = remember(weekWorkouts) { weekWorkouts.sumOf { it.calories } }

    val activeGoals = remember(goals) { goals.filter { !it.completed } }
    val topGoal = remember(activeGoals, milestones) {
        activeGoals.maxByOrNull { goal -> milestones.count { it.goalId == goal.id && it.done } }
    }
    val topGoalProgress = remember(topGoal, milestones) {
        val goal = topGoal ?: return@remember 0f
        val own = milestones.filter { it.goalId == goal.id }
        if (own.isEmpty()) 0f else own.count { it.done }.toFloat() / own.size
    }

    var quickTitle by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(c.glow, c.primary, c.primaryDeep)))
                            .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                            .clickable { onNavigate(Route.PROFILE) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(greeting, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(headerDate, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 1)
                    }
                    CircleIconButton(Icons.Outlined.Search, onClick = { onNavigate(Route.SEARCH) }, size = 42.dp)
                    Spacer(Modifier.width(8.dp))
                    CircleIconButton(Icons.Outlined.Notifications, onClick = { onNavigate(Route.NOTIFICATIONS) }, size = 42.dp)
                }
            }

            item(key = "focus") {
                FocusTodayCard(
                    title = if (persian) "تمرکز امروز" else "Today's focus",
                    focusTask = focusTask?.title,
                    completed = doneToday,
                    total = todaysTasks.size,
                    overdue = overdue,
                    completedLabel = if (persian) "انجام‌شده" else "Done",
                    remainingLabel = if (persian) "باقی‌مانده" else "Left",
                    overdueLabel = if (persian) "عقب‌افتاده" else "Overdue",
                    emptyMessage = if (persian) "برای امروز کاری ثبت نشده" else "No task scheduled today",
                    finishedMessage = if (persian) "همه کارهای امروز انجام شده" else "All today's tasks are done",
                    onClick = { if (focusTask != null) onNavigate(Route.TASKS) else onNavigate(Route.TASKS) },
                    modifier = Modifier.staggeredReveal(0),
                )
            }

            item(key = "finance-card") {
                FinanceBankCard(
                    balance = Fmt.money(finance.balance, settings.currency, persian),
                    income = Fmt.money(finance.income, settings.currency, persian),
                    expense = Fmt.money(finance.expense, settings.currency, persian),
                    persian = persian,
                    modifier = Modifier.staggeredReveal(1).clickable { onNavigate(Route.FINANCE) },
                )
            }

            item(key = "activity-card") {
                ActivityRingsCard(
                    minutes = workoutMinutes,
                    calories = workoutCalories,
                    sessions = weekWorkouts.size,
                    persian = persian,
                    modifier = Modifier.staggeredReveal(2).clickable { onNavigate(Route.FITNESS) },
                )
            }

            item(key = "quick-actions") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(if (persian) "کار" else s.tasks, Icons.Outlined.TaskAlt, c.primary, Modifier.weight(1f)) { onNavigate(Route.TASKS) }
                    QuickAction(if (persian) "تقویم" else s.calendar, Icons.Outlined.CalendarMonth, c.secondary, Modifier.weight(1f)) { onNavigate(Route.CALENDAR) }
                    QuickAction(if (persian) "ورزش" else "Fitness", Icons.Outlined.FitnessCenter, c.info, Modifier.weight(1f)) { onNavigate(Route.FITNESS) }
                    QuickAction(if (persian) "مالی" else s.finance, Icons.Outlined.AccountBalanceWallet, c.success, Modifier.weight(1f)) { onNavigate(Route.FINANCE) }
                }
            }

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
                            Modifier.size(48.dp).clip(CircleShape).background(Brush.linearGradient(listOf(c.primary, c.primaryDeep))),
                            contentAlignment = Alignment.Center,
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
                                tint = Color.White,
                            )
                        }
                    }
                }
            }

            item(key = "ai-insight") {
                InsightCard(
                    title = if (persian) "پیشنهاد هوشمند" else "Smart insight",
                    text = when {
                        overdue > 0 -> if (persian) "$overdue کار عقب‌افتاده داری؛ اول آن‌ها را جمع کن." else "$overdue tasks are overdue. Clear those first."
                        openToday.isNotEmpty() -> if (persian) "با انجام ${openToday.size} کار باقی‌مانده، امروز کامل می‌شود." else "Finish ${openToday.size} remaining tasks to complete today."
                        workoutMinutes < 60 -> if (persian) "یک تمرین ۱۰ دقیقه‌ای می‌تواند هفته‌ات را فعال‌تر کند." else "A 10-minute workout can lift this week."
                        finance.expense > finance.income -> if (persian) "خرج این ماه از درآمد بیشتر شده؛ یک مرور مالی خوب است." else "Spending is above income this month. Review finances."
                        else -> if (persian) "روزت منظم پیش می‌رود؛ همین ریتم را نگه دار." else "Your day is on track. Keep the rhythm."
                    },
                    tint = c.glow,
                    icon = Icons.Outlined.Psychology,
                    onClick = { onNavigate(Route.ASSISTANT) },
                )
            }

            item(key = "calendar") { SectionHeader(s.calendar, action = s.viewAll, onAction = { onNavigate(Route.CALENDAR) }) }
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
                            Box(Modifier.width(4.dp).height(46.dp).clip(RoundedCornerShape(50)).background(Brush.verticalGradient(listOf(c.info, c.secondary))))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nextEvent?.title.orEmpty(), style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(nextEvent?.let { "${Fmt.time(it.startAt, persian)} – ${Fmt.time(it.endAt, persian)}" }.orEmpty(), style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                            }
                            Pill("${todayEvents.size} ${s.eventsToday}", c.info)
                        }
                    }
                }
            }

            item(key = "habits") { SectionHeader(s.habits, action = s.viewAll, onAction = { onNavigate(Route.HABITS) }) }
            item(key = "habits-card") {
                InsightCard(
                    title = if (persian) "ریتم عادت‌ها" else "Habit rhythm",
                    text = if (habits.isEmpty()) s.noHabitsYet else if (persian) "$habitDoneToday از ${habits.size} عادت امروز ثبت شده" else "$habitDoneToday of ${habits.size} habits checked today",
                    tint = c.success,
                    icon = Icons.Outlined.LocalFireDepartment,
                    onClick = { onNavigate(Route.HABITS) },
                )
            }

            if (!simple && topGoal != null) {
                item(key = "goal") { SectionHeader(s.activeGoals, action = s.viewAll, onAction = { onNavigate(Route.GOALS) }) }
                item(key = "goal-card") {
                    InsightCard(
                        title = topGoal.title,
                        text = if (persian) "${(topGoalProgress * 100).toInt()}٪ مسیر هدف طی شده" else "${(topGoalProgress * 100).toInt()}% of the goal journey is complete",
                        tint = c.warning,
                        icon = Icons.Outlined.Flag,
                        onClick = { onNavigate(Route.goal(topGoal.id)) },
                    )
                }
            }

            if (!simple) {
                item(key = "modules") { SectionHeader(s.allModules, action = s.manageAll, onAction = { onNavigate(Route.MORE) }) }
                items(dashboardModules(persian), key = { it.route }) { module ->
                    ModuleLaunchCard(
                        icon = module.icon,
                        title = module.title,
                        subtitle = module.subtitle,
                        tint = module.tint,
                        onClick = { onNavigate(module.route) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    GlassCard(modifier = modifier, padding = 10.dp, glow = tint, onClick = onClick, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Brush.radialGradient(listOf(tint.copy(alpha = 0.45f), tint.copy(alpha = 0.10f)))).border(1.dp, tint.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = LocalNexoraColors.current.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun InsightCard(title: String, text: String, tint: Color, icon: ImageVector, onClick: () -> Unit) {
    val c = LocalNexoraColors.current
    GlassCard(Modifier.fillMaxWidth(), glow = tint, onClick = onClick, shape = RoundedCornerShape(26.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(Brush.radialGradient(listOf(tint.copy(alpha = .35f), tint.copy(alpha = .08f)))).border(1.dp, tint.copy(alpha = .38f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(25.dp))
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(text, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

private data class DashboardModule(val title: String, val subtitle: String, val icon: ImageVector, val tint: Color, val route: String)

@Composable
private fun dashboardModules(persian: Boolean): List<DashboardModule> {
    val c = LocalNexoraColors.current
    return remember(persian, c) {
        listOf(
            DashboardModule(if (persian) "یادداشت‌ها" else "Notes", if (persian) "ایده‌ها و متن‌های سریع" else "Ideas and quick notes", Icons.Outlined.AutoAwesome, c.info, Route.NOTES),
            DashboardModule(if (persian) "اهداف" else "Goals", if (persian) "مسیر رشد و milestoneها" else "Milestones and progress", Icons.Outlined.Flag, c.warning, Route.GOALS),
            DashboardModule(if (persian) "عادت‌ها" else "Habits", if (persian) "ریتم روزانه و streak" else "Daily rhythm and streaks", Icons.Outlined.LocalFireDepartment, c.success, Route.HABITS),
        )
    }
}
