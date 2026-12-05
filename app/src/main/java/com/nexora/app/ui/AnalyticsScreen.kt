package com.nexora.app.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.BarChart
import com.nexora.app.design.DonutChart
import com.nexora.app.design.GlassCard
import com.nexora.app.design.LineChart
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraProgressBar
import com.nexora.app.design.SegmentedControl
import com.nexora.app.design.StatTile
import com.nexora.app.domain.Analytics
import com.nexora.app.domain.Habits
import com.nexora.app.i18n.LocalStrings

@Composable
fun AnalyticsScreen(container: AppContainer, settings: AppSettings) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val persian = settings.persian

    val tasks by container.taskDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val habits by container.habitDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val logs by container.habitLogDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val transactions by container.transactionDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val sessions by container.studySessionDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val goals by container.goalDao.observeAll().collectAsStateWithLifecycle(emptyList())

    var period by remember { mutableStateOf(0) }
    val days = if (period == 0) 7 else 30
    val from = Dates.addDays(Dates.todayStart(), -(days - 1).toLong())
    val to = Dates.endOfDay(Dates.now())

    val stats = Analytics.taskStats(tasks, from, to)
    val consistency = Analytics.habitConsistency(habits, logs)
    val finance = Analytics.financeSummary(transactions, from, to, settings.currency)
    val studyMinutes = sessions.filter { it.date in from..to }.sumOf { it.minutes }
    val weekChange = Analytics.weekOverWeekCompletionChange(tasks)
    val avgHour = Analytics.averageCompletionHour(tasks)
    val bestWeekday = Analytics.mostProductiveWeekday(tasks)

    val dailyValues = (0 until days).map { offset ->
        val day = Dates.addDays(from, offset.toLong())
        tasks.count { it.completed && it.completedAt != null && Dates.isSameDay(it.completedAt!!, day) }.toFloat()
    }
    val dailyLabels = (0 until days).map {
        if (days <= 7) Fmt.weekdayShort(Dates.addDays(from, it.toLong()), persian) else if (it % 5 == 0) Fmt.date(Dates.addDays(from, it.toLong()), persian, false).take(4) else ""
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(s.analyticsNav, if (period == 0) s.weeklyReport else s.monthlyReport)
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SegmentedControl(
                    listOf(s.weeklyLabel, s.monthlyLabel),
                    period,
                    { period = it },
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
            }
            item {
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(s.taskCompletionRate, "${(stats.completionRate * 100).toInt()}%", Modifier.weight(1f), Icons.Outlined.CheckCircle, c.success)
                    StatTile(s.habitConsistency, "${(consistency * 100).toInt()}%", Modifier.weight(1f), Icons.Outlined.LocalFireDepartment, c.warning)
                }
            }
            item {
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(s.completedTasksCount, Fmt.number(stats.completed, persian), Modifier.weight(1f), Icons.Outlined.Analytics, c.primary)
                    StatTile(s.focusMinutes, Fmt.number(studyMinutes, persian), Modifier.weight(1f), Icons.Outlined.Timer, c.info)
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Text(s.timeManagement, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DonutChart(
                            progress = stats.completionRate,
                            size = 96.dp,
                            stroke = 10.dp,
                            centerLabel = "${(stats.completionRate * 100).toInt()}%"
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            KeyValueLine(s.overdue, Fmt.number(stats.overdue, persian), if (stats.overdue > 0) c.danger else c.success)
                            KeyValueLine(s.thisWeek, Fmt.number(stats.completed, persian), c.textPrimary)
                            weekChange?.let {
                                KeyValueLine(
                                    s.trend,
                                    (if (it >= 0) "+" else "") + Fmt.number(it, persian) + "% " + s.vsLastWeek,
                                    if (it >= 0) c.success else c.danger
                                )
                            }
                            avgHour?.let {
                                KeyValueLine(s.insight, Fmt.time(it.toInt(), ((it % 1) * 60).toInt(), persian), c.textPrimary)
                            }
                            bestWeekday?.let { weekday ->
                                val label = if (persian) {
                                    Fmt.faWeekdaysShort()[(weekday - 1).coerceIn(0, 6)]
                                } else {
                                    Fmt.enWeekdaysFull[(weekday - 1).coerceIn(0, 6)]
                                }
                                KeyValueLine(s.bestPerforming, label, c.primary)
                            }
                        }
                    }
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Text(
                        if (period == 0) s.dailyProgress else s.monthlyOverview,
                        style = MaterialTheme.typography.titleSmall,
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    BarChart(dailyValues, dailyLabels, height = 140.dp, color = c.primary)
                }
            }
            if (stats.completed > 1) {
                item {
                    GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Text(s.trend, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Spacer(Modifier.height(6.dp))
                        LineChart(dailyValues, color = c.glow, height = 110.dp)
                    }
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Text(s.financeStats, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile(s.income, Fmt.money(finance.income, settings.currency, persian), Modifier.weight(1f), Icons.Outlined.TrendingUp, c.success)
                        StatTile(s.expense, Fmt.money(finance.expense, settings.currency, persian), Modifier.weight(1f), Icons.Outlined.TrendingUp, c.danger)
                    }
                    if (finance.byCategory.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        finance.byCategory.entries.take(5).forEach { entry ->
                            val ratio = if (finance.expense <= 0) 0f else (entry.value / finance.expense).toFloat()
                            Column(Modifier.padding(vertical = 3.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(entry.key, style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                                    Text(Fmt.money(entry.value, settings.currency, persian), style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                                }
                                Spacer(Modifier.height(4.dp))
                                NexoraProgressBar(ratio, color = c.danger, height = 5.dp)
                            }
                        }
                    }
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Text(s.habitPerformance, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    if (habits.isEmpty()) {
                        Text(s.noDataYet, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                    } else {
                        habits.forEach { habit ->
                            val habitStats = Habits.stats(habit, logs)
                            Column(Modifier.padding(vertical = 4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(habit.name, style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                                    Text(
                                        "${(habitStats.completionRate * 100).toInt()}% · ${habitStats.currentStreak} ${s.streak}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c.textMuted
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                NexoraProgressBar(habitStats.completionRate, color = c.success, height = 5.dp)
                            }
                        }
                    }
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = c.warning, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${goals.count { !it.completed }} ${s.activeGoals} · ${habits.size} ${s.habits} · ${sessions.size} ${s.sessionsCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyValueLine(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    val c = LocalNexoraColors.current
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
        Text(value, style = MaterialTheme.typography.labelMedium, color = color)
    }
}
