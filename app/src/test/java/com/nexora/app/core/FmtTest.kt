package com.nexora.app.core

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FmtTest {
    private fun millis(date: LocalDate) = Dates.fromDate(date)

    @Test
    fun persianWeekdayMatchesActualDay() {
        // 2026-12-05 is a Saturday, 2026-12-11 is a Friday.
        val expected = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
        val start = LocalDate.of(2026, 12, 5)
        expected.forEachIndexed { offset, name ->
            assertEquals(name, Fmt.weekdayShort(millis(start.plusDays(offset.toLong())), fa = true))
        }
    }

    @Test
    fun everyWeekdayFormatsInBothLanguages() {
        DayOfWeek.entries.forEach { day ->
            Fmt.weekdayName(day, fa = true)
            Fmt.weekdayName(day, fa = false)
            Fmt.weekdayName(day, fa = false, short = false)
        }
        assertEquals(7, Fmt.faWeekdaysForDate().size)
        assertEquals("شنبه", Fmt.faWeekdaysForDate().first())
        assertEquals("جمعه", Fmt.faWeekdaysForDate().last())
    }

    @Test
    fun everyDayOfSeveralYearsFormatsWithoutCrashing() {
        var date = LocalDate.of(2024, 1, 1)
        val end = LocalDate.of(2028, 12, 31)
        while (!date.isAfter(end)) {
            val m = millis(date)
            Fmt.date(m, fa = true)
            Fmt.monthYear(m, fa = true)
            Fmt.weekdayShort(m, fa = true)
            Fmt.relative(m, fa = true)
            Fmt.date(m, fa = false)
            Fmt.weekdayShort(m, fa = false)
            date = date.plusDays(1)
        }
    }

    @Test
    fun numbersAreSafeForUnusualValues() {
        assertEquals("0", Fmt.number(Double.NaN))
        assertEquals("0", Fmt.number(Float.POSITIVE_INFINITY))
        assertEquals("1,234.50", Fmt.number(1234.5))
        assertEquals("$0.00", Fmt.money(Double.NaN, "USD"))
        assertEquals("0m", Fmt.duration(-5))
    }

    @Test
    fun jalaliRoundTrip() {
        val date = LocalDate.of(2026, 3, 21)
        val j = PersianCalendar.toJalali(date)
        assertEquals(date, PersianCalendar.toGregorian(j.year, j.month, j.day))
        assertNull(null)
    }
}
