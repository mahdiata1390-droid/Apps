package com.nexora.app.core

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PersianCalendarConversionTest {
    @Test
    fun knownDatesConvertCorrectly() {
        assertEquals(JalaliDate(1403, 1, 1), PersianCalendar.toJalali(LocalDate.of(2024, 3, 20)))
        assertEquals(JalaliDate(1404, 1, 1), PersianCalendar.toJalali(LocalDate.of(2025, 3, 21)))
        assertEquals(JalaliDate(1405, 1, 1), PersianCalendar.toJalali(LocalDate.of(2026, 3, 21)))
        // The exact date that crashed the dashboard (Dec 6, 2026 = 15 Azar 1405)
        assertEquals(JalaliDate(1405, 9, 15), PersianCalendar.toJalali(LocalDate.of(2026, 12, 6)))
    }

    @Test
    fun everyDayHasValidMonthAndRoundTrips() {
        var date = LocalDate.of(2020, 1, 1)
        val end = LocalDate.of(2032, 12, 31)
        while (!date.isAfter(end)) {
            val j = PersianCalendar.toJalali(date)
            assertTrue("month out of range for $date: $j", j.month in 1..12)
            assertTrue("day out of range for $date: $j", j.day in 1..31)
            assertEquals("round trip failed for $date", date, PersianCalendar.toGregorian(j.year, j.month, j.day))
            date = date.plusDays(1)
        }
    }
}
