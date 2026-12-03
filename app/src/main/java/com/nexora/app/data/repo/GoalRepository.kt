package com.nexora.app.data.repo

import com.nexora.app.data.db.GoalDao
import com.nexora.app.data.db.GoalEntity
import com.nexora.app.data.db.GoalMilestoneDao
import com.nexora.app.data.db.GoalMilestoneEntity
import kotlinx.coroutines.flow.Flow

class GoalRepository(
    private val goalDao: GoalDao,
    private val milestoneDao: GoalMilestoneDao,
    private val taskRepository: TaskRepository,
) {
    val goals: Flow<List<GoalEntity>> = goalDao.observeAll()
    val milestones: Flow<List<GoalMilestoneEntity>> = milestoneDao.observeAll()

    fun goal(id: Long): Flow<GoalEntity?> = goalDao.observeById(id)
    fun milestones(goalId: Long): Flow<List<GoalMilestoneEntity>> = milestoneDao.observeByGoal(goalId)
    fun tasks(goalId: Long) = taskRepository.byGoal(goalId)

    suspend fun save(goal: GoalEntity): Long {
        require(goal.title.isNotBlank())
        return if (goal.id == 0L) {
            goalDao.insert(goal.copy(title = goal.title.trim()))
        } else {
            goalDao.update(goal.copy(title = goal.title.trim()))
            goal.id
        }
    }

    suspend fun delete(goalId: Long) {
        taskRepository.detachGoal(goalId)
        goalDao.deleteById(goalId)
    }

    suspend fun setCompleted(goal: GoalEntity, completed: Boolean) {
        goalDao.update(
            goal.copy(
                completed = completed,
                completedAt = if (completed) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun addMilestone(goalId: Long, title: String, dueAt: Long? = null): Long {
        if (title.isBlank()) return 0
        return milestoneDao.insert(GoalMilestoneEntity(goalId = goalId, title = title.trim(), dueAt = dueAt))
    }

    suspend fun toggleMilestone(milestone: GoalMilestoneEntity) {
        milestoneDao.update(milestone.copy(done = !milestone.done))
    }

    suspend fun deleteMilestone(id: Long) = milestoneDao.deleteById(id)
}
