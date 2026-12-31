package com.melkpro.app.core.common

import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

object PersianUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String = buildString {
        input.forEach { ch ->
            if (ch in '0'..'9') append(persianDigits[ch - '0']) else append(ch)
        }
    }

    fun toEnglishDigits(input: String): String = buildString {
        input.forEach { ch ->
            when (ch) {
                in '۰'..'۹' -> append(ch - '۰')
                in '٠'..'٩' -> append(ch - '٠')
                in '0'..'9' -> append(ch)
                else -> append(ch)
            }
        }
    }

    /** Normalizes Persian/Arabic letters and digits for reliable local search. */
    fun normalize(input: String): String = toEnglishDigits(input)
        .replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک').replace('ۀ', 'ه')
        .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
        .trim().lowercase(Locale.getDefault()).replace(Regex("\\s+"), " ")

    fun parseMoney(input: String): Long =
        toEnglishDigits(input).replace(",", "").replace("،", "").trim().toLongOrNull() ?: 0L

    fun parseNumber(input: String): Int =
        toEnglishDigits(input).trim().toIntOrNull() ?: 0

    fun formatToman(amount: Long): String {
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
        return "${toPersianDigits(formatted)} تومان"
    }

    fun formatCompactToman(amount: Long): String {
        val abs = kotlin.math.abs(amount)
        val sign = if (amount < 0) "−" else ""
        return when {
            abs >= 1_000_000_000_000L -> "$sign${toPersianDigits("%.1f".format(abs / 1_000_000_000_000.0))} هزار میلیارد"
            abs >= 1_000_000_000L -> "$sign${toPersianDigits("%.1f".format(abs / 1_000_000_000.0))} میلیارد"
            abs >= 1_000_000L -> "$sign${toPersianDigits("%.1f".format(abs / 1_000_000.0))} میلیون"
            abs >= 1_000L -> "$sign${toPersianDigits("%.1f".format(abs / 1_000.0))} هزار"
            else -> toPersianDigits(abs.toString())
        } + " تومان"
    }

    fun jalaliParts(timestampMs: Long): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + gd + gdm[gm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
        val jd = if (days < 186) 1 + days % 31 else 1 + (days - 186) % 30
        return Triple(jy, jm, jd)
    }

    /** Converts a Jalali date to epoch milliseconds at the start of that day. */
    fun jalaliToMillis(jy: Int, jm: Int, jd: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        var jyAdjusted = jy
        var jmAdjusted = jm
        var year = 621 + jyAdjusted
        if (jmAdjusted > 9) {
            year++
            jmAdjusted -= 9
        } else {
            jmAdjusted += 3
        }
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        var dayOfYear = gdm[jmAdjusted - 1] + jd - 1
        val isLeap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0
        if (isLeap && jmAdjusted > 2) dayOfYear += 1
        cal.set(year, jmAdjusted - 1, 1)
        cal.add(Calendar.DAY_OF_YEAR, dayOfYear)
        return cal.timeInMillis
    }

    fun formatJalaliDate(timestampMs: Long): String {
        if (timestampMs <= 0L) return "تعیین نشده"
        val (jy, jm, jd) = jalaliParts(timestampMs)
        return toPersianDigits("%04d/%02d/%02d".format(jy, jm, jd))
    }

    fun formatJalaliDateTime(timestampMs: Long): String {
        if (timestampMs <= 0L) return "تعیین نشده"
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val time = toPersianDigits("%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)))
        return "${formatJalaliDate(timestampMs)} • $time"
    }

    fun sameJalaliDay(a: Long, b: Long): Boolean {
        val pa = jalaliParts(a)
        val pb = jalaliParts(b)
        return pa == pb
    }

    fun monthLabel(jm: Int): String = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    ).getOrElse(jm - 1) { "" }

    fun daysAgo(timestampMs: Long): Int {
        val now = System.currentTimeMillis()
        return ((now - timestampMs) / 86_400_000L).toInt()
    }

    fun toPersianPercent(value: Double): String = toPersianDigits("%.0f".format(value)) + "٪"
}
