package com.nexora.app.ai

import java.time.LocalTime

/**
 * Plain conversation and money capture, kept apart from the reporting logic in LocalAssistant
 * so a change here can never break the numbers it reports.
 *
 * Everything is matched on the user's own words. Nothing is sent anywhere.
 */
object SmallTalk {

    private val greetingWords = listOf(
        "سلام", "درود", "سلم", "های", "هلو", "صبح بخیر", "ظهر بخیر", "عصر بخیر", "شب بخیر",
        "hi", "hello", "hey", "good morning", "good evening", "good afternoon",
    )

    private val thanksWords = listOf(
        "ممنون", "مرسی", "متشکرم", "تشکر", "دمت گرم", "لطف کردی",
        "thanks", "thank you", "thx", "appreciate it",
    )

    private val byeWords = listOf(
        "خداحافظ", "خدافظ", "بای", "فعلا", "می‌بینمت",
        "bye", "goodbye", "see you", "later",
    )

    private val howAreYouWords = listOf(
        "چطوری", "خوبی", "چه خبر", "حالت چطوره", "احوالت",
        "how are you", "how is it going", "what's up", "whats up",
    )

    private val whoAreYouWords = listOf(
        "کی هستی", "تو کی", "اسمت چیه", "چی هستی", "معرفی کن خودتو",
        "who are you", "what are you", "your name",
    )

    private val helpWords = listOf(
        "چیکار میتونی", "چه کاری بلدی", "کمک", "راهنما", "چطور کار میکنی",
        "what can you do", "help me", "how do you work",
    )

