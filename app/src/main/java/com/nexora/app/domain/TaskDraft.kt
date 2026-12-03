package com.nexora.app.domain

import com.nexora.app.data.db.Priority

/** A task proposal — from AI plans or goal breakdowns — that only becomes real after the user applies it. */
data class TaskDraft(
    val title: String,
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val dueAt: Long? = null,
) {
    val priorityName: String get() = priority.name
}
