package com.nexora.app.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Every enum is persisted as its name so schema stays stable across app versions. */
enum class Priority { LOW, MEDIUM, HIGH, URGENT }
enum class Recurrence { NONE, DAILY, WEEKLY, MONTHLY }
enum class GoalTerm { SHORT, LONG }
enum class HabitFrequency { DAILY, WEEKLY, CUSTOM }
enum class ProjectStatus { PLANNING, ACTIVE, ON_HOLD, COMPLETED }
enum class FinanceType { INCOME, EXPENSE }
enum class DebtDirection { OWED_BY_ME, OWED_TO_ME }
enum class LearningType { BOOK, COURSE }
enum class LifeType { SHOPPING, ERRAND, FREE_TIME, ROUTINE, ACTIVITY }

data class ChecklistItem(val text: String, val done: Boolean = false)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val priority: String = Priority.MEDIUM.name,
    val dueAt: Long? = null,
    val startAt: Long? = null,
    val reminderAt: Long? = null,
    val completed: Boolean = false,
    val completedAt: Long? = null,
    val category: String = "",
    val tags: String = "",
    val checklist: List<ChecklistItem> = emptyList(),
    val recurrence: String = Recurrence.NONE.name,
    val projectId: Long? = null,
    val goalId: Long? = null,
    val isLifeItem: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val archived: Boolean = false,
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val term: String = GoalTerm.SHORT.name,
    val targetDate: Long? = null,
    val priority: String = Priority.MEDIUM.name,
    val category: String = "",
    val completed: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val archived: Boolean = false,
)

@Entity(
    tableName = "goal_milestones",
    foreignKeys = [ForeignKey(entity = GoalEntity::class, parentColumns = ["id"], childColumns = ["goalId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("goalId")]
)
data class GoalMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val title: String,
    val done: Boolean = false,
    val dueAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val frequency: String = HabitFrequency.DAILY.name,
    val daysOfWeek: String = "",
    val targetPerWeek: Int = 7,
    val reminderMinuteOfDay: Int? = null,
    val colorHex: String = "#A855F7",
    val createdAt: Long = System.currentTimeMillis(),
    val archived: Boolean = false,
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [ForeignKey(entity = HabitEntity::class, parentColumns = ["id"], childColumns = ["habitId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["habitId", "dateKey"], unique = true)]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "events", indices = [Index("startAt")])
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val startAt: Long,
    val endAt: Long,
    val allDay: Boolean = false,
    val location: String = "",
    val category: String = "",
    val colorHex: String = "#8B5CF6",
    val reminderMinutes: Int? = 10,
    val recurrence: String = Recurrence.NONE.name,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "transactions", indices = [Index("date")])
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val note: String = "",
    val date: Long,
    val recurrence: String = Recurrence.NONE.name,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "budgets", indices = [Index(value = ["month", "category"], unique = true)])
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val month: String,
    val category: String = "",
    val limitAmount: Double,
    val currency: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val currency: String,
    val targetDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completed: Boolean = false,
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val person: String,
    val direction: String,
    val amount: Double,
    val currency: String,
    val note: String = "",
    val dueAt: Long? = null,
    val settled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notes", indices = [Index("updatedAt")])
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String = "",
    val category: String = "",
    val tags: String = "",
    val isJournal: Boolean = false,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val mood: String = "",
    val dateKey: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val status: String = ProjectStatus.PLANNING.name,
    val priority: String = Priority.MEDIUM.name,
    val deadline: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
)

@Entity(
    tableName = "project_milestones",
    foreignKeys = [ForeignKey(entity = ProjectEntity::class, parentColumns = ["id"], childColumns = ["projectId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("projectId")]
)
data class ProjectMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val done: Boolean = false,
    val dueAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "learning_items")
data class LearningItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String = LearningType.BOOK.name,
    val author: String = "",
    val totalUnits: Int = 0,
    val completedUnits: Int = 0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val completed: Boolean = false,
)

@Entity(
    tableName = "study_sessions",
    foreignKeys = [ForeignKey(entity = LearningItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("itemId")]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val minutes: Int,
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
)

@Entity(tableName = "life_items")
data class LifeItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String = LifeType.SHOPPING.name,
    val note: String = "",
    val done: Boolean = false,
    val dueAt: Long? = null,
    val taskId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "ai_messages")
data class AiMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val fromCloud: Boolean = false,
)
