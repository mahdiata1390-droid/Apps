package com.nexora.app.core

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

/** Persian (Jalaali) calendar conversion, ported from the widely used jalaali algorithm. */
data class JalaliDate(val year: Int, val month: Int, val day: Int)

object PersianCalendar {
    private val breaks = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    private fun div(a: Int, b: Int) = Math.floorDiv(a, b)
    private fun mod(a: Int, b: Int) = Math.floorMod(a, b)

    private data class JalCal(val leap: Int, val gy: Int, val march: Int)

    private fun jalCal(jy: Int, withoutLeap: Boolean): JalCal {
        val bl = breaks.size
        val gy = jy + 621
        var leapJ = -14
        var jp = breaks[0]
        var jm: Int
        var jump = 0
        var leap = 0
        if (jy < jp || jy >= breaks[bl - 1]) throw IllegalArgumentException("Invalid Jalaali year $jy")
        var i = 1
        while (i < bl) {
            jm = breaks[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += div(jump, 33) * 8 + div(mod(jump, 33), 4)
            jp = jm
            i++
        }
        var n = jy - jp
        leapJ += div(n, 33) * 8 + div(mod(n, 33) + 3, 4)
        if (mod(jump, 33) == 4 && jump - n == 4) leapJ += 1
        val leapG = div(gy, 4) - div((div(gy, 100) + 1) * 3, 4) - 150
        val march = 20 + leapJ - leapG
        if (!withoutLeap) {
            if (jump - n < 6) n = n - jump + div(jump + 4, 33) * 33
            leap = mod(mod(n + 1, 33) - 1, 4)
            if (leap == -1) leap = 4
        }
        return JalCal(leap, gy, march)
    }

    private fun g2d(gy: Int, gm: Int, gd: Int): Int {
        var d = div((gy + div(gm - 8, 6) + 100100) * 1461, 4) + div(153 * mod(gm + 9, 12) + 2, 5) + gd - 34840408
        d = d - div(div(gy + 100100 + div(gm - 8, 6), 100) * 3, 4) + 752
        return d
    }

    private fun d2g(jdn: Int): Triple<Int, Int, Int> {
        var j = 4 * jdn + 139361631
        j += div(div(4 * jdn + 183187720, 146097) * 3, 4) * 4 - 3908
        val i = div(mod(j, 1461), 4) * 5 + 308
        val gd = div(mod(i, 153), 5) + 1
        val gm = mod(div(i, 153), 12) + 1
        val gy = div(j, 1461) - 100100 + div(8 - gm, 6)
        return Triple(gy, gm, gd)
    }

    private fun j2d(jy: Int, jm: Int, jd: Int): Int {
        val r = jalCal(jy, true)
        return g2d(r.gy, 3, r.march) + (jm - 1) * 31 - div(jm, 7) * (jm - 7) + jd - 1
    }

    private fun d2j(jdn: Int): JalaliDate {
        val g = d2g(jdn)
        val gy = g.first
        var jy = gy - 621
        val r = jalCal(jy, false)
        val jdn1f = g2d(gy, 3, r.march)
        var k = jdn - jdn1f
        if (k >= 0) {
            if (k <= 185) return JalaliDate(jy, 1 + div(k, 31), mod(k, 31) + 1)
            k -= 186
        } else {
            jy -= 1
            k += 179
            if (r.leap == 1) k += 1
        }
        return JalaliDate(jy, 7 + div(k, 30), mod(k, 30) + 1)
    }

    fun toJalali(date: LocalDate): JalaliDate {
        val raw = d2j(date.toEpochDay().toInt() + 2440588)
        // Safety net: clamp any out-of-range month/day from edge-case conversions
        // so the UI never crashes. The Jalaali algorithm is correct in normal ranges
        // but we guard against any numeric overflow or unexpected input.
        val safeMonth = raw.month.coerceIn(1, 12)
        val safeDay = raw.day.coerceIn(1, 31)
        return JalaliDate(raw.year, safeMonth, safeDay)
    }

    fun toGregorian(jy: Int, jm: Int, jd: Int): LocalDate =
        LocalDate.ofEpochDay((j2d(jy, jm, jd) - 2440588).toLong())

    fun monthLength(jy: Int, jm: Int): Int = when {
        jm <= 6 -> 31
        jm <= 11 -> 30
        else -> if (isLeapYear(jy)) 30 else 29
    }

    fun isLeapYear(jy: Int): Boolean = jalCal(jy, false).leap == 0
}

object Dates {
    val zone: ZoneId get() = ZoneId.systemDefault()
    fun now(): Long = System.currentTimeMillis()
    fun startOfDay(millis: Long): Long = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()
    fun endOfDay(millis: Long): Long = toLocalDate(millis).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
    fun todayStart(): Long = startOfDay(now())
    fun toLocalDate(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    fun toLocalDateTime(millis: Long): LocalDateTime = Instant.ofEpochMilli(millis).atZone(zone).toLocalDateTime()
    fun fromDate(date: LocalDate, time: LocalTime = LocalTime.MIDNIGHT): Long = date.atTime(time).atZone(zone).toInstant().toEpochMilli()
    fun addDays(millis: Long, days: Long): Long = fromDate(toLocalDate(millis).plusDays(days))
    fun addMonths(millis: Long, months: Long): Long = fromDate(toLocalDate(millis).plusMonths(months))
    fun isSameDay(a: Long, b: Long): Boolean = toLocalDate(a) == toLocalDate(b)
    fun isToday(millis: Long): Boolean = toLocalDate(millis) == LocalDate.now(zone)
    fun isTomorrow(millis: Long): Boolean = toLocalDate(millis) == LocalDate.now(zone).plusDays(1)
    fun isYesterday(millis: Long): Boolean = toLocalDate(millis) == LocalDate.now(zone).minusDays(1)
    fun dayKey(millis: Long): String = toLocalDate(millis).toString()
    fun monthKey(millis: Long): String = toLocalDate(millis).toString().substring(0, 7)
    fun daysBetween(a: Long, b: Long): Long = ChronoUnit.DAYS.between(toLocalDate(a), toLocalDate(b))

    fun weekStart(date: LocalDate, persian: Boolean): LocalDate {
        val target = if (persian) DayOfWeek.SATURDAY else DayOfWeek.MONDAY
        var d = date
        while (d.dayOfWeek != target) d = d.minusDays(1)
        return d
    }

    fun weekDays(start: Long, count: Int = 7): List<Long> = (0 until count.coerceAtLeast(0)).map { addDays(start, it.toLong()) }
    fun daysInMonth(year: Int, month: Int): Int = LocalDate.of(year, month, 1).lengthOfMonth()
    fun startOfMonth(millis: Long): Long = fromDate(toLocalDate(millis).withDayOfMonth(1))
    fun monthDays(millis: Long): List<Long> {
        val d = toLocalDate(millis)
        return (1..d.lengthOfMonth()).map { fromDate(d.withDayOfMonth(it)) }
    }
}

/** Safe list access that never throws IndexOutOfBoundsException. Falls back to first or empty. */
private fun <T> List<T>.safeGet(index: Int, fallback: T): T =
    if (index in indices) this[index] else fallback

/** Human readable date/time formatting with Persian digit support. */
object Fmt {
    private val formattingLocale = Locale.US
    private val enMonths = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    private val enFullMonths = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    val enWeekdaysShort = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val enWeekdaysFull = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    fun faMonths(): List<String> = listOf("فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")
    fun faWeekdaysShort(): List<String> = DayOfWeek.entries.map { weekdayName(it, true) }
    fun faWeekdaysFull(): List<String> = DayOfWeek.entries.map { weekdayName(it, true) }
    fun faWeekdaysForDate(): List<String> = (0L..6L).map { weekdayName(DayOfWeek.SATURDAY.plus(it), true) }

