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
        val monthNames = listOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )
        return "$dayOfWeekName ${toPersianDigits(day)} ${monthNames[month - 1]} ${toPersianDigits(year)}"
    }

    companion object {
        fun toPersianDigits(number: Int): String {
            val persianChars = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
            return number.toString().map { char ->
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
