package com.nexora.app.ai

import com.nexora.app.core.Dates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanningCommandParserTest {
    @Test
    fun parsesExplicitPersianEvent() {
        val draft = PlanningCommandParser.parseEvent("رویداد بساز فردا ساعت 8 جلسه تیم 45 دقیقه", true)
        assertNotNull(draft)
        assertTrue(draft!!.title.contains("جلسه تیم"))
        assertEquals(45L * 60_000L, draft.endAt - draft.startAt)
    }

    @Test
    fun ignoresEventQuestions() {
        assertNull(PlanningCommandParser.parseEvent("فردا چه جلسه‌ای دارم؟", true))
    }

    @Test
    fun parsesExplicitGoal() {
        val draft = PlanningCommandParser.parseGoal("هدف بساز تا ماه بعد پنج کیلو وزن کم کنم مهم", true)
        assertNotNull(draft)
        assertTrue(draft!!.title.contains("پنج کیلو"))
        assertNotNull(draft.targetDate)
    }

    @Test
    fun ignoresGoalSummaryQuestion() {
        assertNull(PlanningCommandParser.parseGoal("هدف‌های من چی هستند؟", true))
    }
}
