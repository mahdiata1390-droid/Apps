package com.nexora.app.data.repo

import com.nexora.app.core.Dates
import com.nexora.app.data.db.LearningItemDao
import com.nexora.app.data.db.LearningItemEntity
import com.nexora.app.data.db.LifeItemDao
import com.nexora.app.data.db.LifeItemEntity
import com.nexora.app.data.db.NoteDao
import com.nexora.app.data.db.NoteEntity
import com.nexora.app.data.db.ProjectDao
import com.nexora.app.data.db.ProjectEntity
import com.nexora.app.data.db.ProjectMilestoneDao
import com.nexora.app.data.db.ProjectMilestoneEntity
import com.nexora.app.data.db.ProjectStatus
import com.nexora.app.data.db.StudySessionDao
import com.nexora.app.data.db.StudySessionEntity
import com.nexora.app.data.db.TaskEntity
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val dao: NoteDao) {
    val notes: Flow<List<NoteEntity>> = dao.observeAll()
    fun journal(): Flow<List<NoteEntity>> = dao.observeByJournal(true)
    fun note(id: Long): Flow<NoteEntity?> = dao.observeById(id)

    suspend fun save(note: NoteEntity): Long {
        require(note.title.isNotBlank() || note.content.isNotBlank())
        val now = System.currentTimeMillis()
        val normalized = note.copy(
            updatedAt = now,
            dateKey = note.dateKey.ifBlank { Dates.dayKey(now) }
        )
        return if (normalized.id == 0L) {
            dao.insert(normalized.copy(createdAt = now))
        } else {
            dao.update(normalized)
            normalized.id
        }
    }

    suspend fun toggleFavorite(note: NoteEntity) = dao.update(note.copy(isFavorite = !note.isFavorite))
    suspend fun togglePinned(note: NoteEntity) = dao.update(note.copy(isPinned = !note.isPinned))

    suspend fun delete(id: Long) = dao.deleteById(id)

    suspend fun hasJournalEntryFor(dateMillis: Long): Boolean {
        val target = Dates.dayKey(dateMillis)
        return com.nexora.app.util.firstValue(dao.observeByJournal(true)).any { it.dateKey == target }
    }
}

class ProjectRepository(
    private val dao: ProjectDao,
    private val milestoneDao: ProjectMilestoneDao,
    private val taskRepository: TaskRepository,
) {
    val projects: Flow<List<ProjectEntity>> = dao.observeAll()
    fun project(id: Long): Flow<ProjectEntity?> = dao.observeById(id)
    fun milestones(projectId: Long): Flow<List<ProjectMilestoneEntity>> = milestoneDao.observeByProject(projectId)
    fun tasks(projectId: Long): Flow<List<TaskEntity>> = taskRepository.byProject(projectId)

    suspend fun save(project: ProjectEntity): Long {
        require(project.title.isNotBlank())
        val normalized = project.copy(
            title = project.title.trim(),
            completedAt = if (project.status == ProjectStatus.COMPLETED.name) {
                project.completedAt ?: System.currentTimeMillis()
            } else null
        )
        return if (normalized.id == 0L) {
            dao.insert(normalized)
        } else {
            dao.update(normalized)
            normalized.id
        }
    }

    suspend fun delete(projectId: Long) {
        taskRepository.detachProject(projectId)
        dao.deleteById(projectId)
    }

    suspend fun addMilestone(projectId: Long, title: String, dueAt: Long? = null): Long {
        if (title.isBlank()) return 0
        return milestoneDao.insert(ProjectMilestoneEntity(projectId = projectId, title = title.trim(), dueAt = dueAt))
    }

    suspend fun toggleMilestone(milestone: ProjectMilestoneEntity) =
        milestoneDao.update(milestone.copy(done = !milestone.done))

    suspend fun deleteMilestone(id: Long) = milestoneDao.deleteById(id)

    suspend fun addTask(projectId: Long, title: String): Long =
        taskRepository.addQuick(title.trim()).let { taskId ->
            val tasks = com.nexora.app.util.firstValue(taskRepository.byProject(projectId))
            // attach to project by updating the created task
            val created = tasks.firstOrNull { it.id == taskId }
            if (created == null) {
                taskRepository.save(TaskEntity(id = taskId, title = title.trim(), projectId = projectId))
            }
            taskId
        }
}

class LearningRepository(
    private val itemDao: LearningItemDao,
    private val sessionDao: StudySessionDao,
) {
    val items: Flow<List<LearningItemEntity>> = itemDao.observeAll()
    val sessions: Flow<List<StudySessionEntity>> = sessionDao.observeAll()

    suspend fun save(item: LearningItemEntity): Long {
        require(item.title.isNotBlank())
        val normalized = item.copy(
            title = item.title.trim(),
            completed = item.totalUnits > 0 && item.completedUnits >= item.totalUnits
        )
        return if (normalized.id == 0L) itemDao.insert(normalized) else {
            itemDao.update(normalized)
            normalized.id
        }
    }

    suspend fun updateProgress(item: LearningItemEntity, completedUnits: Int) {
        val clamped = completedUnits.coerceIn(0, maxOf(item.totalUnits, 0))
        itemDao.update(
            item.copy(
                completedUnits = clamped,
                completed = item.totalUnits > 0 && clamped >= item.totalUnits
            )
        )
    }

    suspend fun logSession(itemId: Long, minutes: Int, note: String = "") {
        if (minutes <= 0) return
        sessionDao.insert(StudySessionEntity(itemId = itemId, minutes = minutes, note = note))
    }

    suspend fun delete(itemId: Long) = itemDao.deleteById(itemId)
}

class LifeRepository(
    private val dao: LifeItemDao,
    private val taskRepository: TaskRepository,
) {
    val items: Flow<List<LifeItemEntity>> = dao.observeAll()
    val tasks: Flow<List<TaskEntity>> = taskRepository.lifeTasks

    suspend fun save(item: LifeItemEntity): Long {
        require(item.title.isNotBlank())
        return if (item.id == 0L) dao.insert(item.copy(title = item.title.trim())) else {
            dao.update(item.copy(title = item.title.trim()))
            item.id
        }
    }

    /** Adds a life item and, optionally, a connected task (which then shows up in Today/calendar). */
    suspend fun addWithTask(item: LifeItemEntity, createTask: Boolean): Long {
        val id = save(item)
        if (createTask) {
            val taskId = taskRepository.save(
                TaskEntity(
                    title = item.title.trim(),
                    dueAt = item.dueAt,
                    description = item.note,
                    category = item.type,
                    isLifeItem = true,
                )
            )
            dao.update(item.copy(id = id, taskId = taskId))
        }
        return id
    }

    suspend fun toggle(item: LifeItemEntity) {
        val done = !item.done
        dao.update(item.copy(done = done))
        item.taskId?.let { taskId ->
            runCatching {
                val task = com.nexora.app.util.firstValue(taskRepository.allTasks).firstOrNull { it.id == taskId }
                if (task != null && task.completed != done) taskRepository.setCompleted(task, done)
            }
        }
    }

    suspend fun delete(item: LifeItemEntity) {
        item.taskId?.let { taskRepository.delete(it) }
        dao.deleteById(item.id)
    }
}
