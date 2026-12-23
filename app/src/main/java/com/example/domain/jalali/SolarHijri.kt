package com.example.domain.jalali

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

/**
 * Immutable Iranian Solar Hijri (Jalali) calendar date.
 */
data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<JalaliDate> {

    override fun compareTo(other: JalaliDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    val monthName: String
        get() = SolarHijri.MONTH_NAMES.getOrElse(month - 1) { "" }

    fun localizedMonthName(isEnglish: Boolean = false): String =
        SolarHijri.monthName(month, isEnglish)

    val shortMonthName: String
        get() = monthName

    /** Returns canonical YYYY/MM/DD ASCII key for sorting and duplicate checks. */
    fun toIsoKey(): String = String.format(Locale.US, "%04d/%02d/%02d", year, month, day)

    /** Formats date as YYYY/MM/DD with Persian or English numerals. */
    fun formatNumeric(usePersianDigits: Boolean = true): String {
        val raw = toIsoKey()
        return if (usePersianDigits) PersianDigits.toPersian(raw) else raw
    }

    /** Formats date as "۱۵ آبان ۱۴۰۴" or "15 Aban 1404". */
    fun formatLong(usePersianDigits: Boolean = true, isEnglish: Boolean = false): String {
        val raw = "$day ${localizedMonthName(isEnglish)} $year"
        return if (usePersianDigits) PersianDigits.toPersian(raw) else raw
    }

    /** Formats date as "۱۵ آبان" or "15 Aban". */
    fun formatDayMonth(usePersianDigits: Boolean = true, isEnglish: Boolean = false): String {
        val raw = "$day ${localizedMonthName(isEnglish)}"
        return if (usePersianDigits) PersianDigits.toPersian(raw) else raw
    }

    fun toEpochMillis(): Long = SolarHijri.jalaliToEpochMillis(year, month, day)
}

/**
 * Accurate Gregorian <-> Iranian Solar Hijri (Jalali) converter based on the Jalaali algorithm.
 */
object SolarHijri {

    val MONTH_NAMES = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    val MONTH_NAMES_EN = listOf(
        "Farvardin", "Ordibehesht", "Khordad",
        "Tir", "Mordad", "Shahrivar",
        "Mehr", "Aban", "Azar",
        "Dey", "Bahman", "Esfand"
    )

    fun monthName(month: Int, isEnglish: Boolean = false): String {
        val list = if (isEnglish) MONTH_NAMES_EN else MONTH_NAMES
        return list.getOrElse(month - 1) { "" }
    }

    private val TEHRAN_TZ: TimeZone = TimeZone.getTimeZone("Asia/Tehran")

    fun today(): JalaliDate = epochMillisToJalali(System.currentTimeMillis())

    fun epochMillisToJalali(epochMillis: Long): JalaliDate {
        val cal = Calendar.getInstance(TEHRAN_TZ).apply {
            timeInMillis = epochMillis
        }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        return gregorianToJalali(gy, gm, gd)
    }

    fun jalaliToEpochMillis(jy: Int, jm: Int, jd: Int): Long {
        val (gy, gm, gd) = jalaliToGregorian(jy, jm, jd)
        val cal = Calendar.getInstance(TEHRAN_TZ).apply {
            clear()
            set(gy, gm - 1, gd, 12, 0, 0)
        }
        return cal.timeInMillis
    }

    fun isLeapJalaliYear(jy: Int): Boolean {
        val breaks = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
            1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
        )
        var jp = breaks[0]
        var jump = 0
        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp
            if (jy < jm) break
            jp = jm
        }
        var n = jy - jp
        if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
        var leap = (((n + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4
        return leap == 0
    }

    fun daysInMonth(jy: Int, jm: Int): Int = when {
        jm in 1..6 -> 31
        jm in 7..11 -> 30
        jm == 12 -> if (isLeapJalaliYear(jy)) 30 else 29
        else -> 30
    }

    fun addDays(date: JalaliDate, deltaDays: Int): JalaliDate {
        val millis = date.toEpochMillis() + deltaDays.toLong() * 86_400_000L
        return epochMillisToJalali(millis)
    }

    fun addMonths(date: JalaliDate, deltaMonths: Int): JalaliDate {
        val total = (date.year * 12 + (date.month - 1)) + deltaMonths
        val newYear = total / 12
        val newMonth = (total % 12) + 1
        val safeDay = date.day.coerceAtMost(daysInMonth(newYear, newMonth))
        return JalaliDate(newYear, newMonth, safeDay)
    }

    fun daysBetween(from: JalaliDate, to: JalaliDate): Long {
        return (to.toEpochMillis() - from.toEpochMillis()) / 86_400_000L
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }

    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val jyAdj = jy + 1595
        var days = -355668 + (365 * jyAdj) + ((jyAdj / 33) * 8) +
            (((jyAdj % 33) + 3) / 4) + jd +
            if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val isLeap = ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0))
        val salA = intArrayOf(0, 31, if (isLeap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 0
        while (gm < 13 && gd > salA[gm]) {
            gd -= salA[gm]
            gm++
        }
        return Triple(gy, gm, gd)
    }

    fun parseIsoKey(key: String): JalaliDate? {
        val ascii = PersianDigits.toEnglish(key.trim())
        val parts = ascii.split('/', '-')
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12) return null
        val maxD = daysInMonth(y, m)
        if (d !in 1..maxD) return null
        return JalaliDate(y, m, d)
    }
}

