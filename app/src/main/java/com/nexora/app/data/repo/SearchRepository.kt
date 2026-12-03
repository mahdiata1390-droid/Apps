package com.nexora.app.data.repo

import com.nexora.app.data.db.NexoraDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

data class SearchResult(
    val type: String,
    val id: Long,
    val title: String,
    val subtitle: String,
    val timestamp: Long,
)

class SearchRepository(private val db: NexoraDatabase) {
    fun search(query: String): Flow<List<SearchResult>> {
        val q = query.trim()
        if (q.length < 1) return flowOf(emptyList())
        fun matches(text: String) = text.contains(q, ignoreCase = true)

        val tasks = db.taskDao().observeAll().map { list ->
            list.filter { matches(it.title) || matches(it.description) || matches(it.tags) || matches(it.category) }
                .map { SearchResult("task", it.id, it.title, it.description.ifBlank { it.category }, it.createdAt) }
        }
        val goals = db.goalDao().observeAll().map { list ->
            list.filter { matches(it.title) || matches(it.description) }
                .map { SearchResult("goal", it.id, it.title, it.description, it.createdAt) }
        }
        val habits = db.habitDao().observeAll().map { list ->
            list.filter { matches(it.name) || matches(it.description) }
                .map { SearchResult("habit", it.id, it.name, it.description, it.createdAt) }
        }
        val notes = db.noteDao().observeAll().map { list ->
            list.filter { matches(it.title) || matches(it.content) || matches(it.tags) }
                .map {
                    SearchResult(
                        if (it.isJournal) "journal" else "note",
                        it.id,
                        it.title.ifBlank { it.content.take(48) },
                        it.content.take(120),
                        it.updatedAt
                    )
                }
        }
        val projects = db.projectDao().observeAll().map { list ->
            list.filter { matches(it.title) || matches(it.description) }
                .map { SearchResult("project", it.id, it.title, it.description, it.createdAt) }
        }
        val events = db.eventDao().observeAll().map { list ->
            list.filter { matches(it.title) || matches(it.description) || matches(it.location) }
                .map { SearchResult("event", it.id, it.title, it.description.ifBlank { it.location }, it.startAt) }
        }
        val transactions = db.transactionDao().observeAll().map { list ->
            list.filter { matches(it.category) || matches(it.note) }
                .map { SearchResult("transaction", it.id, "${it.category} · ${it.amount}", it.note, it.date) }
        }
        val learning = db.learningItemDao().observeAll().map { list ->
            list.filter { matches(it.title) || matches(it.author) || matches(it.notes) }
                .map { SearchResult("learning", it.id, it.title, it.author, it.createdAt) }
        }

        val sources: List<Flow<List<SearchResult>>> =
            listOf(tasks, goals, habits, notes, projects, events, transactions, learning)
        return combine(sources) { results: Array<List<SearchResult>> ->
            results.flatMap { it }.sortedByDescending { it.timestamp }
        }
    }
}
