package com.nexora.app.data.repo

import com.nexora.app.core.Dates
import com.nexora.app.data.db.EventDao
import com.nexora.app.data.db.EventEntity
import com.nexora.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import java.time.LocalTime

class CalendarRepository(
    private val dao: EventDao,
    private val scheduler: ReminderScheduler,
) {
    val events: Flow<List<EventEntity>> = dao.observeAll()

    fun eventsBetween(from: Long, to: Long): Flow<List<EventEntity>> = dao.observeBetween(from, to)

    /** Returns overlapping events if the new/edited event conflicts with an existing one. */
    suspend fun findConflicts(event: EventEntity): List<EventEntity> {
        val all = com.nexora.app.util.firstValue(dao.observeAll())
        return all.filter { other ->
            other.id != event.id && other.startAt < event.endAt && event.startAt < other.endAt
        }
    }

    suspend fun save(event: EventEntity): Long {
        require(event.title.isNotBlank())
        val id = if (event.id == 0L) {
            dao.insert(event.copy(title = event.title.trim()))
        } else {
            dao.update(event.copy(title = event.title.trim()))
            event.id
        }
        scheduler.cancelEvent(id)
        if (event.startAt > System.currentTimeMillis() && event.reminderMinutes != null) {
            scheduler.scheduleEvent(event.copy(id = id))
        }
        return id
    }

    suspend fun delete(eventId: Long) {
        scheduler.cancelEvent(eventId)
        dao.deleteById(eventId)
    }

    /**
     * Finds the next free working-hour slot of [durationMinutes], avoiding existing events.
     * Returns null when the next 7 days are fully booked.
     */
    suspend fun suggestSlot(durationMinutes: Int = 60): Long? {
        val events = com.nexora.app.util.firstValue(dao.observeAll())
        val startHour = 8
        val endHour = 21
        var day = Dates.toLocalDate(System.currentTimeMillis())
        repeat(7) {
            var cursor = day.atTime(LocalTime.of(startHour, 0))
            val dayEnd = day.atTime(LocalTime.of(endHour, 0))
            val dayEvents = events.filter { Dates.toLocalDate(it.startAt) == day }.sortedBy { it.startAt }
            while (!cursor.plusMinutes(durationMinutes.toLong()).isAfter(dayEnd)) {
                val slotStart = cursor.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                val slotEnd = slotStart + durationMinutes * 60_000L
                val clash = dayEvents.any { it.startAt < slotEnd && slotStart < it.endAt }
                if (!clash && slotStart > System.currentTimeMillis()) return slotStart
                cursor = cursor.plusMinutes(30)
            }
            day = day.plusDays(1)
        }
        return null
    }
}
