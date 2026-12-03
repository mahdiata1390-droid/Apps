package com.nexora.app.domain

import com.nexora.app.data.db.HabitEntity
import com.nexora.app.data.db.HabitFrequency
import com.nexora.app.data.db.HabitLogEntity
import com.nexora.app.core.Dates
import java.time.LocalDate
import java.time.LocalTime

data class HabitStats(
    val currentStreak: Int,
    val bestStreak: Int,
    val completionRate: Float,
    val weekDone: Int,
    val weekTarget: Int,
    val monthDone: Int,
    val last30: List<Boolean>,
    val totalCheckIns: Int,
)

object Habits {
    fun scheduledDays(habit: HabitEntity): Set<Int> =
        habit.daysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    fun isScheduled(habit: HabitEntity, date: LocalDate): Boolean = when (habit.frequency) {
        HabitFrequency.DAILY.name -> true
        HabitFrequency.WEEKLY.name -> scheduledDays(habit).isEmpty() || date.dayOfWeek.value in scheduledDays(habit)
        else -> scheduledDays(habit).isEmpty() || date.dayOfWeek.value in scheduledDays(habit)
    }

    fun weeklyTarget(habit: HabitEntity): Int = when (habit.frequency) {
        HabitFrequency.DAILY.name -> 7
        HabitFrequency.WEEKLY.name -> if (scheduledDays(habit).isEmpty()) habit.targetPerWeek.coerceIn(1, 7) else scheduledDays(habit).size
        else -> if (scheduledDays(habit).isEmpty()) habit.targetPerWeek.coerceIn(1, 7) else scheduledDays(habit).size
    }

    fun stats(habit: HabitEntity, logs: List<HabitLogEntity>, today: LocalDate = LocalDate.now()): HabitStats {
        val done: Set<LocalDate> = logs.filter { it.habitId == habit.id }.mapNotNull {
            runCatching { LocalDate.parse(it.dateKey) }.getOrNull()
        }.toSet()

        var current = 0
        var cursor = if (isScheduled(habit, today) && today !in done) today.minusDays(1) else today
        var guard = 0
        while (guard < 730) {
            if (!isScheduled(habit, cursor)) {
                cursor = cursor.minusDays(1)
                guard++
                continue
            }
            if (cursor in done) {
                current++
                cursor = cursor.minusDays(1)
                guard++
            } else break
        }
        if (isScheduled(habit, today) && today in done && current == 0) current = 1

        var best = 0
        var run = 0
        val sorted = done.sorted()
        var prev: LocalDate? = null
        for (d in sorted) {
            run = if (prev != null && isConsecutive(habit, prev, d)) run + 1 else 1
            best = maxOf(best, run)
            prev = d
        }
        best = maxOf(best, current)

        val windowStart = today.minusDays(29)
        var scheduledCount = 0
        var completedCount = 0
        var d = windowStart
        while (!d.isAfter(today)) {
            if (isScheduled(habit, d)) {
                scheduledCount++
                if (d in done) completedCount++
            }
            d = d.plusDays(1)
        }
        val rate = if (scheduledCount == 0) 0f else completedCount.toFloat() / scheduledCount

        val weekStart = Dates.weekStart(today, true)
        var weekDone = 0
        var weekScheduled = 0
        for (i in 0..6) {
            val day = weekStart.plusDays(i.toLong())
            if (day.isAfter(today)) break
            if (isScheduled(habit, day)) {
                weekScheduled++
                if (day in done) weekDone++
            }
        }
        val monthDone = done.count { it.year == today.year && it.month == today.month }

        val last30 = (0 until 30).map { offset ->
            today.minusDays((29 - offset).toLong()) in done
        }

        return HabitStats(
            currentStreak = current,
            bestStreak = best,
            completionRate = rate,
            weekDone = weekDone,
            weekTarget = weeklyTarget(habit).coerceAtLeast(weekScheduled),
            monthDone = monthDone,
            last30 = last30,
            totalCheckIns = done.size,
        )
    }

    private fun isConsecutive(habit: HabitEntity, from: LocalDate, to: LocalDate): Boolean {
        var cursor = from.plusDays(1)
        var guard = 0
        while (cursor.isBefore(to) && guard < 800) {
            if (isScheduled(habit, cursor)) return false
            cursor = cursor.plusDays(1)
            guard++
        }
        return true
    }

    /** Next future reminder instant for this habit, or null when no reminder set. */
    fun nextReminderMillis(habit: HabitEntity, now: Long = System.currentTimeMillis()): Long? {
        val minute = habit.reminderMinuteOfDay ?: return null
        val time = LocalTime.of(minute / 60, minute % 60)
        var date = Dates.toLocalDate(now)
        repeat(8) {
            if (isScheduled(habit, date)) {
                val candidate = Dates.fromDate(date, time)
                if (candidate > now) return candidate
            }
            date = date.plusDays(1)
        }
        return null
    }
}
