package com.nexora.app.ai

import com.nexora.app.core.Dates
import com.nexora.app.data.db.GoalTerm
import com.nexora.app.data.db.Priority
import java.time.LocalTime

data class EventDraft(
    val title: String,
    val startAt: Long,
    val endAt: Long,
    val reminderMinutes: Int? = 10,
)

data class GoalDraft(
    val title: String,
    val targetDate: Long? = null,
    val priority: String = Priority.MEDIUM.name,
    val term: String = GoalTerm.SHORT.name,
)

/** Conservative offline parser. It only returns drafts for explicit create/add commands. */
object PlanningCommandParser {
    private fun normalize(value: String): String = SmallTalk.normalizeDigits(value)
        .replace('ي', 'ی').replace('ك', 'ک').replace("\u200c", " ").lowercase().trim()

    fun parseEvent(prompt: String, persian: Boolean): EventDraft? {
        val text = normalize(prompt)
        val command = listOf("جلسه بگذار", "رویداد بساز", "قرار بگذار", "به تقویم اضافه کن", "create event", "add event", "schedule meeting")
        if (command.none(text::contains)) return null
        val date = parseDate(text)
        val time = parseTime(text) ?: LocalTime.of(9, 0)
        val duration = Regex("(\\d{1,3})\\s*(?:دقیقه|minutes?|min)").find(text)?.groupValues?.get(1)?.toLongOrNull() ?: 60L
        val start = Dates.fromDate(Dates.toLocalDate(date), time)
        val title = clean(text, command).ifBlank { if (persian) "رویداد جدید" else "New event" }.take(120)
        return EventDraft(title, start, start + duration.coerceIn(15, 720) * 60_000L)
    }

    fun parseGoal(prompt: String, persian: Boolean): GoalDraft? {
        val text = normalize(prompt)
        val command = listOf("هدف بساز", "هدفم اینه", "هدف من", "به اهداف اضافه کن", "create goal", "add goal", "my goal is")
        if (command.none(text::contains)) return null
        val target = when {
            text.contains("تا فردا") || text.contains("by tomorrow") -> Dates.addDays(Dates.now(), 1)
            text.contains("تا هفته بعد") || text.contains("by next week") -> Dates.addDays(Dates.now(), 7)
            text.contains("تا ماه بعد") || text.contains("by next month") -> Dates.addDays(Dates.now(), 30)
            else -> null
        }
        val priority = if (listOf("مهم", "فوری", "important", "urgent").any(text::contains)) Priority.HIGH.name else Priority.MEDIUM.name
        val title = clean(text, command + listOf("تا فردا", "تا هفته بعد", "تا ماه بعد", "by tomorrow", "by next week", "by next month", "مهم", "فوری", "important", "urgent"))
            .ifBlank { if (persian) "هدف جدید" else "New goal" }.take(120)
        return GoalDraft(title, target, priority, if (target == null || target - Dates.now() <= 90L * 86_400_000L) GoalTerm.SHORT.name else GoalTerm.LONG.name)
    }

    private fun parseDate(text: String): Long = when {
        text.contains("پس فردا") || text.contains("day after tomorrow") -> Dates.addDays(Dates.now(), 2)
        text.contains("فردا") || text.contains("tomorrow") -> Dates.addDays(Dates.now(), 1)
        else -> Dates.now()
    }

    private fun parseTime(text: String): LocalTime? {
        val m = Regex("(?:ساعت|at)\\s*(\\d{1,2})(?:[:٫](\\d{1,2}))?").find(text) ?: return null
        var hour = m.groupValues[1].toIntOrNull() ?: return null
        val minute = m.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
        if (listOf("عصر", "شب", "بعدازظهر", " pm").any(text::contains) && hour in 1..11) hour += 12
        return runCatching { LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59)) }.getOrNull()
    }

    private fun clean(text: String, words: List<String>): String {
        var result = text
        words.sortedByDescending { it.length }.forEach { result = result.replace(it, "") }
        listOf("امروز", "فردا", "پس فردا", "today", "tomorrow", "day after tomorrow").forEach { result = result.replace(it, "") }
        result = result.replace(Regex("(?:ساعت|at)\\s*\\d{1,2}(?:[:٫]\\d{1,2})?(?:\\s*(?:صبح|ظهر|بعدازظهر|عصر|شب|am|pm))?"), "")
        result = result.replace(Regex("\\d{1,3}\\s*(?:دقیقه|minutes?|min)"), "")
        return result.trim(' ', '،', ',', '.', '!', '؟', '?', ':')
    }
}
