package com.nexora.app.data.backup

import androidx.room.withTransaction
import com.nexora.app.data.db.BudgetEntity
import com.nexora.app.data.db.ChecklistItem
import com.nexora.app.data.db.DebtEntity
import com.nexora.app.data.db.EventEntity
import com.nexora.app.data.db.GoalEntity
import com.nexora.app.data.db.GoalMilestoneEntity
import com.nexora.app.data.db.HabitEntity
import com.nexora.app.data.db.HabitLogEntity
import com.nexora.app.data.db.LearningItemEntity
import com.nexora.app.data.db.LifeItemEntity
import com.nexora.app.data.db.NexoraDatabase
import com.nexora.app.data.db.NoteEntity
import com.nexora.app.data.db.ProjectEntity
import com.nexora.app.data.db.ProjectMilestoneEntity
import com.nexora.app.data.db.SavingsGoalEntity
import com.nexora.app.data.db.StudySessionEntity
import com.nexora.app.data.db.TaskEntity
import com.nexora.app.data.db.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Complete local JSON backup of every user table. Import replaces the current dataset atomically.
 * No cloud is involved: the file is produced/consumed via the system document picker.
 */
class BackupRepository(private val db: NexoraDatabase) {

    suspend fun exportJson(): String {
        val root = JSONObject()
        root.put("format", "nexora-backup")
        root.put("version", 2)
        root.put("exportedAt", System.currentTimeMillis())

        val tasks = JSONArray()
        db.taskDao().let { dao ->
            com.nexora.app.util.firstValue(dao.observeAll()).forEach { t ->
                tasks.put(JSONObject().apply {
                    put("id", t.id); put("title", t.title); put("description", t.description)
                    put("priority", t.priority); put("dueAt", t.dueAt ?: JSONObject.NULL)
                    put("startAt", t.startAt ?: JSONObject.NULL); put("reminderAt", t.reminderAt ?: JSONObject.NULL)
                    put("completed", t.completed); put("completedAt", t.completedAt ?: JSONObject.NULL)
                    put("category", t.category); put("tags", t.tags)
                    put("checklist", JSONArray().apply { t.checklist.forEach { c -> put(JSONObject().put("text", c.text).put("done", c.done)) } })
                    put("recurrence", t.recurrence); put("projectId", t.projectId ?: JSONObject.NULL)
                    put("goalId", t.goalId ?: JSONObject.NULL); put("isLifeItem", t.isLifeItem)
                    put("createdAt", t.createdAt); put("updatedAt", t.updatedAt); put("archived", t.archived)
                })
            }
        }
        root.put("tasks", tasks)

        val goals = JSONArray()
        com.nexora.app.util.firstValue(db.goalDao().observeAll()).forEach { g ->
            goals.put(JSONObject().apply {
                put("id", g.id); put("title", g.title); put("description", g.description)
                put("term", g.term); put("targetDate", g.targetDate ?: JSONObject.NULL)
                put("priority", g.priority); put("category", g.category); put("completed", g.completed)
                put("completedAt", g.completedAt ?: JSONObject.NULL); put("createdAt", g.createdAt); put("archived", g.archived)
            })
        }
        root.put("goals", goals)

        val goalMilestones = JSONArray()
        com.nexora.app.util.firstValue(db.goalMilestoneDao().observeAll()).forEach { m ->
            goalMilestones.put(JSONObject().apply {
                put("id", m.id); put("goalId", m.goalId); put("title", m.title)
                put("done", m.done); put("dueAt", m.dueAt ?: JSONObject.NULL); put("createdAt", m.createdAt)
            })
        }
        root.put("goalMilestones", goalMilestones)

        val habits = JSONArray()
        com.nexora.app.util.firstValue(db.habitDao().observeAll()).forEach { h ->
            habits.put(JSONObject().apply {
                put("id", h.id); put("name", h.name); put("description", h.description)
                put("frequency", h.frequency); put("daysOfWeek", h.daysOfWeek); put("targetPerWeek", h.targetPerWeek)
                put("reminderMinuteOfDay", h.reminderMinuteOfDay ?: JSONObject.NULL)
                put("colorHex", h.colorHex); put("createdAt", h.createdAt); put("archived", h.archived)
            })
        }
        root.put("habits", habits)

        val habitLogs = JSONArray()
        com.nexora.app.util.firstValue(db.habitLogDao().observeAll()).forEach { l ->
            habitLogs.put(JSONObject().put("id", l.id).put("habitId", l.habitId).put("dateKey", l.dateKey).put("createdAt", l.createdAt))
        }
        root.put("habitLogs", habitLogs)

        val events = JSONArray()
        com.nexora.app.util.firstValue(db.eventDao().observeAll()).forEach { e ->
            events.put(JSONObject().apply {
                put("id", e.id); put("title", e.title); put("description", e.description)
                put("startAt", e.startAt); put("endAt", e.endAt); put("allDay", e.allDay)
                put("location", e.location); put("category", e.category); put("colorHex", e.colorHex)
                put("reminderMinutes", e.reminderMinutes ?: JSONObject.NULL)
                put("recurrence", e.recurrence); put("createdAt", e.createdAt)
            })
        }
        root.put("events", events)

        val transactions = JSONArray()
        com.nexora.app.util.firstValue(db.transactionDao().observeAll()).forEach { t ->
            transactions.put(JSONObject().apply {
                put("id", t.id); put("type", t.type); put("amount", t.amount); put("currency", t.currency)
                put("category", t.category); put("note", t.note); put("date", t.date)
                put("recurrence", t.recurrence); put("createdAt", t.createdAt)
            })
        }
        root.put("transactions", transactions)

        val budgets = JSONArray()
        com.nexora.app.util.firstValue(db.budgetDao().observeAll()).forEach { b ->
            budgets.put(JSONObject().apply {
                put("id", b.id); put("month", b.month); put("category", b.category)
                put("limitAmount", b.limitAmount); put("currency", b.currency); put("createdAt", b.createdAt)
            })
        }
        root.put("budgets", budgets)

        val savings = JSONArray()
        com.nexora.app.util.firstValue(db.savingsGoalDao().observeAll()).forEach { s ->
            savings.put(JSONObject().apply {
                put("id", s.id); put("name", s.name); put("targetAmount", s.targetAmount)
                put("currentAmount", s.currentAmount); put("currency", s.currency)
                put("targetDate", s.targetDate ?: JSONObject.NULL); put("createdAt", s.createdAt); put("completed", s.completed)
            })
        }
        root.put("savings", savings)

        val debts = JSONArray()
        com.nexora.app.util.firstValue(db.debtDao().observeAll()).forEach { d ->
            debts.put(JSONObject().apply {
                put("id", d.id); put("person", d.person); put("direction", d.direction)
                put("amount", d.amount); put("currency", d.currency); put("note", d.note)
                put("dueAt", d.dueAt ?: JSONObject.NULL); put("settled", d.settled); put("createdAt", d.createdAt)
            })
        }
        root.put("debts", debts)

        val notes = JSONArray()
        com.nexora.app.util.firstValue(db.noteDao().observeAll()).forEach { n ->
            notes.put(JSONObject().apply {
                put("id", n.id); put("title", n.title); put("content", n.content); put("category", n.category)
                put("tags", n.tags); put("isJournal", n.isJournal); put("isFavorite", n.isFavorite)
                put("isPinned", n.isPinned); put("mood", n.mood); put("dateKey", n.dateKey)
                put("createdAt", n.createdAt); put("updatedAt", n.updatedAt)
            })
        }
        root.put("notes", notes)

        val projects = JSONArray()
        com.nexora.app.util.firstValue(db.projectDao().observeAll()).forEach { p ->
            projects.put(JSONObject().apply {
                put("id", p.id); put("title", p.title); put("description", p.description); put("status", p.status)
                put("priority", p.priority); put("deadline", p.deadline ?: JSONObject.NULL); put("notes", p.notes)
                put("createdAt", p.createdAt); put("completedAt", p.completedAt ?: JSONObject.NULL)
            })
        }
        root.put("projects", projects)

        val projectMilestones = JSONArray()
        com.nexora.app.util.firstValue(db.projectMilestoneDao().observeAll()).forEach { m ->
            projectMilestones.put(JSONObject().apply {
                put("id", m.id); put("projectId", m.projectId); put("title", m.title)
                put("done", m.done); put("dueAt", m.dueAt ?: JSONObject.NULL); put("createdAt", m.createdAt)
            })
        }
        root.put("projectMilestones", projectMilestones)

        val learning = JSONArray()
        com.nexora.app.util.firstValue(db.learningItemDao().observeAll()).forEach { i ->
            learning.put(JSONObject().apply {
                put("id", i.id); put("title", i.title); put("type", i.type); put("author", i.author)
                put("totalUnits", i.totalUnits); put("completedUnits", i.completedUnits); put("notes", i.notes)
                put("createdAt", i.createdAt); put("completed", i.completed)
            })
        }
        root.put("learning", learning)

        val sessions = JSONArray()
        com.nexora.app.util.firstValue(db.studySessionDao().observeAll()).forEach { s ->
            sessions.put(JSONObject().apply {
                put("id", s.id); put("itemId", s.itemId); put("minutes", s.minutes); put("date", s.date); put("note", s.note)
            })
        }
        root.put("studySessions", sessions)

        val lifeItems = JSONArray()
        com.nexora.app.util.firstValue(db.lifeItemDao().observeAll()).forEach { l ->
            lifeItems.put(JSONObject().apply {
                put("id", l.id); put("title", l.title); put("type", l.type); put("note", l.note)
                put("done", l.done); put("dueAt", l.dueAt ?: JSONObject.NULL)
                put("taskId", l.taskId ?: JSONObject.NULL); put("createdAt", l.createdAt)
            })
        }
        root.put("lifeItems", lifeItems)

        return root.toString()
    }

