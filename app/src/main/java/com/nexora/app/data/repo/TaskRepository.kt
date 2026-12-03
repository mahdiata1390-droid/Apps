package com.nexora.app.data.repo

import com.nexora.app.core.Dates
import com.nexora.app.data.db.Priority
import com.nexora.app.data.db.Recurrence
import com.nexora.app.data.db.TaskDao
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.domain.TaskDraft
import com.nexora.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val dao: TaskDao,
    private val scheduler: ReminderScheduler,
) {
    val tasks: Flow<List<TaskEntity>> = dao.observeMain()
    val lifeTasks: Flow<List<TaskEntity>> = dao.observeLife()
    val allTasks: Flow<List<TaskEntity>> = dao.observeAll()

    fun task(id: Long): Flow<TaskEntity?> = dao.observeById(id)
    fun byProject(projectId: Long): Flow<List<TaskEntity>> = dao.observeByProject(projectId)
    fun byGoal(goalId: Long): Flow<List<TaskEntity>> = dao.observeByGoal(goalId)

    suspend fun save(task: TaskEntity): Long {
        require(task.title.isNotBlank())
        val now = System.currentTimeMillis()
        val normalized = task.copy(title = task.title.trim(), updatedAt = now)
        val id = if (normalized.id == 0L) {
            dao.insert(normalized)
        } else {
            dao.update(normalized)
            normalized.id
        }
        val saved = normalized.copy(id = id)
        scheduler.cancelTask(id)
        if (!saved.completed && saved.reminderAt != null) scheduler.scheduleTask(saved)
        return id
    }

    suspend fun setCompleted(task: TaskEntity, completed: Boolean) {
        val now = System.currentTimeMillis()
        if (completed) {
            dao.update(task.copy(completed = true, completedAt = now, updatedAt = now))
            scheduler.cancelTask(task.id)
            rolloverRecurring(task)
        } else {
            dao.update(task.copy(completed = false, completedAt = null, updatedAt = now))
            scheduler.scheduleTask(task.copy(completed = false))
        }
    }

    /** Recurring tasks create their next occurrence when completed — real data, not a placeholder. */
    private suspend fun rolloverRecurring(task: TaskEntity) {
        if (task.recurrence == Recurrence.NONE.name || task.dueAt == null) return
        val nextDue = when (task.recurrence) {
            Recurrence.DAILY.name -> Dates.addDays(task.dueAt, 1)
            Recurrence.WEEKLY.name -> Dates.addDays(task.dueAt, 7)
            Recurrence.MONTHLY.name -> Dates.addMonths(task.dueAt, 1)
            else -> return
        }
        val shift = nextDue - task.dueAt
        val next = task.copy(
            id = 0,
            completed = false,
            completedAt = null,
            dueAt = nextDue,
            startAt = task.startAt?.plus(shift),
            reminderAt = task.reminderAt?.plus(shift),
            checklist = task.checklist.map { it.copy(done = false) },
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        )
        val id = dao.insert(next)
        scheduler.scheduleTask(next.copy(id = id))
    }

    suspend fun toggleChecklistItem(taskId: Long, index: Int) {
        val task = dao.getById(taskId) ?: return
        val items = task.checklist.toMutableList()
        if (index !in items.indices) return
        items[index] = items[index].copy(done = !items[index].done)
        dao.update(task.copy(checklist = items, updatedAt = System.currentTimeMillis()))
    }

    suspend fun delete(taskId: Long) {
        scheduler.cancelTask(taskId)
        dao.deleteById(taskId)
    }

    suspend fun detachProject(projectId: Long) = dao.detachProject(projectId)
    suspend fun detachGoal(goalId: Long) = dao.detachGoal(goalId)

    /** Moves every overdue open task to today, preserving its time of day. */
    suspend fun rescheduleOverdueToToday(): Int {
        val open = dao.observeAll().let { com.nexora.app.util.firstValue(it) }
        val now = System.currentTimeMillis()
        val overdue = open.filter { !it.completed && it.dueAt != null && it.dueAt < now && !Dates.isToday(it.dueAt!!) }
        overdue.forEach { task ->
            val due = task.dueAt!!
            val target = Dates.toLocalDate(due).let { local ->
                val time = Dates.toLocalDateTime(due).toLocalTime()
                Dates.fromDate(Dates.toLocalDate(now), time)
            }
            val shift = target - due
            val updated = task.copy(
                dueAt = target,
                startAt = task.startAt?.plus(shift),
                reminderAt = task.reminderAt?.plus(shift),
                updatedAt = now
            )
            dao.update(updated)
            scheduler.cancelTask(updated.id)
            scheduler.scheduleTask(updated)
        }
        return overdue.size
    }

    suspend fun addDrafts(drafts: List<TaskDraft>, goalId: Long? = null, projectId: Long? = null): Int {
        var count = 0
        drafts.forEach { draft ->
            dao.insert(
                TaskEntity(
                    title = draft.title.trim(),
                    description = draft.description,
                    priority = draft.priority.name,
                    dueAt = draft.dueAt,
                    goalId = goalId,
                    projectId = projectId,
                )
            )
            count++
        }
        return count
    }

    suspend fun addQuick(title: String, dueAt: Long? = null, priority: Priority = Priority.MEDIUM): Long = dao.insert(
        TaskEntity(title = title.trim(), dueAt = dueAt, priority = priority.name)
    )
}
