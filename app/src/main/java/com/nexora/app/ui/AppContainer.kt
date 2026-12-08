package com.nexora.app.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.nexora.app.NexoraApp
import com.nexora.app.data.backup.BackupRepository
import com.nexora.app.data.db.*
import com.nexora.app.data.prefs.SettingsRepository
import com.nexora.app.data.repo.*
import com.nexora.app.notifications.ReminderScheduler

class AppContainer(app: NexoraApp) {
    val settings: SettingsRepository = app.settings
    val reminders: ReminderScheduler = app.reminders

    val taskDao: TaskDao = app.database.taskDao()
    val goalDao: GoalDao = app.database.goalDao()
    val goalMilestoneDao: GoalMilestoneDao = app.database.goalMilestoneDao()
    val habitDao: HabitDao = app.database.habitDao()
    val habitLogDao: HabitLogDao = app.database.habitLogDao()
    val eventDao: EventDao = app.database.eventDao()
    val transactionDao: TransactionDao = app.database.transactionDao()
    val budgetDao: BudgetDao = app.database.budgetDao()
    val savingsGoalDao: SavingsGoalDao = app.database.savingsGoalDao()
    val debtDao: DebtDao = app.database.debtDao()
    val noteDao: NoteDao = app.database.noteDao()
    val projectDao: ProjectDao = app.database.projectDao()
    val projectMilestoneDao: ProjectMilestoneDao = app.database.projectMilestoneDao()
    val learningItemDao: LearningItemDao = app.database.learningItemDao()
    val studySessionDao: StudySessionDao = app.database.studySessionDao()
    val lifeItemDao: LifeItemDao = app.database.lifeItemDao()
    val aiMessageDao: AiMessageDao = app.database.aiMessageDao()
    val workoutDao: WorkoutDao = app.database.workoutDao()

    val tasks = TaskRepository(taskDao, app.reminders)
    val goals = GoalRepository(goalDao, goalMilestoneDao, tasks)
    val habits = HabitRepository(habitDao, habitLogDao, app.reminders)
    val calendar = CalendarRepository(eventDao, app.reminders)
    val finance = FinanceRepository(transactionDao, budgetDao, savingsGoalDao, debtDao)
    val notes = NoteRepository(noteDao)
    val projects = ProjectRepository(projectDao, projectMilestoneDao, tasks)
    val learning = LearningRepository(learningItemDao, studySessionDao)
    val life = LifeRepository(lifeItemDao, tasks)
    val workouts = WorkoutRepository(workoutDao)
    val search = SearchRepository(app.database)
    val backup = BackupRepository(app.database)
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> { error("AppContainer not provided") }

object Route {
    const val DASHBOARD = "dashboard"
    const val TASKS = "tasks"
    const val CALENDAR = "calendar"
    const val ASSISTANT = "assistant"
    const val MORE = "more"
    const val GOALS = "goals"
    const val GOAL_DETAIL = "goal/{id}"
    const val HABITS = "habits"
    const val FINANCE = "finance"
    const val FITNESS = "fitness"
    const val NOTES = "notes"
    const val NOTE_EDITOR = "note/{id}"
    const val JOURNAL = "journal"
    const val JOURNAL_EDITOR = "journal/{id}"
    const val PROJECTS = "projects"
    const val PROJECT_DETAIL = "project/{id}"
    const val LEARNING = "learning"
    const val LIFE = "life"
    const val ANALYTICS = "analytics"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
    const val PROFILE = "profile"
    const val SEARCH = "search"

    fun goal(id: Long) = "goal/$id"
    fun note(id: Long) = "note/$id"
    fun journal(id: Long) = "journal/$id"
    fun project(id: Long) = "project/$id"
}
