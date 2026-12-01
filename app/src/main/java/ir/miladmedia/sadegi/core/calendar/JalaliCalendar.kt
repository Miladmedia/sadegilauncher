package ir.miladmedia.sadegi.core.calendar

import java.util.Calendar
import java.util.GregorianCalendar

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val dayOfWeek: Int
) {
    val monthName: String
        get() = MONTH_NAMES.getOrElse(month - 1) { "" }

    val weekDayName: String
        get() = when (dayOfWeek) {
            Calendar.SATURDAY -> "شنبه"
            Calendar.SUNDAY -> "یک‌شنبه"
            Calendar.MONDAY -> "دوشنبه"
            Calendar.TUESDAY -> "سه‌شنبه"
            Calendar.WEDNESDAY -> "چهارشنبه"
            Calendar.THURSDAY -> "پنج‌شنبه"
            Calendar.FRIDAY -> "جمعه"
            else -> ""
        }

    val occasion: String?
        get() = PERSIAN_OCCASIONS[month to day]

    fun formattedFull(): String = "$weekDayName $day $monthName $year"

    companion object {
        private val MONTH_NAMES = listOf(
            "فروردین", "اردیبهشت", "خرداد",
            "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر",
            "دی", "بهمن", "اسفند"
        )

        private val PERSIAN_OCCASIONS = mapOf(
            (1 to 1) to "جشن نوروز",
            (1 to 12) to "روز جمهوری اسلامی",
            (1 to 13) to "روز طبیعت (سیزده‌بدر)",
            (2 to 12) to "روز معلم",
            (3 to 14) to "رحلت امام خمینی (ره)",
            (3 to 15) to "قیام ۱۵ خرداد",
            (6 to 31) to "شروع هفته دفاع مقدس",
            (9 to 16) to "روز دانشجو",
            (9 to 30) to "شب یلدا",
            (11 to 22) to "پیروزی انقلاب اسلامی",
            (12 to 29) to "روز ملی شدن صنعت نفت"
        )
    }
}

object JalaliCalendar {

    fun today(): JalaliDate {
        val cal = Calendar.getInstance()
        return fromGregorian(
            gYear = cal.get(Calendar.YEAR),
            gMonth = cal.get(Calendar.MONTH) + 1,
            gDay = cal.get(Calendar.DAY_OF_MONTH),
            dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        )
    }

    fun fromGregorian(gYear: Int, gMonth: Int, gDay: Int, dayOfWeek: Int = Calendar.SATURDAY): JalaliDate {
        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy = gYear - 1600
        val gm = gMonth - 1
        val gd = gDay - 1

        var gDayNo = 365 * gy + (gy + 3) / 4 - (gy + 99) / 100 + (gy + 399) / 400
        gDayNo += gDaysInMonth[gm] + gd
        if (gm > 1 && ((gYear % 4 == 0 && gYear % 100 != 0) || (gYear % 400 == 0))) {
            gDayNo++
        }

        var jDayNo = gDayNo - 79
        val jNp = jDayNo / 12053
        jDayNo %= 12053

        var jy = 979 + 33 * jNp + 4 * (jDayNo / 1461)
        jDayNo %= 1461

        if (jDayNo >= 366) {
            jy += (jDayNo - 1) / 365
            jDayNo = (jDayNo - 1) % 365
        }

        val jm: Int
        val jd: Int
        if (jDayNo < 186) {
            jm = 1 + jDayNo / 31
            jd = 1 + (jDayNo % 31)
        } else {
            jm = 7 + (jDayNo - 186) / 30
            jd = 1 + ((jDayNo - 186) % 30)
        }
        return JalaliDate(year = jy, month = jm, day = jd, dayOfWeek = dayOfWeek)
    }

    fun isLeapYear(jYear: Int): Boolean {
        val matches = intArrayOf(1, 5, 9, 13, 17, 22, 26, 30)
        return ((jYear - 474) % 2820 + 474 + 38) * 682 % 2816 < 682 ||
            matches.contains(jYear % 33)
    }

    fun daysInMonth(jYear: Int, jMonth: Int): Int = when {
        jMonth in 1..6 -> 31
        jMonth in 7..11 -> 30
        jMonth == 12 -> if (isLeapYear(jYear)) 30 else 29
        else -> 30
    }

    fun addMonths(year: Int, month: Int, offset: Int): Pair<Int, Int> {
        val totalMonths = (year * 12 + (month - 1)) + offset
        val newYear = totalMonths.floorDiv(12)
        val newMonth = totalMonths.mod(12) + 1
        return newYear to newMonth
    }

    fun toGregorian(jYear: Int, jMonth: Int, jDay: Int): Triple<Int, Int, Int> {
        val jy = jYear - 979
        val jm = jMonth - 1
        val jd = jDay - 1

        var jDayNo = 365 * jy + (jy / 33) * 8 + (jy % 33 + 3) / 4
        jDayNo += if (jm < 6) jm * 31 else 6 * 31 + (jm - 6) * 30
        jDayNo += jd

        var gDayNo = jDayNo + 79
        var gy = 1600 + 400 * (gDayNo / 146097)
        gDayNo %= 146097

        var leap = true
        if (gDayNo >= 36525) {
            gDayNo--
            gy += 100 * (gDayNo / 36524)
            gDayNo %= 36524
            if (gDayNo >= 365) gDayNo++ else leap = false
        }

        gy += 4 * (gDayNo / 1461)
        gDayNo %= 1461
        if (gDayNo >= 366) {
            leap = false
            gDayNo--
            gy += gDayNo / 365
            gDayNo %= 365
        }

        val gDaysInMonth = intArrayOf(31, if (leap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 0
        while (gm < 12 && gDayNo >= gDaysInMonth[gm]) {
            gDayNo -= gDaysInMonth[gm]
            gm++
        }
        return Triple(gy, gm + 1, gDayNo + 1)
    }

    fun toPersianDigits(input: String): String {
        val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        return buildString(input.length) {
            for (ch in input) {
                if (ch in '0'..'9') append(persian[ch - '0']) else append(ch)
            }
        }
    }
}
