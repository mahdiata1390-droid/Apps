package com.nexora.app.ai

import com.nexora.app.data.db.EventEntity
import com.nexora.app.data.db.GoalEntity
import com.nexora.app.data.db.HabitEntity
import com.nexora.app.data.db.HabitLogEntity
import com.nexora.app.data.db.LearningItemEntity
import com.nexora.app.data.db.NoteEntity
import com.nexora.app.data.db.ProjectEntity
import com.nexora.app.data.db.StudySessionEntity
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.data.db.TransactionEntity

/** Proposed entries are never written until the user confirms the action. */
data class TransactionDraft(val income: Boolean, val amount: Double, val category: String, val note: String = "")
data class WorkoutDraft(val title: String, val type: String, val minutes: Int, val note: String = "")

data class AssistantAction(
    val id: String,
    val title: String,
    val description: String,
    val kind: String,
    val drafts: List<com.nexora.app.domain.TaskDraft> = emptyList(),
    val transactions: List<TransactionDraft> = emptyList(),
    val workouts: List<WorkoutDraft> = emptyList(),
    val events: List<EventDraft> = emptyList(),
    val goals: List<GoalDraft> = emptyList(),
)

data class AssistantReply(val text: String, val actions: List<AssistantAction> = emptyList(), val fromCloud: Boolean = false, val error: Boolean = false)

data class AssistantSnapshot(
    val tasks: List<TaskEntity> = emptyList(), val events: List<EventEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(), val habitLogs: List<HabitLogEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(), val transactions: List<TransactionEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(), val projects: List<ProjectEntity> = emptyList(),
    val learning: List<LearningItemEntity> = emptyList(), val studySessions: List<StudySessionEntity> = emptyList(),
)

object ActionKind {
    const val ADD_TASKS = "ADD_TASKS"
    const val RESCHEDULE_OVERDUE = "RESCHEDULE_OVERDUE"
    const val ADD_TRANSACTION = "ADD_TRANSACTION"
    const val ADD_WORKOUT = "ADD_WORKOUT"
    const val ADD_EVENT = "ADD_EVENT"
    const val ADD_GOAL = "ADD_GOAL"
}
