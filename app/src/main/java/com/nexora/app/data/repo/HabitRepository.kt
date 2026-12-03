package com.nexora.app.data.repo

import com.nexora.app.core.Dates
import com.nexora.app.data.db.HabitDao
import com.nexora.app.data.db.HabitEntity
import com.nexora.app.data.db.HabitLogDao
import com.nexora.app.data.db.HabitLogEntity
import com.nexora.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class HabitRepository(
    private val habitDao: HabitDao,
    private val logDao: HabitLogDao,
    private val scheduler: ReminderScheduler,
) {
    val habits: Flow<List<HabitEntity>> = habitDao.observeAll()
    val logs: Flow<List<HabitLogEntity>> = logDao.observeAll()

    fun habit(id: Long): Flow<HabitEntity?> = habitDao.observeById(id)
    fun logsFor(habitId: Long): Flow<List<HabitLogEntity>> = logDao.observeByHabit(habitId)

    suspend fun save(habit: HabitEntity): Long {
        require(habit.name.isNotBlank())
        val id = if (habit.id == 0L) {
            habitDao.insert(habit.copy(name = habit.name.trim()))
        } else {
            habitDao.update(habit.copy(name = habit.name.trim()))
            habit.id
        }
        scheduler.cancelHabit(id)
        scheduler.scheduleHabit(habit.copy(id = id))
        return id
    }

    suspend fun delete(habitId: Long) {
        scheduler.cancelHabit(habitId)
        habitDao.deleteById(habitId)
    }

    suspend fun isDone(habitId: Long, millis: Long = System.currentTimeMillis()): Boolean =
        logDao.get(habitId, Dates.dayKey(millis)) != null

    /** Returns the new checked-in state. */
    suspend fun toggle(habitId: Long, millis: Long = System.currentTimeMillis()): Boolean {
        val key = Dates.dayKey(millis)
        val existing = logDao.get(habitId, key)
        return if (existing != null) {
            logDao.delete(habitId, key)
            false
        } else {
            logDao.insert(HabitLogEntity(habitId = habitId, dateKey = key, createdAt = System.currentTimeMillis()))
            true
        }
    }

    suspend fun habitsWithReminders(): List<HabitEntity> = habitDao.getWithReminders()
}
