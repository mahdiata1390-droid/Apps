package com.nexora.app.ai

import com.nexora.app.core.Dates
import com.nexora.app.core.Fmt
import com.nexora.app.data.db.DebtDirection
import com.nexora.app.data.db.FinanceType
import com.nexora.app.data.db.Priority
import com.nexora.app.data.db.Recurrence
import com.nexora.app.domain.Analytics
import com.nexora.app.domain.Habits
import com.nexora.app.domain.TaskDraft
import java.time.LocalTime

/**
 * On-device assistant. Every number and item comes from the user's stored data.
 * Anything forward-looking is explicitly labelled as a suggestion or estimate.
 * It never claims an action happened — actions are returned as proposals for the user to apply.
 */
class LocalAssistant(private val snapshot: AssistantSnapshot, private val persian: Boolean) {

    private fun t(en: String, fa: String) = if (persian) fa else en

    private val now = System.currentTimeMillis()
    private val todayStart = Dates.todayStart()
    private val todayEnd = Dates.endOfDay(now)

    private val openTasks = snapshot.tasks.filter { !it.completed && !it.archived }
    private val todayTasks = openTasks.filter { it.dueAt != null && it.dueAt in todayStart..todayEnd }
    private val overdueTasks = openTasks.filter { it.dueAt != null && it.dueAt < todayStart }
    private val todayEvents = snapshot.events.filter { it.startAt in todayStart..todayEnd }.sortedBy { it.startAt }

