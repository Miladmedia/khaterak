package com.khaterak.app.core.calendar

import java.time.DayOfWeek
import java.time.LocalDate

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val dayOfWeekName: String
) {
    fun formatFull(): String {
        return "$dayOfWeekName ${toPersianDigits(day)} ${getMonthName(month)} ${toPersianDigits(year)}"
    }

    fun formatShort(): String {
        return "${toPersianDigits(day)} ${getMonthName(month)} ${toPersianDigits(year)}"
    }

    companion object {
        private val monthNames = listOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )

        fun getMonthName(month: Int): String = monthNames.getOrElse(month - 1) { "" }

        fun getDaysInMonth(year: Int, month: Int): Int {
            return when {
                month in 1..6 -> 31
                month in 7..11 -> 30
                else -> if (isLeapYear(year)) 30 else 29
            }
        }

        fun isLeapYear(year: Int): Boolean {
            val breaks = intArrayOf(-61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178)
            var jp = breaks[0]
            var jump = 0
            for (i in 1 until breaks.size) {
                val jm = breaks[i]
                jump = jm - jp
                if (year < jm) break
                jp = jm
            }
            var n = year - jp
            if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
            var leap = (((n + 1) % 33) - 1) % 4
            if (leap == -1) leap = 4
            return leap == 0
        }

        fun toPersianDigits(number: Int): String = toPersianDigits(number.toString())

        fun toPersianDigits(input: String): String {
            val persianChars = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
            return input.map { char ->
                if (char.isDigit()) persianChars[char - '0'] else char
            }.joinToString("")
        }
    }
}

object JalaliDateConverter {
    fun fromGregorian(date: LocalDate): JalaliDate {
        val gY = date.year
        val gM = date.monthValue
        val gD = date.dayOfMonth

        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gM > 2) (gY + 1) else gY
        var days = 355666 + (365 * gY) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gD + gDaysInMonth[gM - 1]
        var jY = -1595 + (33 * (days / 12053))
        days %= 12053
        jY += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jY += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jM = if (days < 186) 1 + (days / 31) else 7 + ((days - 186) / 30)
        val jD = 1 + if (days < 186) (days % 31) else ((days - 186) % 30)

        val weekDay = when (date.dayOfWeek) {
            DayOfWeek.SATURDAY -> "شنبه"
            DayOfWeek.SUNDAY -> "یک‌شنبه"
            DayOfWeek.MONDAY -> "دوشنبه"
            DayOfWeek.TUESDAY -> "سه‌شنبه"
            DayOfWeek.WEDNESDAY -> "چهارشنبه"
            DayOfWeek.THURSDAY -> "پنج‌شنبه"
            DayOfWeek.FRIDAY -> "جمعه"
        }
        return JalaliDate(jY, jM, jD, weekDay)
    }
}
