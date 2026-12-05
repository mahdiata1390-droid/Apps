package com.nexora.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Notifications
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.prefs.AppSettings
import com.nexora.app.design.GlassCard
import com.nexora.app.design.InfoBanner
import com.nexora.app.design.LocalNexoraColors
import com.nexora.app.design.NexoraButton
import com.nexora.app.design.NexoraSwitchRow
import com.nexora.app.design.Pill
import com.nexora.app.domain.Habits
import com.nexora.app.i18n.LocalStrings
import kotlinx.coroutines.launch

private data class ReminderRow(
    val title: String,
    val subtitle: String,
    val at: Long,
    val icon: ImageVector,
    val tint: Color,
    val kind: String,
)

@Composable
fun NotificationsScreen(container: AppContainer, settings: AppSettings, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = LocalNexoraColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val persian = settings.persian

    val tasks by container.taskDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val events by container.eventDao.observeAll().collectAsStateWithLifecycle(emptyList())
    val habits by container.habitDao.observeAll().collectAsStateWithLifecycle(emptyList())

    var granted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }

    val now = Dates.now()
    val rows = buildList {
        tasks.filter { it.reminderAt != null && it.reminderAt!! > now && !it.completed }
            .forEach { task ->
                add(
                    ReminderRow(
                        task.title,
                        "${Fmt.date(task.reminderAt!!, persian)} · ${Fmt.time(task.reminderAt!!, persian)}",
                        task.reminderAt!!,
                        Icons.Outlined.TaskAlt,
                        c.primary,
                        "task"
                    )
                )
            }
        events.filter { it.reminderMinutes != null && it.startAt > now }
            .forEach { event ->
                val at = event.startAt - (event.reminderMinutes ?: 0) * 60_000L
                if (at > now) {
                    add(
                        ReminderRow(
                            event.title,
                            "${Fmt.date(event.startAt, persian)} · ${Fmt.time(event.startAt, persian)}",
                            at,
                            Icons.Outlined.CalendarMonth,
                            c.secondary,
                            "event"
                        )
                    )
                }
            }
        habits.filter { it.reminderMinuteOfDay != null }.forEach { habit ->
            val at = Habits.nextReminderMillis(habit) ?: return@forEach
            add(
                ReminderRow(
                    habit.name,
                    "${Fmt.date(at, persian)} · ${Fmt.time(at, persian)}",
                    at,
                    Icons.Outlined.LocalFireDepartment,
                    c.warning,
                    "habit"
                )
            )
        }
    }.sortedBy { it.at }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PageHeader(s.notificationsCenter, s.notifications, onBack = onBack)
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PageBottomPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Box(Modifier.padding(horizontal = 16.dp)) {
                    if (granted) {
                        InfoBanner(Icons.Outlined.CheckCircle, s.permissionOk, tint = c.success)
                    } else {
                        Column {
                            InfoBanner(Icons.Outlined.Info, s.notificationPermissionNeeded, tint = c.danger)
                            Spacer(Modifier.height(8.dp))
                            NexoraButton(s.grantPermission, {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }, Modifier.fillMaxWidth(), icon = Icons.Outlined.Notifications)
                        }
                    }
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    NexoraSwitchRow(s.taskReminders, settings.notificationsTask, {
                        scope.launch { container.settings.setNotifyTask(it) }
                    })
                    NexoraSwitchRow(s.eventReminders, settings.notificationsEvent, {
                        scope.launch { container.settings.setNotifyEvent(it) }
                    })
                    NexoraSwitchRow(s.habitReminders, settings.notificationsHabit, {
                        scope.launch { container.settings.setNotifyHabit(it) }
                    })
                    NexoraSwitchRow(s.goalReminders, settings.notificationsGoal, {
                        scope.launch { container.settings.setNotifyGoal(it) }
                    })
                    NexoraSwitchRow(s.budgetWarnings, settings.notificationsBudget, {
                        scope.launch { container.settings.setNotifyBudget(it) }
                    })
                    NexoraSwitchRow(s.dailyPlanning, settings.notificationsDailyPlan, {
                        scope.launch { container.settings.setNotifyDaily(it) }
                    }, subtitle = s.dailyPlanningDesc)
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Text(s.upcomingReminders, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(s.calendarNotificationNote, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                }
            }
            if (rows.isEmpty()) {
                item {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        EmptyCard(Icons.Outlined.Notifications, s.noUpcoming, s.taskReminderNote)
                    }
                }
            } else {
                items(rows, key = { "${it.kind}-${it.title}-${it.at}" }) { row ->
                    GlassCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), padding = 12.dp, glow = row.tint) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(row.tint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(row.icon, contentDescription = null, tint = row.tint, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(row.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(11.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(row.subtitle, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                                }
                            }
                            Pill(
                                when (row.kind) {
                                    "task" -> s.tasks
                                    "event" -> s.calendar
                                    else -> s.habits
                                },
                                row.tint
                            )
                        }
                    }
                }
            }
        }
    }
}