    /** Persian and Arabic-Indic digits mapped onto plain ASCII so numbers parse everywhere. */
    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val mapped = when (ch) {
                in '\u06F0'..'\u06F9' -> ('0' + (ch - '\u06F0'))
                in '\u0660'..'\u0669' -> ('0' + (ch - '\u0660'))
                '\u066B', '\u066C' -> ','
                else -> ch
            }
            sb.append(mapped)
        }
        return sb.toString()
    }

    private fun normalize(input: String): String =
        normalizeDigits(input)
            .replace('\u064A', '\u06CC')
            .replace('\u0643', '\u06A9')
            .replace("\u200c", " ")
            .lowercase()
            .trim()

    private fun containsAny(text: String, words: List<String>) = words.any { text.contains(it) }

    /**
     * A friendly answer when the user is just talking rather than asking for data.
     * Returns null when the message looks like a real request, so the reporting logic runs instead.
     */
    fun reply(prompt: String, persian: Boolean, simple: Boolean, name: String): String? {
        val text = normalize(prompt)
        if (text.isBlank()) return null
        // Only treat it as small talk when the message is short; "سلام، کارهای امروزم چیه؟"
        // should still be answered with real data.
        val words = text.split(' ', '\u060C', ',', '.', '?', '\u061F', '!').filter { it.isNotBlank() }
        val short = words.size <= 5
        val who = if (name.isBlank()) "" else if (persian) "$name جان، " else "$name, "

        if (short && containsAny(text, greetingWords)) {
            val hour = LocalTime.now().hour
            val timely = when {
                hour < 12 -> if (persian) "صبح بخیر" else "Good morning"
                hour < 18 -> if (persian) "ظهر بخیر" else "Good afternoon"
                else -> if (persian) "شب بخیر" else "Good evening"
            }
            return if (persian) {
                if (simple) "سلام! $timely. چه کاری برایتان انجام بدهم؟\n\nمی‌توانید بنویسید: «کارهای امروزم چیه» یا «۵۰ هزار تومان خرج کردم»."
                else "سلام $who$timely. آماده‌ام. می‌توانید از من برنامه امروز، وضعیت عادت‌ها، خلاصه مالی یا ثبت درآمد و هزینه بخواهید."
            } else {
                if (simple) "Hi! $timely. What can I do for you?\n\nTry: \"what is on today\" or \"I spent 50 on groceries\"."
                else "Hello $who$timely. Ready when you are. Ask me about today's plan, your habits, a money summary, or tell me about an income or expense."
            }
        }

        if (short && containsAny(text, howAreYouWords)) {
            return if (persian) "خوبم، ممنون که پرسیدید. مهم‌تر اینکه شما چطورید؟ اگر بخواهید، وضعیت امروزتان را مرور کنیم."
            else "Doing well, thanks for asking. More to the point: how are you? Say the word and we can go through today together."
        }

        if (short && containsAny(text, thanksWords)) {
            return if (persian) "خواهش می‌کنم. هر وقت چیزی لازم داشتید بگویید."
            else "Any time. Just say the word when you need something."
        }

        if (short && containsAny(text, byeWords)) {
            return if (persian) "مراقب خودتان باشید. هر وقت برگشتید، همین‌جا هستم."
            else "Take care. I will be right here when you come back."
        }

        if (containsAny(text, whoAreYouWords)) {
            return if (persian) "من دستیار NEXORA هستم. روی همین گوشی کار می‌کنم و فقط به اطلاعات خود برنامه نگاه می‌کنم؛ چیزی جایی فرستاده نمی‌شود."
            else "I am the NEXORA assistant. I run on this phone and only read what is stored in the app. Nothing is sent anywhere."
        }

        if (containsAny(text, helpWords)) {
            return if (persian) buildString {
                appendLine("این کارها را می‌توانم انجام بدهم:")
                appendLine("• برنامه امروز و کارهای عقب‌افتاده را بگویم")
                appendLine("• خلاصه درآمد و هزینه را بدهم")
                appendLine("• درآمد یا هزینه را از روی حرف شما ثبت کنم؛ مثلاً «۵۰ هزار تومان درآمد داشتم»")
                appendLine("• کار جدید بسازم؛ مثلاً «یادم بنداز فردا به دکتر زنگ بزنم»")
                append("• وضعیت عادت‌ها و اهداف را مرور کنم")
            } else buildString {
                appendLine("Here is what I can do:")
                appendLine("• Tell you today's plan and anything overdue")
                appendLine("• Give you an income and expense summary")
                appendLine("• Log money from plain language, e.g. \"I earned 50 today\"")
                appendLine("• Create a task, e.g. \"remind me to call the doctor tomorrow\"")
                append("• Review your habits and goals")
            }
        }

        return null
    }

    private val incomeWords = listOf(
        "درامد", "درآمد", "دریافت", "حقوق", "گرفتم", "واریز", "فروختم", "سود", "پاداش", "عیدی",
        "income", "earned", "earn", "salary", "received", "got paid", "revenue", "bonus", "sold",
    )

    private val expenseWords = listOf(
        "هزینه", "خرج", "خریدم", "خرید", "پرداخت", "دادم", "پول دادم", "قبض", "کرایه", "اجاره",
        "expense", "spent", "spend", "paid", "bought", "cost", "bill", "rent",
    )

    private val multipliers = listOf(
        "میلیارد" to 1_000_000_000.0,
        "میلیون" to 1_000_000.0,
        "ملیون" to 1_000_000.0,
        "هزار" to 1_000.0,
        "billion" to 1_000_000_000.0,
        "million" to 1_000_000.0,
        "thousand" to 1_000.0,
        "k" to 1_000.0,
        "m" to 1_000_000.0,
    )

    private val categoryHints = listOf(
        listOf("غذا", "خورا", "رستوران", "نهار", "شام", "صبحانه", "food", "lunch", "dinner", "restaurant") to ("خوراک" to "Food"),
        listOf("خرید", "سوپر", "فروشگاه", "مارکت", "grocer", "market", "shopping") to ("خرید" to "Groceries"),
        listOf("تاکسی", "اسنپ", "بنزین", "مترو", "اتوبوس", "سفر", "taxi", "fuel", "petrol", "transport", "uber") to ("حمل و نقل" to "Transport"),
        listOf("قبض", "برق", "گاز", "اب", "آب", "اینترنت", "شارژ", "bill", "electric", "internet", "utility") to ("قبض" to "Bills"),
        listOf("اجاره", "کرایه", "رهن", "rent", "mortgage") to ("مسکن" to "Housing"),
        listOf("دارو", "دکتر", "درمان", "بیمارستان", "health", "doctor", "medicine", "pharmacy") to ("سلامت" to "Health"),
        listOf("حقوق", "دستمزد", "salary", "payroll", "wage") to ("حقوق" to "Salary"),
        listOf("فروش", "پروژه", "فریلنس", "freelance", "project", "client", "sold") to ("کار" to "Work"),
    )

    /**
     * Reads a money sentence such as "۵۰ هزار تومان درآمد داشتم" or "spent 120 on fuel".
     * Returns null when no clear amount or direction is present, so a question about money
     * is never mistaken for a new entry.
     */
    fun parseTransaction(prompt: String, persian: Boolean): TransactionDraft? {
        val text = normalize(prompt)
        if (text.isBlank()) return null

        val income = containsAny(text, incomeWords)
        val expense = containsAny(text, expenseWords)
        if (income == expense) return null // neither, or contradictory

        // A question about existing data, not a new entry.
        val questionWords = listOf("چقدر", "چند", "چه‌قدر", "چه قدر", "خلاصه", "گزارش", "نشان بده", "how much", "summary", "report", "show me", "total")
        if (containsAny(text, questionWords)) return null

        val match = Regex("\\d+(?:[.,]\\d+)?").find(text) ?: return null
        val baseValue = match.value.replace(",", "").toDoubleOrNull() ?: return null
        if (baseValue <= 0) return null

        // Apply a multiplier only when the word follows the number, e.g. "۵۰ هزار".
        val after = text.substring(match.range.last + 1).trimStart()
        val multiplier = multipliers.firstOrNull { after.startsWith(it.first) }?.second ?: 1.0
        val amount = baseValue * multiplier
        if (amount <= 0 || amount.isNaN() || amount.isInfinite()) return null

        val hint = categoryHints.firstOrNull { entry -> entry.first.any { text.contains(it) } }?.second
        val category = when {
            hint != null -> if (persian) hint.first else hint.second
            income -> if (persian) "درآمد" else "Income"
            else -> if (persian) "متفرقه" else "General"
        }

        return TransactionDraft(
            income = income,
            amount = amount,
            category = category,
            note = prompt.trim().take(120),
        )
    }
}
