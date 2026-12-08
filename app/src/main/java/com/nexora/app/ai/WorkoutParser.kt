package com.nexora.app.ai

import com.nexora.app.data.db.WorkoutType

/** Conservative offline parser: it only proposes a workout when both an activity and duration exist. */
object WorkoutParser {
    private fun normalize(value: String): String = SmallTalk.normalizeDigits(value)
        .replace('ي', 'ی').replace('ك', 'ک').replace("\u200c", " ").lowercase().trim()

    fun parse(prompt: String, persian: Boolean): WorkoutDraft? {
        val text = normalize(prompt)
        val activity = when {
            listOf("دوید", "دویدن", "دویدم", "running", "ran", "jog").any(text::contains) -> Triple(WorkoutType.CARDIO.name, "دویدن", "Running")
            listOf("پیاده", "راه رفتم", "walk", "walking").any(text::contains) -> Triple(WorkoutType.WALK.name, "پیاده‌روی", "Walking")
            listOf("بدنسازی", "وزنه", "قدرتی", "strength", "weights", "gym").any(text::contains) -> Triple(WorkoutType.STRENGTH.name, "تمرین قدرتی", "Strength training")
            listOf("یوگا", "yoga").any(text::contains) -> Triple(WorkoutType.YOGA.name, "یوگا", "Yoga")
            listOf("فوتبال", "والیبال", "بسکتبال", "شنا", "sport", "football", "swim").any(text::contains) -> Triple(WorkoutType.SPORT.name, "ورزش", "Sport")
            listOf("تمرین", "ورزش", "workout", "exercise").any(text::contains) -> Triple(WorkoutType.OTHER.name, "تمرین", "Workout")
            else -> return null
        }
        val match = Regex("\\d+").find(text) ?: return null
        var minutes = match.value.toIntOrNull() ?: return null
        if (listOf("ساعت", "hour", "hours").any(text::contains)) minutes *= 60
        if (minutes !in 1..1440) return null
        return WorkoutDraft(if (persian) activity.second else activity.third, activity.first, minutes, prompt.trim().take(120))
    }
}