    fun weekdayName(day: DayOfWeek, fa: Boolean, short: Boolean = true): String = if (fa) {
        when (day) {
            DayOfWeek.SATURDAY -> "شنبه"
            DayOfWeek.SUNDAY -> "یکشنبه"
            DayOfWeek.MONDAY -> "دوشنبه"
            DayOfWeek.TUESDAY -> "سه‌شنبه"
            DayOfWeek.WEDNESDAY -> "چهارشنبه"
            DayOfWeek.THURSDAY -> "پنجشنبه"
            DayOfWeek.FRIDAY -> "جمعه"
        }
    } else {
        val index = (day.value - 1).coerceIn(0, 6)
        if (short) enWeekdaysShort[index] else enWeekdaysFull[index]
    }

    fun digits(text: String, fa: Boolean): String {
        if (!fa) return text
        val map = mapOf('0' to '۰', '1' to '۱', '2' to '۲', '3' to '۳', '4' to '۴', '5' to '۵', '6' to '۶', '7' to '۷', '8' to '۸', '9' to '۹')
        return text.map { map[it] ?: it }.joinToString("")
    }

    fun number(value: Number, fa: Boolean = false): String {
        val raw = when (value) {
            is Double -> if (!value.isFinite()) "0" else if (abs(value - value.toLong()) < 0.005) value.toLong().toString() else String.format(formattingLocale, "%.2f", value)
            is Float -> if (!value.isFinite()) "0" else if (abs(value - value.toLong()) < 0.005) value.toLong().toString() else String.format(formattingLocale, "%.2f", value)
            else -> value.toString()
        }
        return digits(groupDigits(raw), fa)
    }