    fun answer(prompt: String): AssistantReply {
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
            has(p, "hello", "hi ", "سلام", "help", "کمک") -> capabilities()
            else -> fallback(prompt)
        }
    }

    private fun has(text: String, vararg needles: String) = needles.any { text.contains(it, ignoreCase = true) }

    private fun organizeDay(): AssistantReply {
        if (todayTasks.isEmpty() && todayEvents.isEmpty() && overdueTasks.isEmpty()) {
            return AssistantReply(
                t(
                    "You have no tasks or events scheduled for today, and nothing overdue. Tell me what you want to move forward and I'll propose concrete steps you can add.",
                    "برای امروز کار یا رویدادی ثبت نشده و چیزی هم عقب‌افتاده نیست. بگویید چه چیزی را می‌خواهید پیش ببرید تا گام‌های مشخص پیشنهاد کنم."
                )
            )
        }
        val sb = StringBuilder()
        val prioRank = mapOf(Priority.URGENT.name to 0, Priority.HIGH.name to 1, Priority.MEDIUM.name to 2, Priority.LOW.name to 3)
        val sorted = todayTasks.sortedWith(compareBy({ prioRank[it.priority] ?: 2 }, { it.dueAt ?: Long.MAX_VALUE }))
        sb.appendLine(t("Your day, based on what is saved:", "امروز شما، بر اساس داده‌های ذخیره‌شده:"))
        if (todayEvents.isNotEmpty()) {
            sb.appendLine(t("Fixed events:", "رویدادهای ثابت:"))
            todayEvents.forEach { sb.appendLine("• ${Fmt.time(it.startAt, persian)}–${Fmt.time(it.endAt, persian)} · ${it.title}") }
        }
        if (sorted.isNotEmpty()) {
            sb.appendLine(t("Open tasks (${sorted.size}):", "کارهای باز (${sorted.size}):"))
            sorted.forEach { task ->
                val due = task.dueAt?.let { localTime -> " · ${Fmt.time(localTime, persian)}" } ?: ""
                sb.appendLine("• [${priorityLabel(task.priority)}] ${task.title}$due")
            }
        }
        if (overdueTasks.isNotEmpty()) {
            sb.appendLine(t("Overdue (${overdueTasks.size}):", "عقب‌افتاده (${overdueTasks.size}):"))
            overdueTasks.take(5).forEach { overdue ->
                sb.appendLine("• ${overdue.title} · ${Fmt.date(overdue.dueAt!!, persian)}")
            }
        }
        sb.appendLine()
        sb.appendLine(t("Suggested plan — not applied yet:", "برنامه پیشنهادی — هنوز اعمال نشده:"))
        val drafts = buildDayDrafts(sorted)
        drafts.forEachIndexed { index, draft ->
            val time = draft.dueAt?.let { Fmt.time(it, persian) } ?: ""
            sb.appendLine("${index + 1}. $time · ${draft.title}")
        }
        return AssistantReply(
            text = sb.toString().trim(),
            actions = listOf(
                AssistantAction(
                    id = "day-plan",
                    title = t("Add this plan to my tasks", "افزودن این برنامه به کارها"),
                    description = t("${drafts.size} scheduled tasks", "${drafts.size} کار زمان‌بندی‌شده"),
                    kind = ActionKind.ADD_TASKS,
                    drafts = drafts
                )
            )
        )
    }

    private fun buildDayDrafts(tasks: List<com.nexora.app.data.db.TaskEntity>): List<TaskDraft> {
        var cursor = Dates.toLocalDateTime(now).withSecond(0).withNano(0).plusMinutes(15)
        val dayEnd = Dates.toLocalDate(now).atTime(21, 0)
        val drafts = mutableListOf<TaskDraft>()
        val workingTasks = (tasks + overdueTasks).distinctBy { it.id }.take(6)
        workingTasks.forEach { task ->
            if (cursor.isAfter(dayEnd)) return@forEach
            val end = cursor.plusMinutes(45)
            if (end.isAfter(dayEnd)) return@forEach
            drafts += TaskDraft(
                title = task.title,
                description = t("Scheduled focus block (${Fmt.time(cursor.hour, cursor.minute, persian)}–${Fmt.time(end.hour, end.minute, persian)})", "بلوک تمرکز (${Fmt.time(cursor.hour, cursor.minute, persian)}–${Fmt.time(end.hour, end.minute, persian)})"),
                priority = runCatching { Priority.valueOf(task.priority) }.getOrDefault(Priority.MEDIUM),
                dueAt = Dates.fromDate(cursor.toLocalDate(), cursor.toLocalTime())
            )
            cursor = end.plusMinutes(15)
        }
        return drafts
    }

    private fun weeklyPlan(): AssistantReply {
        if (openTasks.isEmpty()) {
            return AssistantReply(t("There are no open tasks to schedule. Create a few tasks first — then I can spread them across a realistic week.", "کار بازی برای زمان‌بندی وجود ندارد. ابتدا چند کار بسازید تا آن‌ها را در یک هفته واقعی توزیع کنم."))
        }
        val unscheduled = openTasks.filter { it.dueAt == null }
        val load = (0..6).associate { offset ->
            val day = Dates.addDays(todayStart, offset.toLong())
            day to openTasks.count { it.dueAt != null && Dates.isSameDay(it.dueAt!!, day) }
        }
        val sb = StringBuilder()
        sb.appendLine(t("Current load for the next 7 days:", "بار کاری ۷ روز آینده:"))
        for (offset in 0..6) {
            val day = Dates.addDays(todayStart, offset.toLong())
            sb.appendLine("• ${Fmt.weekdayShort(day, persian)} ${Fmt.date(day, persian, includeYear = false)} — ${load[offset]} ${t("tasks", "کار")}")
        }
        sb.appendLine()
        val drafts = mutableListOf<TaskDraft>()
        val priorities = listOf(Priority.HIGH, Priority.MEDIUM, Priority.LOW)
        var dayOffset = 0
        unscheduled.sortedByDescending { it.priority }.take(12).forEach { task ->
            var guard = 0
            while (guard < 7 && (load[dayOffset] ?: 0) >= 4) {
                dayOffset = (dayOffset + 1) % 7
                guard++
            }
            val day = Dates.addDays(todayStart, dayOffset.toLong())
            drafts += TaskDraft(
                title = task.title,
                description = t("Suggested for ${Fmt.weekdayShort(day, persian)}", "پیشنهاد برای ${Fmt.weekdayShort(day, persian)}"),
                priority = runCatching { Priority.valueOf(task.priority) }.getOrDefault(Priority.MEDIUM),
                dueAt = Dates.fromDate(Dates.toLocalDate(day), LocalTime.of(10, 0))
            )
            dayOffset = (dayOffset + 1) % 7
        }
        if (drafts.isEmpty()) {
            sb.appendLine(t("All open tasks already have dates. The week looks balanced; no new scheduling is proposed.", "همه کارهای باز تاریخ دارند. هفته متعادل به نظر می‌رسد و زمان‌بندی جدیدی پیشنهاد نمی‌شود."))
            return AssistantReply(sb.toString().trim())
        }
        sb.appendLine(t("Suggested placement for ${drafts.size} undated tasks:", "جای پیشنهادی برای ${drafts.size} کار بدون تاریخ:"))
        drafts.forEach { d -> sb.appendLine("• ${d.dueAt?.let { Fmt.date(it, persian, false) }} · ${d.title}") }
        return AssistantReply(
            text = sb.toString().trim(),
            actions = listOf(
                AssistantAction(
                    id = "weekly-plan",
                    title = t("Apply weekly plan", "اعمال برنامه هفتگی"),
                    description = t("${drafts.size} tasks get dates", "${drafts.size} کار تاریخ می‌گیرند"),
                    kind = ActionKind.ADD_TASKS,
                    drafts = drafts
                )
            )
        )
    }

    private fun overdue(): AssistantReply {
        if (overdueTasks.isEmpty()) {
            return AssistantReply(t("Nothing is overdue. ${openTasks.size} open task(s) remain on schedule.", "هیچ کاری عقب نیفتاده. ${openTasks.size} کار باز طبق برنامه است."))
        }
        val sb = StringBuilder(
            t("${overdueTasks.size} overdue task(s):", "${overdueTasks.size} کار عقب‌افتاده:")
        )
        overdueTasks.sortedBy { it.dueAt }.take(10).forEach {
            val days = Dates.daysBetween(it.dueAt!!, now)
            sb.appendLine("\n• ${it.title} — ${t("$days day(s) late", "$days روز تأخیر")} (${Fmt.date(it.dueAt, persian)})")
        }
        return AssistantReply(
            text = sb.toString().trim(),
            actions = listOf(
                AssistantAction(
                    id = "reschedule-overdue",
                    title = t("Move overdue tasks to today", "انتقال کارهای عقب‌افتاده به امروز"),
                    description = t("Keeps the original time of day", "ساعت اصلی حفظ می‌شود"),
                    kind = ActionKind.RESCHEDULE_OVERDUE
                )
            )
        )
    }

    private fun productivity(): AssistantReply {
        val weekStart = todayStart - 6L * 86_400_000
        val prevStart = weekStart - 7L * 86_400_000
        val completedThis = snapshot.tasks.count { it.completed && (it.completedAt ?: 0) in weekStart..now }
        val completedPrev = snapshot.tasks.count { it.completed && (it.completedAt ?: 0) in prevStart until weekStart }
        val createdThis = snapshot.tasks.count { it.createdAt >= weekStart }
        if (completedThis == 0 && createdThis == 0 && completedPrev == 0) {
            return AssistantReply(t("There is no task activity from the last two weeks yet, so I cannot analyse productivity without inventing numbers. Complete a few tasks and ask again.", "در دو هفته گذشته فعالیتی ثبت نشده، بنابراین بدون ساختن داده نمی‌توانم بهره‌وری را تحلیل کنم. چند کار را تکمیل کنید و دوباره بپرسید."))
        }
        val avgHour = Analytics.averageCompletionHour(snapshot.tasks)
        val bestDay = Analytics.mostProductiveWeekday(snapshot.tasks)
        val habitRate = Analytics.habitConsistency(snapshot.habits, snapshot.habitLogs)
        val sb = StringBuilder()
        sb.appendLine(t("Real activity, last 7 days:", "فعالیت واقعی، ۷ روز گذشته:"))
        sb.appendLine("• ${t("Completed", "تکمیل‌شده")}: $completedThis")
        sb.appendLine("• ${t("Previous 7 days", "۷ روز قبل")}: $completedPrev")
        sb.appendLine("• ${t("Created", "ایجادشده")}: $createdThis")
        sb.appendLine("• ${t("Open now", "باز در حال حاضر")}: ${openTasks.size} (${overdueTasks.size} ${t("overdue", "عقب‌افتاده")})")
        if (snapshot.habits.isNotEmpty()) {
            sb.appendLine("• ${t("Habit consistency (30d)", "پایداری عادت (۳۰ روز)")}: ${(habitRate * 100).toInt()}%")
        }
        if (avgHour != null) sb.appendLine("• ${t("Average completion hour", "میانگین ساعت تکمیل")}: ${Fmt.time(avgHour.toInt(), 0, persian)}")
        if (bestDay != null) {
            val name = if (persian) Fmt.faWeekdaysFull()[bestDay - 1] else Fmt.enWeekdaysFull[bestDay - 1]
            sb.appendLine("• ${t("Most productive day", "پربازده‌ترین روز")}: $name")
        }
        sb.appendLine()
        val delta = completedThis - completedPrev
        sb.appendLine(
            if (delta > 0) t("Trend: $delta more task(s) completed than the previous week. Protect the time blocks that worked.", "روند: $delta کار بیشتر از هفته قبل تکمیل شده. بلوک‌های زمانی مؤثر را حفظ کنید.")
            else if (delta < 0) t("Trend: ${-delta} fewer task(s) than last week. Consider scheduling fewer, larger blocks.", "روند: ${-delta} کار کمتر از هفته قبل. بلوک‌های کمتر و بزرگ‌تر را در نظر بگیرید.")
            else t("Trend: completion volume is flat week over week.", "روند: حجم تکمیل نسبت به هفته قبل ثابت است.")
        )
        return AssistantReply(sb.toString().trim())
    }

    private fun goals(): AssistantReply {
        val activeGoals = snapshot.goals.filter { !it.completed }
        if (activeGoals.isEmpty()) {
            return AssistantReply(t("No active goals are stored. Create a goal with a target date and I can break it into steps.", "هدف فعالی ذخیره نشده. یک هدف با تاریخ تعیین کنید تا آن را به گام‌ها تقسیم کنم."))
        }
        val sb = StringBuilder(t("Active goals:", "اهداف فعال:"))
        val drafts = mutableListOf<TaskDraft>()
        activeGoals.take(5).forEach { goal ->
            val target = goal.targetDate
            val daysLeft = target?.let { Dates.daysBetween(now, it) }
            sb.appendLine("\n• ${goal.title}${if (daysLeft != null) " — ${t("$daysLeft day(s) left", "$daysLeft روز باقی‌مانده")}" else ""}")
            val linked = snapshot.tasks.count { it.goalId == goal.id }
            sb.appendLine("  ${t("Linked tasks", "کارهای مرتبط")}: $linked")
            val nextStep = t("Next step: define one concrete action for “${goal.title}”", "گام بعدی: یک اقدام مشخص برای «${goal.title}» تعریف کنید")
            sb.appendLine("  $nextStep")
            drafts += TaskDraft(
                title = t("Next step for ${goal.title}", "گام بعدی برای ${goal.title}"),
                description = t("Suggested first action", "اولین اقدام پیشنهادی"),
                priority = Priority.HIGH,
                dueAt = Dates.addDays(todayStart, 1)
            )
        }
        sb.appendLine()
        sb.appendLine(t("Suggested next steps are proposals — add them when they make sense.", "گام‌های پیشنهادی فقط پیشنهاد هستند — هر زمان مناسب بود اضافه کنید."))
        return AssistantReply(
            text = sb.toString().trim(),
            actions = listOf(
                AssistantAction(
                    id = "goal-steps",
                    title = t("Add suggested steps", "افزودن گام‌های پیشنهادی"),
                    description = t("${drafts.size} tasks, one per goal", "${drafts.size} کار، یکی برای هر هدف"),
                    kind = ActionKind.ADD_TASKS,
                    drafts = drafts
                )
            )
        )
    }

    private fun finances(): AssistantReply {
        val monthStart = Dates.fromDate(Dates.toLocalDate(now).withDayOfMonth(1))
        val monthKey = Dates.monthKey(now)
        val summary = Analytics.financeSummary(snapshot.transactions, monthStart, now)
        if (summary.transactionCount == 0) {
            return AssistantReply(t("No transactions are recorded this month, so I will not guess your spending. Add income and expenses and I'll analyse the real pattern.", "این ماه تراکنشی ثبت نشده و من هزینه‌ها را حدس نمی‌زنم. درآمد و هزینه را ثبت کنید تا الگوی واقعی را تحلیل کنم."))
        }
        val currency = snapshot.transactions.lastOrNull()?.currency ?: "USD"
        val sb = StringBuilder()
        sb.appendLine(t("This month (stored data):", "این ماه (داده ذخیره‌شده):"))
        sb.appendLine("• ${t("Income", "درآمد")}: ${Fmt.money(summary.income, currency, persian)}")
        sb.appendLine("• ${t("Expenses", "هزینه")}: ${Fmt.money(summary.expense, currency, persian)}")
        sb.appendLine("• ${t("Net", "خالص")}: ${Fmt.money(summary.balance, currency, persian)}")
        if (summary.byCategory.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(t("Top spending categories:", "بیشترین دسته‌های هزینه:"))
            summary.byCategory.entries.take(4).forEach { (cat, amount) ->
                val share = if (summary.expense > 0) (amount / summary.expense * 100).toInt() else 0
                sb.appendLine(t("${cat}: ${Fmt.money(amount, currency, persian)} ($share%)", "${cat}: ${Fmt.money(amount, currency, persian)} ($share%)"))
            }
        }
        val daysElapsed = Dates.toLocalDate(now).dayOfMonth
        val perDay = summary.expense / daysElapsed.coerceAtLeast(1)
        val daysInMonth = Dates.toLocalDate(now).lengthOfMonth()
        sb.appendLine()
        sb.appendLine(t("Estimate (not a fact):", "تخمین (نه واقعیت):"))
        sb.appendLine("• ${t("Average daily spend", "میانگین هزینه روزانه")}: ${Fmt.money(perDay, currency, persian)}")
        sb.appendLine("• ${t("Projected month-end spend at this pace", "پیش‌بینی هزینه پایان ماه با این روند")}: ${Fmt.money(perDay * daysInMonth, currency, persian)}")
        val budgets = Analytics.budgetProgress(snapshot.tasks.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }.let { emptyList() }, snapshot.transactions, monthKey)
        // budgets are analysed in the Finance screen where budget rows are available
        sb.appendLine()
        sb.appendLine(t("Suggestion: review the largest category before the month ends; a 10% cut there moves the whole month.", "پیشنهاد: پیش از پایان ماه بزرگ‌ترین دسته را بازبینی کنید؛ ۱۰٪ کاهش در آن کل ماه را تغییر می‌دهد."))
                    val unusual = summary.byCategory.entries.firstOrNull { (cat, amount) -> amount > perDay * 10 }
        if (unusual != null) {
            sb.appendLine(t("Unusual pattern: ${unusual.key} is more than 10× your average daily spend.", "الگوی غیرمعمول: ${unusual.key} بیش از ۱۰ برابر میانگین هزینه روزانه است."))
        }
        return AssistantReply(sb.toString().trim())
    }

    private fun conflicts(): AssistantReply {
        val upcoming = snapshot.events.filter { it.startAt in now..(now + 14L * 86_400_000) }.sortedBy { it.startAt }
        val clashes = mutableListOf<Pair<com.nexora.app.data.db.EventEntity, com.nexora.app.data.db.EventEntity>>()
        for (i in upcoming.indices) {
            for (j in i + 1 until upcoming.size) {
                val a = upcoming[i]
                val b = upcoming[j]
                if (a.startAt < b.endAt && b.startAt < a.endAt) clashes += a to b
            }
        }
        if (clashes.isEmpty()) {
            return AssistantReply(t("No overlapping events in the next 14 days (${upcoming.size} events checked).", "در ۱۴ روز آینده هیچ رویداد هم‌زمانی نیست (${upcoming.size} رویداد بررسی شد)."))
        }
        val sb = StringBuilder()
        sb.appendLine(t("${clashes.size} scheduling conflict(s):", "${clashes.size} تداخل زمانی:"))
        clashes.take(6).forEach { (a, b) ->
            sb.appendLine(t("${Fmt.date(a.startAt, persian, false)} ${Fmt.time(a.startAt, persian)} · ${a.title}", "${Fmt.date(a.startAt, persian, false)} ${Fmt.time(a.startAt, persian)} · ${a.title}"))
            sb.appendLine(t("  ↳ ${t("overlaps", "هم‌زمان با")} ${b.title} ${Fmt.time(a.startAt, persian)}", "  ↳ ${t("overlaps", "هم‌زمان با")} ${b.title} ${Fmt.time(a.startAt, persian)}"))
        }
        sb.appendLine()
        sb.appendLine(t("Suggestion: move the lower-priority event or shorten it by the overlap length.", "پیشنهاد: رویداد کم‌اولویت‌تر را جابه‌جا یا به اندازه تداخل کوتاه کنید."))
        return AssistantReply(sb.toString().trim())
    }

    private fun weekSummary(): AssistantReply {
        val weekStart = todayStart - 6L * 86_400_000
        val done = snapshot.tasks.count { it.completed && (it.completedAt ?: 0) in weekStart..now }
        val created = snapshot.tasks.count { it.createdAt in weekStart..now }
        val events = snapshot.events.count { it.startAt in weekStart..now }
        val checkIns = snapshot.habitLogs.count { runCatching { java.time.LocalDate.parse(it.dateKey) }.getOrNull()?.let { d -> !d.isBefore(Dates.toLocalDate(weekStart)) } == true }
        val studyMinutes = snapshot.studySessions.filter { it.date in weekStart..now }.sumOf { it.minutes }
        val finance = Analytics.financeSummary(snapshot.transactions, weekStart, now)
        if (done == 0 && created == 0 && checkIns == 0 && events == 0 && studyMinutes == 0) {
            return AssistantReply(t("No activity has been recorded this week yet, so there is nothing to summarise honestly.", "این هفته هنوز فعالیتی ثبت نشده و چیزی برای خلاصه‌کردن وجود ندارد."))
        }
        val sb = StringBuilder()
        sb.appendLine(t("Your week in real numbers:", "هفته شما در اعداد واقعی:"))
        sb.appendLine("• ${t("Tasks completed", "کارهای تکمیل‌شده")}: $done (${t("created", "ایجادشده")}: $created)")
        sb.appendLine("• ${t("Events attended/scheduled", "رویدادها")}: $events")
        sb.appendLine("• ${t("Habit check-ins", "ثبت عادت‌ها")}: $checkIns")
        if (studyMinutes > 0) sb.appendLine("• ${t("Study time", "زمان مطالعه")}: ${Fmt.duration(studyMinutes, persian)}")
        if (finance.transactionCount > 0) {
            val currency = snapshot.transactions.lastOrNull()?.currency ?: "USD"
            sb.appendLine("• ${t("Net cash flow", "جریان نقدی خالص")}: ${Fmt.money(finance.balance, currency, persian)}")
        }
        val openNow = openTasks.size
        sb.appendLine()
        sb.appendLine(t("Open going into next week: $openNow task(s), ${overdueTasks.size} overdue.", "ورود به هفته بعد: $openNow کار باز و ${overdueTasks.size} عقب‌افتاده."))
        if (snapshot.goals.any { !it.completed }) {
            sb.appendLine(t("Active goals keep moving only if they have a scheduled next step.", "اهداف فعال تنها با گام بعدی زمان‌بندی‌شده پیش می‌روند."))
        }
        return AssistantReply(sb.toString().trim())
    }

    private fun notesSummary(): AssistantReply {
        val relevant = snapshot.notes.filter { !it.isJournal }
        val journal = snapshot.notes.filter { it.isJournal }
        if (relevant.isEmpty() && journal.isEmpty()) {
            return AssistantReply(t("You have no notes or journal entries yet, so there is nothing to summarise.", "هنوز یادداشت یا ورودی دفتر روزانه ندارید و چیزی برای خلاصه‌کردن نیست."))
        }
        val sb = StringBuilder()
        if (relevant.isNotEmpty()) {
            sb.appendLine(t("${relevant.size} note(s). Recent:", "${relevant.size} یادداشت. جدیدترین‌ها:"))
            relevant.sortedByDescending { it.updatedAt }.take(5).forEach { note ->
                val excerpt = note.content.replace("\n", " ").take(90)
                sb.appendLine("• ${note.title.ifBlank { t("Untitled", "بدون عنوان") }} — $excerpt")
            }
        }
        if (journal.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(t("${journal.size} journal entr(y/ies). Latest:", "${journal.size} ورودی دفتر روزانه. آخرین:"))
            journal.sortedByDescending { it.updatedAt }.take(3).forEach { entry ->
                val mood = entry.mood.takeIf { it.isNotBlank() }?.let { " · " + it } ?: ""
                sb.appendLine(t("${Fmt.date(entry.updatedAt, persian)}$mood — ${entry.content.replace("\n", " ").take(80)}", "${Fmt.date(entry.updatedAt, persian)}$mood — ${entry.content.replace("\n", " ").take(80)}"))
            }
        }
        sb.appendLine()
        sb.appendLine(t("This summary is generated on-device from your own notes.", "این خلاصه روی دستگاه و از یادداشت‌های خودتان ساخته شده است."))
        return AssistantReply(sb.toString().trim())
    }

    private fun freeSlots(): AssistantReply {
        val events = snapshot.events.filter { it.startAt > now }.sortedBy { it.startAt }
        val slots = mutableListOf<String>()
        var day = Dates.toLocalDate(now)
        repeat(3) {
            var cursor = if (it == 0) Dates.toLocalDateTime(now).plusMinutes(30) else day.atTime(9, 0)
            val end = day.atTime(20, 0)
            var collected = 0
            while (cursor.plusHours(1) <= end && collected < 2) {
                val s = cursor.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                val e = s + 3_600_000
                val clash = events.any { ev -> ev.startAt < e && s < ev.endAt }
                if (!clash) {
                    slots += t("${Fmt.weekdayShort(s, persian)} ${Fmt.date(s, persian, false)} · ${Fmt.time(s, persian)}–${Fmt.time(e, persian)}", "${Fmt.weekdayShort(s, persian)} ${Fmt.date(s, persian, false)} · ${Fmt.time(s, persian)}–${Fmt.time(e, persian)}")
                    collected++
                }
                cursor = cursor.plusMinutes(30)
            }
            day = day.plusDays(1)
        }
        if (slots.isEmpty()) return AssistantReply(t("Your next three days are fully booked in working hours. Consider moving a lower-priority event.", "سه روز آینده در ساعات کاری کاملاً پر است. جابه‌جایی یک رویداد کم‌اولویت را در نظر بگیرید."))
        val sb = StringBuilder(t("Free 60-minute slots (from your calendar):", "زمان‌های آزاد ۶۰ دقیقه‌ای (از تقویم شما):"))
        slots.take(6).forEach { sb.appendLine("\n• $it") }
        return AssistantReply(sb.toString().trim())
    }

    private fun capabilities(): AssistantReply = AssistantReply(
        t(
            "I work entirely from your stored data. I can:\n• organize your day and propose time blocks\n• build a realistic weekly plan for undated tasks\n• find overdue work and move it\n• analyse productivity, goals and habits\n• review spending and label projections as estimates\n• detect calendar conflicts and find free slots\n• summarise notes, journal entries and your week\n\nNothing is changed until you tap an action.",
            "من کاملاً از داده‌های ذخیره‌شده شما کار می‌کنم. می‌توانم:\n• روزتان را منظم و بلوک زمانی پیشنهاد کنم\n• برای کارهای بدون تاریخ برنامه هفتگی بسازم\n• کارهای عقب‌افتاده را پیدا و جابه‌جا کنم\n• بهره‌وری، اهداف و عادت‌ها را تحلیل کنم\n• هزینه‌ها را بررسی و پیش‌بینی‌ها را به‌عنوان تخمین علامت‌گذاری کنم\n• تداخل تقویم را پیدا و زمان آزاد پیشنهاد کنم\n• یادداشت‌ها، دفتر روزانه و هفته را خلاصه کنم\n\nتا زمانی که اقدام را تأیید نکنید، چیزی تغییر نمی‌کند."
        )
    )

    private fun fallback(prompt: String): AssistantReply {
        val sb = StringBuilder()
        sb.appendLine(
            t(
                "I did not find a specific intent in “${prompt.take(60)}”, so here is what your data says right now. Try “organize my day”, “find overdue tasks”, “analyze my productivity”, “organize my finances” or “summarize my week”.",
                "در «${prompt.take(60)}» درخواست مشخصی پیدا نکردم؛ این چیزی است که داده‌های شما الان می‌گویند. عبارت‌هایی مثل «روزم را منظم کن»، «کارهای عقب‌افتاده»، «تحلیل بهره‌وری»، «منظم‌کردن مالی» یا «خلاصه هفته» را امتحان کنید."
            )
        )
        sb.appendLine()
        sb.appendLine("• ${t("Open tasks", "کارهای باز")}: ${openTasks.size}")
        sb.appendLine("• ${t("Due today", "مهلت امروز")}: ${todayTasks.size}")
        sb.appendLine("• ${t("Events today", "رویدادهای امروز")}: ${todayEvents.size}")
        sb.appendLine("• ${t("Active goals", "اهداف فعال")}: ${snapshot.goals.count { !it.completed }}")
        if (snapshot.habits.isNotEmpty()) {
            sb.appendLine("• ${t("Habits", "عادت‌ها")}: ${snapshot.habits.size} (${t("consistency", "پایداری")} ${(Analytics.habitConsistency(snapshot.habits, snapshot.habitLogs) * 100).toInt()}%)")
        }
        sb.appendLine()
        sb.appendLine(t("I only answer from these stored records; I will not invent statistics.", "من فقط از این داده‌ها پاسخ می‌دهم و آماری نمی‌سازم."))
        return AssistantReply(sb.toString().trim())
    }

    private fun priorityLabel(value: String): String = when (value) {
        Priority.URGENT.name -> t("Urgent", "فوری")
        Priority.HIGH.name -> t("High", "زیاد")
        Priority.MEDIUM.name -> t("Medium", "متوسط")
        else -> t("Low", "کم")
    }
}
