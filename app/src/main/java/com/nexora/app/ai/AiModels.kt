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

data class AssistantAction(
    val id: String,
    val title: String,
    val description: String,
    val kind: String,
    val drafts: List<com.nexora.app.domain.TaskDraft> = emptyList(),
)

data class AssistantReply(
    val text: String,
    val actions: List<AssistantAction> = emptyList(),
    val fromCloud: Boolean = false,
    val error: Boolean = false,
)

data class AssistantSnapshot(
    val tasks: List<TaskEntity> = emptyList(),
    val events: List<EventEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val learning: List<LearningItemEntity> = emptyList(),
    val studySessions: List<StudySessionEntity> = emptyList(),
)

object ActionKind {
    const val ADD_TASKS = "ADD_TASKS"
    const val RESCHEDULE_OVERDUE = "RESCHEDULE_OVERDUE"
}
