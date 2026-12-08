package com.nexora.app.ai

import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.Priority
import com.nexora.app.domain.Analytics
import com.nexora.app.domain.TaskDraft
import java.time.LocalTime

/** On-device assistant. It only uses stored app data and proposes writes for confirmation. */
class LocalAssistant(
    private val snapshot: AssistantSnapshot,
    private val persian: Boolean,
    private val simpleMode: Boolean = false,
    private val profileName: String = "",
) {
    private fun t(en: String, fa: String) = if (persian) fa else en
    private val now = System.currentTimeMillis()
    private val todayStart = Dates.todayStart()
    private val todayEnd = Dates.endOfDay(now)
    private val openTasks = snapshot.tasks.filter { !it.completed && !it.archived }
    private val todayTasks = openTasks.filter { it.dueAt != null && it.dueAt in todayStart..todayEnd }
    private val overdueTasks = openTasks.filter { it.dueAt != null && it.dueAt < todayStart }
    private val todayEvents = snapshot.events.filter { it.startAt in todayStart..todayEnd }.sortedBy { it.startAt }

    fun answer(prompt: String): AssistantReply {
        SmallTalk.parseTransaction(prompt, persian)?.let { draft ->
            val type = if (draft.income) t("income", "درآمد") else t("expense", "هزینه")
            val currency = snapshot.transactions.lastOrNull()?.currency ?: "IRT"
            return AssistantReply(
                text = t(
                    "I understood ${Fmt.money(draft.amount, currency, false)} as $type in ${draft.category}. Review and confirm below.",
                    "${Fmt.money(draft.amount, currency, true)} را به‌عنوان $type در دسته «${draft.category}» فهمیدم. پایین بررسی و تأیید کنید."
                ),
                actions = listOf(
                    AssistantAction(
                        id = "transaction-${System.currentTimeMillis()}",
                        title = t("Save $type", "ثبت $type"),
                        description = "${Fmt.money(draft.amount, currency, persian)} · ${draft.category}",
                        kind = ActionKind.ADD_TRANSACTION,
                        transactions = listOf(draft),
                    )
                )
            )
        }
        SmallTalk.reply(prompt, persian, simpleMode, profileName)?.let { return AssistantReply(it) }

        val p = prompt.lowercase()
        return when {
            has(p, "organizeday", "organize my day", "plan my day", "روزم", "برنامه امروز", "منظم") -> organizeDay()
            has(p, "weeklyplan", "weekly plan", "week plan", "برنامه هفتگی", "هفته") && has(p, "plan", "برنامه", "بساز") -> weeklyPlan()
            has(p, "overdue", "عقب", "گذشته از مهلت") -> overdue()
            has(p, "productiv", "بهره‌وری", "productivity") -> productivity()
            has(p, "goal", "هدف", "اهداف") -> goals()
            has(p, "financ", "money", "spend", "budget", "مالی", "هزینه", "بودجه") -> finances()
            has(p, "conflict", "overlap", "تداخل", "هم‌زمان") -> conflicts()
            has(p, "summar", "week in review", "خلاصه", "مرور هفته") && has(p, "note", "یادداشت", "journal") -> notesSummary()
            has(p, "summar", "خلاصه", "هفته", "week") -> weekSummary()
            has(p, "note", "یادداشت", "journal", "دفتر") -> notesSummary()
            has(p, "free time", "slot", "وقت آزاد", "زمان آزاد") -> freeSlots()
            else -> fallback(prompt)
        }
    }

    private fun has(text: String, vararg needles: String) = needles.any { text.contains(it, ignoreCase = true) }

    private fun organizeDay(): AssistantReply {
        if (todayTasks.isEmpty() && todayEvents.isEmpty() && overdueTasks.isEmpty()) return AssistantReply(t("Nothing is scheduled today and nothing is overdue. Tell me what you want to move forward.", "برای امروز چیزی ثبت نشده و کاری هم عقب‌افتاده نیست. بگویید چه چیزی را می‌خواهید پیش ببرید."))
        val sorted = todayTasks.sortedWith(compareBy({ priorityRank(it.priority) }, { it.dueAt ?: Long.MAX_VALUE }))
        val drafts = buildDayDrafts(sorted)
        val text = buildString {
            appendLine(t("Today, from your saved data:", "امروز، بر اساس اطلاعات ذخیره‌شده:"))
            todayEvents.forEach { appendLine("• ${Fmt.time(it.startAt, persian)} · ${it.title}") }
            sorted.forEach { appendLine("• ${it.title}${it.dueAt?.let { d -> " · ${Fmt.time(d, persian)}" } ?: ""}") }
            if (overdueTasks.isNotEmpty()) appendLine(t("• ${overdueTasks.size} overdue task(s)", "• ${overdueTasks.size} کار عقب‌افتاده"))
            if (drafts.isNotEmpty()) append(t("I prepared a suggested focus plan below.", "یک برنامه تمرکز پیشنهادی پایین آماده کرده‌ام."))
        }
        val actions = if (drafts.isEmpty()) emptyList() else listOf(AssistantAction("day-plan", t("Add suggested plan", "افزودن برنامه پیشنهادی"), t("${drafts.size} scheduled tasks", "${drafts.size} کار زمان‌بندی‌شده"), ActionKind.ADD_TASKS, drafts))
        return AssistantReply(text.trim(), actions)
    }

    private fun buildDayDrafts(tasks: List<com.nexora.app.data.db.TaskEntity>): List<TaskDraft> {
        var cursor = Dates.toLocalDateTime(now).withSecond(0).withNano(0).plusMinutes(15)
        val end = Dates.toLocalDate(now).atTime(21, 0)
        return (tasks + overdueTasks).distinctBy { it.id }.take(6).mapNotNull { task ->
            if (cursor.plusMinutes(45).isAfter(end)) return@mapNotNull null
            val start = cursor
            cursor = cursor.plusHours(1)
            TaskDraft(task.title, t("Suggested focus block", "بلوک تمرکز پیشنهادی"), runCatching { Priority.valueOf(task.priority) }.getOrDefault(Priority.MEDIUM), Dates.fromDate(start.toLocalDate(), start.toLocalTime()))
        }
    }

    private fun weeklyPlan(): AssistantReply {
        val unscheduled = openTasks.filter { it.dueAt == null }.take(12)
        if (unscheduled.isEmpty()) return AssistantReply(t("Every open task already has a date. No new schedule is needed.", "همه کارهای باز تاریخ دارند و زمان‌بندی تازه‌ای لازم نیست."))
        val drafts = unscheduled.mapIndexed { index, task ->
            val day = Dates.addDays(todayStart, (index % 7).toLong())
            TaskDraft(task.title, t("Suggested weekly placement", "جای پیشنهادی در هفته"), runCatching { Priority.valueOf(task.priority) }.getOrDefault(Priority.MEDIUM), Dates.fromDate(Dates.toLocalDate(day), LocalTime.of(10, 0)))
        }
        return AssistantReply(t("I distributed ${drafts.size} undated tasks across the next week. Review before applying.", "${drafts.size} کار بدون تاریخ را در هفته آینده پخش کردم. پیش از اعمال بررسی کنید."), listOf(AssistantAction("weekly-plan", t("Apply weekly plan", "اعمال برنامه هفتگی"), t("${drafts.size} tasks get dates", "${drafts.size} کار تاریخ می‌گیرند"), ActionKind.ADD_TASKS, drafts)))
    }

    private fun overdue(): AssistantReply {
        if (overdueTasks.isEmpty()) return AssistantReply(t("Nothing is overdue.", "هیچ کاری عقب نیفتاده است."))
        val text = buildString {
            appendLine(t("${overdueTasks.size} overdue task(s):", "${overdueTasks.size} کار عقب‌افتاده:"))
            overdueTasks.take(10).forEach { appendLine("• ${it.title} · ${Fmt.date(it.dueAt!!, persian)}") }
        }
        return AssistantReply(text.trim(), listOf(AssistantAction("reschedule-overdue", t("Move to today", "انتقال به امروز"), t("Keeps time of day", "ساعت اصلی حفظ می‌شود"), ActionKind.RESCHEDULE_OVERDUE)))
    }

    private fun productivity(): AssistantReply {
        val weekStart = todayStart - 6L * 86_400_000
        val done = snapshot.tasks.count { it.completed && (it.completedAt ?: 0) in weekStart..now }
        val consistency = Analytics.habitConsistency(snapshot.habits, snapshot.habitLogs)
        return AssistantReply(t("Last 7 days: $done tasks completed, ${openTasks.size} open, ${overdueTasks.size} overdue. Habit consistency: ${(consistency * 100).toInt()}%.", "۷ روز گذشته: $done کار تکمیل‌شده، ${openTasks.size} کار باز و ${overdueTasks.size} عقب‌افتاده. پایداری عادت‌ها: ${(consistency * 100).toInt()}٪."))
    }

    private fun goals(): AssistantReply {
        val active = snapshot.goals.filter { !it.completed }
        if (active.isEmpty()) return AssistantReply(t("No active goals are stored.", "هدف فعالی ذخیره نشده است."))
        return AssistantReply(buildString { appendLine(t("Active goals:", "اهداف فعال:")); active.take(8).forEach { appendLine("• ${it.title}${it.targetDate?.let { d -> " · ${Fmt.date(d, persian)}" } ?: ""}") } }.trim())
    }

    private fun finances(): AssistantReply {
        val monthStart = Dates.fromDate(Dates.toLocalDate(now).withDayOfMonth(1))
        val summary = Analytics.financeSummary(snapshot.transactions, monthStart, now)
        if (summary.transactionCount == 0) return AssistantReply(t("No transactions are recorded this month. You can say: I earned 500, or I spent 200 on food.", "این ماه تراکنشی ثبت نشده. می‌توانید بگویید: «۵۰۰ هزار تومان درآمد داشتم» یا «۲۰۰ هزار تومان برای غذا خرج کردم»."))
        val currency = snapshot.transactions.lastOrNull()?.currency ?: "IRT"
        return AssistantReply(t("This month: income ${Fmt.money(summary.income, currency, false)}, expenses ${Fmt.money(summary.expense, currency, false)}, net ${Fmt.money(summary.balance, currency, false)}.", "این ماه: درآمد ${Fmt.money(summary.income, currency, true)}، هزینه ${Fmt.money(summary.expense, currency, true)} و خالص ${Fmt.money(summary.balance, currency, true)}."))
    }

    private fun conflicts(): AssistantReply {
        val upcoming = snapshot.events.filter { it.startAt in now..(now + 14L * 86_400_000) }.sortedBy { it.startAt }
        val clashes = upcoming.indices.flatMap { i -> (i + 1 until upcoming.size).mapNotNull { j -> if (upcoming[i].startAt < upcoming[j].endAt && upcoming[j].startAt < upcoming[i].endAt) upcoming[i] to upcoming[j] else null } }
        if (clashes.isEmpty()) return AssistantReply(t("No overlapping events in the next 14 days.", "در ۱۴ روز آینده تداخل زمانی ندارید."))
        return AssistantReply(buildString { appendLine(t("Calendar conflicts:", "تداخل‌های تقویم:")); clashes.take(6).forEach { appendLine("• ${it.first.title} ↔ ${it.second.title}") } }.trim())
    }

    private fun weekSummary(): AssistantReply {
        val weekStart = todayStart - 6L * 86_400_000
        val done = snapshot.tasks.count { it.completed && (it.completedAt ?: 0) in weekStart..now }
        val events = snapshot.events.count { it.startAt in weekStart..now }
        return AssistantReply(t("Your week: $done tasks completed, $events events, ${snapshot.habitLogs.size} recorded habit check-ins.", "هفته شما: $done کار تکمیل‌شده، $events رویداد و ${snapshot.habitLogs.size} ثبت عادت."))
    }

    private fun notesSummary(): AssistantReply {
        if (snapshot.notes.isEmpty()) return AssistantReply(t("There are no notes to summarize.", "یادداشتی برای خلاصه‌کردن وجود ندارد."))
        return AssistantReply(buildString { appendLine(t("Recent notes:", "یادداشت‌های اخیر:")); snapshot.notes.sortedByDescending { it.updatedAt }.take(5).forEach { appendLine("• ${it.title.ifBlank { t("Untitled", "بدون عنوان") }} · ${it.content.replace("\n", " ").take(80)}") } }.trim())
    }

    private fun freeSlots(): AssistantReply {
        val upcoming = snapshot.events.filter { it.endAt > now }.sortedBy { it.startAt }
        var cursor = Dates.toLocalDateTime(now).plusMinutes(30)
        val slots = mutableListOf<Long>()
        repeat(48) {
            val start = Dates.fromDate(cursor.toLocalDate(), cursor.toLocalTime())
            val end = start + 3_600_000
            if (upcoming.none { it.startAt < end && start < it.endAt } && cursor.hour in 8..19) slots += start
            cursor = cursor.plusMinutes(30)
        }
        return AssistantReply(buildString { appendLine(t("Available one-hour slots:", "زمان‌های آزاد یک‌ساعته:")); slots.take(5).forEach { appendLine("• ${Fmt.date(it, persian, false)} · ${Fmt.time(it, persian)}") } }.trim())
    }

    private fun fallback(prompt: String): AssistantReply = AssistantReply(t("I did not understand “${prompt.take(50)}”. Try asking about today, overdue tasks, finances, goals, free time, or tell me an income/expense to save.", "درخواست «${prompt.take(50)}» را متوجه نشدم. درباره امروز، کارهای عقب‌افتاده، مالی، اهداف یا وقت آزاد بپرسید، یا یک درآمد/هزینه برای ثبت بگویید."))
    private fun priorityRank(value: String) = when (value) { Priority.URGENT.name -> 0; Priority.HIGH.name -> 1; Priority.MEDIUM.name -> 2; else -> 3 }
}