/**
 * Helpers for Persian/English digit conversion and clean financial number formatting.
 */
object PersianDigits {

    private val PERSIAN_CHARS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val ARABIC_CHARS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toPersian(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when {
                ch in '0'..'9' -> sb.append(PERSIAN_CHARS[ch - '0'])
                ch in '٠'..'٩' -> sb.append(PERSIAN_CHARS[ch - '٠'])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglish(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when {
                ch in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
                ch in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
                ch == '٫' || ch == '،' -> sb.append('.')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /** Parses user-entered Persian or English decimal number safely. */
    fun parseDoubleOrNull(raw: String): Double? {
        val normalized = toEnglish(raw)
            .replace(",", "")
            .replace(" ", "")
            .replace("\u200C", "")
            .trim()
        if (normalized.isEmpty()) return null
        return normalized.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
    }

    /** Formats a financial value cleanly with smart decimal precision and optional separators. */
    fun formatPrice(value: Double, usePersianDigits: Boolean = true, compact: Boolean = false): String {
        val absVal = abs(value)
        val formatted = when {
            compact && absVal >= 1_000_000.0 -> {
                String.format(Locale.US, "%.2fM", value / 1_000_000.0)
            }
            compact && absVal >= 10_000.0 -> {
                String.format(Locale.US, "%,.0f", value)
            }
            absVal >= 1000.0 -> {
                if (absVal % 1.0 == 0.0) {
                    String.format(Locale.US, "%,.0f", value)
                } else {
                    String.format(Locale.US, "%,.1f", value)
                }
            }
            absVal >= 100.0 -> String.format(Locale.US, "%.1f", value)
            else -> String.format(Locale.US, "%.2f", value).trimEnd('0').let {
                if (it.endsWith('.')) "${it}0" else it
            }
        }
        return if (usePersianDigits) toPersian(formatted) else formatted
    }

    /** Formats axis ticks concisely. */
    fun formatAxisValue(value: Double, usePersianDigits: Boolean = true): String {
        val raw = when {
            abs(value) >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
            abs(value) >= 10_000 -> String.format(Locale.US, "%.0fk", value / 1_000.0)
            abs(value) >= 100 -> String.format(Locale.US, "%.0f", value)
            value % 1.0 == 0.0 -> String.format(Locale.US, "%.0f", value)
            else -> String.format(Locale.US, "%.1f", value)
        }
        return if (usePersianDigits) toPersian(raw) else raw
    }

    /** Formats percentage delta with sign and Persian percent symbol. */
    fun formatPercent(value: Double, usePersianDigits: Boolean = true): String {
        val sign = when {
            value > 0.005 -> "+"
            value < -0.005 -> "-"
            else -> ""
        }
        val num = String.format(Locale.US, "%.1f", abs(value))
        val out = if (usePersianDigits) "$sign${toPersian(num)}٪" else "$sign$num%"
        return out
    }
}
