package com.nexora.app.ai

import com.nexora.app.core.Dates
import com.nexora.app.data.db.Priority
import com.nexora.app.domain.TaskDraft
import java.time.LocalTime

/**
 * Converts explicit reminder commands into a task draft. It deliberately ignores questions and
 * vague sentences so the assistant never creates data unless the user clearly asks it to.
 */
object TaskCommandParser {
    private val commandWords = listOf(
        "یادم بنداز", "یادآوری کن", "یاداور کن", "کار بساز", "وظیفه بساز", "اضافه کن به کارها",
        "remind me", "create a task", "add a task", "add to tasks",
    )

    private val questionWords = listOf(
        "چی دارم", "چه کار", "کارهای امروز", "خلاصه", "نشان بده",
        "what do i have", "today's tasks", "todays tasks", "show tasks", "summary",
    )

    fun parse(prompt: String, persian: Boolean): TaskDraft? {
        val normalized = SmallTalk.normalizeDigits(prompt)
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace("\u200c", " ")
            .lowercase()
            .trim()
        if (normalized.isBlank()) return null
        if (commandWords.none(normalized::contains) || questionWords.any(normalized::contains)) return null

        val now = Dates.now()
        val date = when {
            normalized.contains("پس فردا") || normalized.contains("day after tomorrow") -> Dates.addDays(now, 2)
            normalized.contains("فردا") || normalized.contains("tomorrow") -> Dates.addDays(now, 1)
            else -> now
        }

        val time = parseTime(normalized) ?: LocalTime.of(9, 0)
        val dueAt = Dates.fromDate(Dates.toLocalDate(date), time)
        val title = cleanTitle(normalized).ifBlank {
            if (persian) "یادآوری جدید" else "New reminder"
        }.take(120)

        val priority = when {
            listOf("فوری", "خیلی مهم", "urgent").any(normalized::contains) -> Priority.URGENT
            listOf("مهم", "important").any(normalized::contains) -> Priority.HIGH
            else -> Priority.MEDIUM
        }
        return TaskDraft(
            title = title,
            description = if (persian) "ساخته‌شده توسط دستیار NEXORA" else "Created by NEXORA assistant",
            priority = priority,
            dueAt = dueAt,
        )
    }

    private fun parseTime(text: String): LocalTime? {
        val match = Regex("(?:ساعت|at)\\s*(\\d{1,2})(?:[:٫](\\d{1,2}))?").find(text) ?: return null
        var hour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
        if (text.contains("بعدازظهر") || text.contains("عصر") || text.contains("شب") || text.contains(" pm")) {
            if (hour in 1..11) hour += 12
        }
        if (text.contains("ظهر") && hour in 1..10) hour += 12
        return runCatching { LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59)) }.getOrNull()
    }

    private fun cleanTitle(text: String): String {
        var result = text
        commandWords.forEach { result = result.replace(it, "") }
        listOf("پس فردا", "فردا", "امروز", "day after tomorrow", "tomorrow", "today").forEach {
            result = result.replace(it, "")
        }
        result = result.replace(Regex("(?:ساعت|at)\\s*\\d{1,2}(?:[:٫]\\d{1,2})?(?:\\s*(?:صبح|ظهر|بعدازظهر|عصر|شب|am|pm))?"), "")
        listOf("فوری", "خیلی مهم", "مهم", "urgent", "important").forEach { result = result.replace(it, "") }
        return result.trim(' ', '،', ',', '.', '!', '؟', '?', ':')
    }
}