    fun groupDigits(raw: String): String {
        val parts = raw.split('.', limit = 2)
        val intPart = parts.firstOrNull().orEmpty().ifBlank { "0" }
        val negative = intPart.startsWith("-")
        val digitsOnly = if (negative) intPart.drop(1) else intPart
        val grouped = digitsOnly.reversed().chunked(3).joinToString(",").reversed()
        val sign = if (negative) "-" else ""
        return if (parts.size > 1) "$sign$grouped.${parts[1]}" else "$sign$grouped"
    }

    fun money(amount: Double, currency: String, fa: Boolean = false): String {
        val symbol = when (currency.uppercase()) {
            "USD" -> "$"; "EUR" -> "€"; "GBP" -> "£"; "IRR", "IRT" -> "﷼"; "AED" -> "د.إ"
            "TRY" -> "₺"; "JPY", "CNY" -> "¥"; "CAD" -> "C$"; "AUD" -> "A$"; "INR" -> "₹"
            else -> currency.uppercase()
        }
        val safeAmount = amount.takeIf { it.isFinite() } ?: 0.0
        val body = digits(groupDigits(String.format(formattingLocale, "%.2f", abs(safeAmount))), fa)
        val sign = if (safeAmount < 0) "-" else ""
        return if (currency.uppercase() in listOf("IRR", "IRT")) "$sign$body $symbol" else "$sign$symbol$body"
    }

    fun time(millis: Long, fa: Boolean = false): String {
        val t = Dates.toLocalDateTime(millis)
        return digits(String.format(formattingLocale, "%02d:%02d", t.hour, t.minute), fa)
    }

    fun time(hour: Int, minute: Int, fa: Boolean = false): String = digits(String.format(formattingLocale, "%02d:%02d", hour, minute), fa)

    fun date(millis: Long, fa: Boolean = false, includeYear: Boolean = true): String {
        return try {
            val d = Dates.toLocalDate(millis)
            if (fa) {
                val j = PersianCalendar.toJalali(d)
                val monthIdx = (j.month - 1).coerceIn(0, 11)
                val label = "${j.day} ${faMonths()[monthIdx]}" + if (includeYear) " ${j.year}" else ""
                digits(label, true)
            } else {
                val monthIdx = (d.monthValue - 1).coerceIn(0, 11)
                "${enMonths[monthIdx]} ${d.dayOfMonth}" + if (includeYear) ", ${d.year}" else ""
            }
        } catch (t: Throwable) {
            // Absolute last-resort fallback: never let date formatting crash the UI.
            Dates.toLocalDate(millis).toString()
        }
    }

    fun monthYear(millis: Long, fa: Boolean = false): String {
        return try {
            val d = Dates.toLocalDate(millis)
            if (fa) {
                val j = PersianCalendar.toJalali(d)
                val monthIdx = (j.month - 1).coerceIn(0, 11)
                digits("${faMonths()[monthIdx]} ${j.year}", true)
            } else {
                val monthIdx = (d.monthValue - 1).coerceIn(0, 11)
                "${enFullMonths[monthIdx]} ${d.year}"
            }
        } catch (t: Throwable) {
            Dates.toLocalDate(millis).toString().substring(0, 7)
        }
    }

    fun weekdayShort(millis: Long, fa: Boolean = false): String = try {
        weekdayName(Dates.toLocalDate(millis).dayOfWeek, fa)
    } catch (t: Throwable) {
        ""
    }

    fun duration(minutes: Int, fa: Boolean = false): String {
        val safeMinutes = minutes.coerceAtLeast(0)
        val h = safeMinutes / 60
        val m = safeMinutes % 60
        val text = when { h == 0 -> "${m}m"; m == 0 -> "${h}h"; else -> "${h}h ${m}m" }
        return digits(text, fa)
    }

    fun relative(millis: Long, fa: Boolean = false): String = when {
        Dates.isToday(millis) -> if (fa) "امروز" else "Today"
        Dates.isTomorrow(millis) -> if (fa) "فردا" else "Tomorrow"
        Dates.isYesterday(millis) -> if (fa) "دیروز" else "Yesterday"
        else -> date(millis, fa, includeYear = Dates.toLocalDate(millis).year != LocalDate.now(Dates.zone).year)
    }
}
