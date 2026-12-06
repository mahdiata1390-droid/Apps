package com.nexora.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.EventEntity
import com.nexora.app.data.db.HabitEntity
import com.nexora.app.data.db.Recurrence
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.domain.Habits

/** Schedules exact (when permitted) reminder alarms and the daily planning prompt. */
class ReminderScheduler(private val context: Context) {
    private val alarmManager: AlarmManager? = context.getSystemService(AlarmManager::class.java)

    private fun requestCode(kind: String, id: Long): Int = (kind.hashCode() * 31 + id.toInt()) and 0x7FFFFFFF

    private fun pendingIntent(kind: String, id: Long, title: String, body: String, channel: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
            putExtra(ReminderReceiver.EXTRA_BODY, body)
            putExtra(ReminderReceiver.EXTRA_CHANNEL, channel)
            putExtra(ReminderReceiver.EXTRA_ID, requestCode(kind, id))
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(kind, id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(kind: String, id: Long, title: String, body: String, atMillis: Long, channel: String = Notifier.CHANNEL_REMINDERS) {
        val manager = alarmManager ?: return
        if (atMillis <= System.currentTimeMillis()) return
        val pi = pendingIntent(kind, id, title, body, channel)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()
        try {
            if (canExact) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            } else {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            }
        } catch (_: SecurityException) {
            runCatching {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            }
        } catch (_: RuntimeException) {
            // Vendor AlarmManager implementations can reject alarms while permissions/state change.
            // A missing reminder must never terminate the app process.
        }
    }

    fun cancel(kind: String, id: Long) {
        runCatching {
            val pi = pendingIntent(kind, id, "", "", Notifier.CHANNEL_REMINDERS)
            alarmManager?.cancel(pi)
        }
    }

    fun cancelTask(taskId: Long) = cancel("task", taskId)
    fun cancelEvent(eventId: Long) = cancel("event", eventId)
    fun cancelHabit(habitId: Long) = cancel("habit", habitId)

    fun scheduleTask(task: TaskEntity, persian: Boolean = false) {
        val reminder = task.reminderAt ?: return
        if (task.completed) return
        val whenText = task.dueAt?.let { if (Dates.isToday(it)) "Today ${Fmt.time(it, persian)}" else Fmt.date(it, persian) } ?: ""
        schedule(
            kind = "task",
            id = task.id,
            title = task.title,
            body = if (whenText.isBlank()) "Task reminder" else whenText,
            atMillis = reminder
        )
    }

    fun scheduleEvent(event: EventEntity, persian: Boolean = false) {
        val minutes = event.reminderMinutes ?: return
        val at = event.startAt - minutes * 60_000L
        val body = "${Fmt.time(event.startAt, persian)}${if (event.location.isNotBlank()) " · ${event.location}" else ""}"
        schedule("event", event.id, event.title, body, at)
    }

    fun scheduleHabit(habit: HabitEntity, persian: Boolean = false) {
        val next = Habits.nextReminderMillis(habit) ?: return
        schedule("habit", habit.id, habit.name, "Time to check in", next)
    }

    fun scheduleDailyPlan(hour: Int) {
        val now = Dates.toLocalDateTime(System.currentTimeMillis())
        var target = now.toLocalDate().atTime(hour.coerceIn(0, 23), 0).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (target <= System.currentTimeMillis()) target += 24L * 60 * 60 * 1000
        schedule("daily", 1L, "Plan your day", "A minute of planning makes the day lighter.", target, Notifier.CHANNEL_DAILY)
    }

    fun scheduleAll(tasks: List<TaskEntity>, events: List<EventEntity>, habits: List<HabitEntity>, persistDailyHour: Int?, persian: Boolean) {
        tasks.forEach { scheduleTask(it, persian) }
        events.forEach { event ->
            val mins = event.reminderMinutes?.toInt() ?: 0
            if (mins <= 0) return@forEach
            if (event.recurrence == Recurrence.NONE.name) {
                scheduleEvent(event, persian)
            } else {
                nextRecurringStart(event)?.let { next ->
                    schedule("event", event.id, event.title, Fmt.time(next, persian), next - mins * 60_000L)
                }
            }
        }
        habits.forEach { scheduleHabit(it, persian) }
        persistDailyHour?.let { scheduleDailyPlan(it) }
    }

    fun nextRecurringStart(event: EventEntity): Long? {
        if (event.recurrence == Recurrence.NONE.name || event.endAt < event.startAt) return null
        var candidate = event.startAt
        var guard = 0
        while (candidate <= System.currentTimeMillis() && guard < 400) {
            candidate = when (event.recurrence) {
                Recurrence.DAILY.name -> Dates.addDays(candidate, 1)
                Recurrence.WEEKLY.name -> Dates.addDays(candidate, 7)
                Recurrence.MONTHLY.name -> Dates.addMonths(candidate, 1)
                else -> return null
            }
            guard++
        }
        return candidate.takeIf { it > System.currentTimeMillis() }
    }
}