    suspend fun importJson(raw: String): Result<Int> = runCatching {
        val root = JSONObject(raw)
        require(root.optString("format") == "nexora-backup") { "Not a NEXORA backup" }
        var imported = 0
        db.withTransaction {
            // children first so foreign-key cascade never removes imported parents
            db.taskDao().deleteAll()
            db.studySessionDao().deleteAll()
            db.learningItemDao().deleteAll()
            db.projectMilestoneDao().deleteAll()
            db.projectDao().deleteAll()
            db.noteDao().deleteAll()
            db.debtDao().deleteAll()
            db.savingsGoalDao().deleteAll()
            db.budgetDao().deleteAll()
            db.transactionDao().deleteAll()
            db.eventDao().deleteAll()
            db.habitLogDao().deleteAll()
            db.habitDao().deleteAll()
            db.goalMilestoneDao().deleteAll()
            db.goalDao().deleteAll()
            db.lifeItemDao().deleteAll()
            db.aiMessageDao().deleteAll()

            root.optJSONArray("goals")?.forEachObject { o ->
                db.goalDao().insert(GoalEntity(
                    id = o.optLong("id"), title = o.optString("title"), description = o.optString("description"),
                    term = o.optString("term", "SHORT"), targetDate = o.optLongOrNull("targetDate"),
                    priority = o.optString("priority", "MEDIUM"), category = o.optString("category"),
                    completed = o.optBoolean("completed"), completedAt = o.optLongOrNull("completedAt"),
                    createdAt = o.optLong("createdAt"), archived = o.optBoolean("archived")
                )); imported++
            }
            root.optJSONArray("goalMilestones")?.forEachObject { o ->
                db.goalMilestoneDao().insert(GoalMilestoneEntity(
                    id = o.optLong("id"), goalId = o.optLong("goalId"), title = o.optString("title"),
                    done = o.optBoolean("done"), dueAt = o.optLongOrNull("dueAt"), createdAt = o.optLong("createdAt")
                )); imported++
            }
            root.optJSONArray("projects")?.forEachObject { o ->
                db.projectDao().insert(ProjectEntity(
                    id = o.optLong("id"), title = o.optString("title"), description = o.optString("description"),
                    status = o.optString("status", "PLANNING"), priority = o.optString("priority", "MEDIUM"),
                    deadline = o.optLongOrNull("deadline"), notes = o.optString("notes"),
                    createdAt = o.optLong("createdAt"), completedAt = o.optLongOrNull("completedAt")
                )); imported++
            }
            root.optJSONArray("projectMilestones")?.forEachObject { o ->
                db.projectMilestoneDao().insert(ProjectMilestoneEntity(
                    id = o.optLong("id"), projectId = o.optLong("projectId"), title = o.optString("title"),
                    done = o.optBoolean("done"), dueAt = o.optLongOrNull("dueAt"), createdAt = o.optLong("createdAt")
                )); imported++
            }
            root.optJSONArray("habits")?.forEachObject { o ->
                db.habitDao().insert(HabitEntity(
                    id = o.optLong("id"), name = o.optString("name"), description = o.optString("description"),
                    frequency = o.optString("frequency", "DAILY"), daysOfWeek = o.optString("daysOfWeek"),
                    targetPerWeek = o.optInt("targetPerWeek", 7), reminderMinuteOfDay = o.optIntOrNull("reminderMinuteOfDay"),
                    colorHex = o.optString("colorHex", "#A855F7"), createdAt = o.optLong("createdAt"),
                    archived = o.optBoolean("archived")
                )); imported++
            }
            root.optJSONArray("habitLogs")?.forEachObject { o ->
                db.habitLogDao().insert(HabitLogEntity(
                    id = o.optLong("id"), habitId = o.optLong("habitId"), dateKey = o.optString("dateKey"),
                    createdAt = o.optLong("createdAt")
                )); imported++
            }
            root.optJSONArray("tasks")?.forEachObject { o ->
                val checklist = mutableListOf<ChecklistItem>()
                o.optJSONArray("checklist")?.forEachObject { c ->
                    checklist.add(ChecklistItem(c.optString("text"), c.optBoolean("done")))
                }
                db.taskDao().insert(TaskEntity(
                    id = o.optLong("id"), title = o.optString("title"), description = o.optString("description"),
                    priority = o.optString("priority", "MEDIUM"), dueAt = o.optLongOrNull("dueAt"),
                    startAt = o.optLongOrNull("startAt"), reminderAt = o.optLongOrNull("reminderAt"),
                    completed = o.optBoolean("completed"), completedAt = o.optLongOrNull("completedAt"),
                    category = o.optString("category"), tags = o.optString("tags"), checklist = checklist,
                    recurrence = o.optString("recurrence", "NONE"), projectId = o.optLongOrNull("projectId"),
                    goalId = o.optLongOrNull("goalId"), isLifeItem = o.optBoolean("isLifeItem"),
                    createdAt = o.optLong("createdAt"), updatedAt = o.optLong("updatedAt"), archived = o.optBoolean("archived")
                )); imported++
            }
            root.optJSONArray("events")?.forEachObject { o ->
                db.eventDao().insert(EventEntity(
                    id = o.optLong("id"), title = o.optString("title"), description = o.optString("description"),
                    startAt = o.optLong("startAt"), endAt = o.optLong("endAt"), allDay = o.optBoolean("allDay"),
                    location = o.optString("location"), category = o.optString("category"),
                    colorHex = o.optString("colorHex", "#8B5CF6"),
                    reminderMinutes = o.optIntOrNull("reminderMinutes"), recurrence = o.optString("recurrence", "NONE"),
                    createdAt = o.optLong("createdAt")
                )); imported++
            }
            root.optJSONArray("transactions")?.forEachObject { o ->
                db.transactionDao().insert(TransactionEntity(
                    id = o.optLong("id"), type = o.optString("type"), amount = o.optDouble("amount"),
                    currency = o.optString("currency"), category = o.optString("category"), note = o.optString("note"),
                    date = o.optLong("date"), recurrence = o.optString("recurrence", "NONE"), createdAt = o.optLong("createdAt")
                )); imported++
            }
            root.optJSONArray("budgets")?.forEachObject { o ->
                db.budgetDao().insert(BudgetEntity(
                    id = o.optLong("id"), month = o.optString("month"), category = o.optString("category"),
                    limitAmount = o.optDouble("limitAmount"), currency = o.optString("currency"), createdAt = o.optLong("createdAt")
                )); imported++
            }
            root.optJSONArray("savings")?.forEachObject { o ->
                db.savingsGoalDao().insert(SavingsGoalEntity(
                    id = o.optLong("id"), name = o.optString("name"), targetAmount = o.optDouble("targetAmount"),
                    currentAmount = o.optDouble("currentAmount"), currency = o.optString("currency"),
                    targetDate = o.optLongOrNull("targetDate"), createdAt = o.optLong("createdAt"), completed = o.optBoolean("completed")
                )); imported++
            }
            root.optJSONArray("debts")?.forEachObject { o ->
                db.debtDao().insert(DebtEntity(
                    id = o.optLong("id"), person = o.optString("person"), direction = o.optString("direction", "OWED_BY_ME"),
                    amount = o.optDouble("amount"), currency = o.optString("currency"), note = o.optString("note"),
                    dueAt = o.optLongOrNull("dueAt"), settled = o.optBoolean("settled"), createdAt = o.optLong("createdAt")
                )); imported++
            }
            root.optJSONArray("notes")?.forEachObject { o ->
                db.noteDao().insert(NoteEntity(
                    id = o.optLong("id"), title = o.optString("title"), content = o.optString("content"),
                    category = o.optString("category"), tags = o.optString("tags"), isJournal = o.optBoolean("isJournal"),
                    isFavorite = o.optBoolean("isFavorite"), isPinned = o.optBoolean("isPinned"), mood = o.optString("mood"),
                    dateKey = o.optString("dateKey"), createdAt = o.optLong("createdAt"), updatedAt = o.optLong("updatedAt")
                )); imported++
            }
            root.optJSONArray("learning")?.forEachObject { o ->
                db.learningItemDao().insert(LearningItemEntity(
                    id = o.optLong("id"), title = o.optString("title"), type = o.optString("type", "BOOK"),
                    author = o.optString("author"), totalUnits = o.optInt("totalUnits"), completedUnits = o.optInt("completedUnits"),
                    notes = o.optString("notes"), createdAt = o.optLong("createdAt"), completed = o.optBoolean("completed")
                )); imported++
            }
            root.optJSONArray("studySessions")?.forEachObject { o ->
                db.studySessionDao().insert(StudySessionEntity(
                    id = o.optLong("id"), itemId = o.optLong("itemId"), minutes = o.optInt("minutes"),
                    date = o.optLong("date"), note = o.optString("note")
                )); imported++
            }
            root.optJSONArray("lifeItems")?.forEachObject { o ->
                db.lifeItemDao().insert(LifeItemEntity(
                    id = o.optLong("id"), title = o.optString("title"), type = o.optString("type", "SHOPPING"),
                    note = o.optString("note"), done = o.optBoolean("done"), dueAt = o.optLongOrNull("dueAt"),
                    taskId = o.optLongOrNull("taskId"), createdAt = o.optLong("createdAt")
                )); imported++
            }
        }
        imported
    }

    suspend fun deleteAllData() {
        db.withTransaction {
            db.taskDao().deleteAll()
            db.habitLogDao().deleteAll()
            db.habitDao().deleteAll()
            db.goalMilestoneDao().deleteAll()
            db.goalDao().deleteAll()
            db.eventDao().deleteAll()
            db.transactionDao().deleteAll()
            db.budgetDao().deleteAll()
            db.savingsGoalDao().deleteAll()
            db.debtDao().deleteAll()
            db.noteDao().deleteAll()
            db.studySessionDao().deleteAll()
            db.learningItemDao().deleteAll()
            db.projectMilestoneDao().deleteAll()
            db.projectDao().deleteAll()
            db.lifeItemDao().deleteAll()
            db.aiMessageDao().deleteAll()
        }
    }
}

private inline fun JSONArray.forEachObject(block: (JSONObject) -> Unit) {
    for (i in 0 until length()) {
        optJSONObject(i)?.let(block)
    }
}

private fun JSONObject.optLongOrNull(key: String): Long? =
    if (isNull(key)) null else optLong(key).takeIf { it != 0L || has(key) }

private fun JSONObject.optIntOrNull(key: String): Int? =
    if (isNull(key)) null else optInt(key)
