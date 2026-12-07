package com.nexora.app.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.nexora.app.NexoraApp
import com.nexora.app.data.backup.BackupRepository
import com.nexora.app.data.db.AiMessageDao
import com.nexora.app.data.db.BudgetDao
import com.nexora.app.data.db.DebtDao
import com.nexora.app.data.db.EventDao
import com.nexora.app.data.db.GoalDao
import com.nexora.app.data.db.GoalMilestoneDao
import com.nexora.app.data.db.HabitDao
import com.nexora.app.data.db.HabitLogDao
import com.nexora.app.data.db.LearningItemDao
import com.nexora.app.data.db.LifeItemDao
import com.nexora.app.data.db.NoteDao
import com.nexora.app.data.db.ProjectDao
import com.nexora.app.data.db.ProjectMilestoneDao
import com.nexora.app.data.db.SavingsGoalDao
import com.nexora.app.data.db.StudySessionDao
import com.nexora.app.data.db.TaskDao
import com.nexora.app.data.db.TransactionDao
import com.nexora.app.data.prefs.SettingsRepository
import com.nexora.app.data.repo.CalendarRepository
import com.nexora.app.data.repo.FinanceRepository
import com.nexora.app.data.repo.GoalRepository
import com.nexora.app.data.repo.HabitRepository
import com.nexora.app.data.repo.LearningRepository
import com.nexora.app.data.repo.LifeRepository
import com.nexora.app.data.repo.NoteRepository
import com.nexora.app.data.repo.ProjectRepository
import com.nexora.app.data.repo.SearchRepository
import com.nexora.app.data.repo.TaskRepository
import com.nexora.app.notifications.ReminderScheduler

/**
 * Single composition root for the whole app: repositories are created once and shared by every
 * screen, so all modules read and write the same Room database and the same preferences.
 */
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

    val tasks = TaskRepository(taskDao, app.reminders)
    val goals = GoalRepository(goalDao, goalMilestoneDao, tasks)
    val habits = HabitRepository(habitDao, habitLogDao, app.reminders)
    val calendar = CalendarRepository(eventDao, app.reminders)
    val finance = FinanceRepository(transactionDao, budgetDao, savingsGoalDao, debtDao)
    val notes = NoteRepository(noteDao)
    val projects = ProjectRepository(projectDao, projectMilestoneDao, tasks)
    val learning = LearningRepository(learningItemDao, studySessionDao)
    val life = LifeRepository(lifeItemDao, tasks)
    val search = SearchRepository(app.database)
    val backup = BackupRepository(app.database)
}

/** Available to every screen so editors can persist without threading the container through. */
val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer not provided")
}

/** Navigation destinations. Detail routes take a single id argument. */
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
