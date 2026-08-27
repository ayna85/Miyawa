package com.example.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Mathematical conversion between Gregorian and Ethiopian (Ge'ez) calendar.
 * Ethiopian year has 12 months of 30 days and a 13th month (Pagume) of 5 days (6 in leap year).
 */
object EthiopianCalendarHelper {

    val MONTH_NAMES_EN = listOf(
        "Meskerem", "Tikimt", "Hidar", "Tahsas", "Tir", "Yakatit",
        "Megabit", "Miazia", "Ginbot", "Sene", "Hamle", "Nehase", "Pagume"
    )

    val MONTH_NAMES_AM = listOf(
        "መስከረም", "ጥቅምት", "ኅዳር", "ታኅሣሥ", "ጥር", "የካቲት",
        "መጋቢት", "ሚያዝያ", "ግንቦት", "ሰኔ", "ሐምሌ", "ነሐሴ", "ጳጉሜ"
    )

    // JDN of Ethiopian Epoch (Meskerem 1, 1 E.C. = August 29, 8 A.D. Julian)
    private const val ETHIOPIC_EPOCH = 1723856

    /**
     * Converts Gregorian Year, Month (1-12), Day (1-31) to Julian Day Number (JDN)
     */
    fun gregorianToJdn(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365L * y + y / 4 - y / 100 + y / 400 - 32045
    }

    /**
     * Converts JDN to Gregorian (Year, Month 1-12, Day 1-31)
     */
    fun jdnToGregorian(jdn: Long): Triple<Int, Int, Int> {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = (e - (153 * m + 2) / 5 + 1).toInt()
        val month = (m + 3 - 12 * (m / 10)).toInt()
        val year = (100 * b + d - 4800 + m / 10).toInt()
        return Triple(year, month, day)
    }

    /**
     * Converts JDN to Ethiopian (Year, Month 1-13, Day 1-30)
     */
    fun jdnToEthiopian(jdn: Long): Triple<Int, Int, Int> {
        val r = (jdn - ETHIOPIC_EPOCH) % 1461
        val n = (r % 365) + 365 * (r / 1460)
        val year = 4 * ((jdn - ETHIOPIC_EPOCH) / 1461) + (r / 365) - (r / 1460) + 1
        val month = (n / 30) + 1
        val day = (n % 30) + 1
        return Triple(year.toInt(), month.toInt(), day.toInt())
    }

    /**
     * Converts Ethiopian (Year, Month 1-13, Day 1-30) to JDN
     */
    fun ethiopianToJdn(year: Int, month: Int, day: Int): Long {
        return (ETHIOPIC_EPOCH + 365L * (year - 1) + (year / 4) + 30 * (month - 1) + day - 1)
    }

    /**
     * Converts Gregorian date to Ethiopian date (Year, Month 1-13, Day 1-30)
     */
    fun gregorianToEthiopian(year: Int, month: Int, day: Int): Triple<Int, Int, Int> {
        val jdn = gregorianToJdn(year, month, day)
        return jdnToEthiopian(jdn)
    }

    /**
     * Converts Ethiopian date to Gregorian date (Year, Month 1-12, Day 1-31)
     */
    fun ethiopianToGregorian(eYear: Int, eMonth: Int, eDay: Int): Triple<Int, Int, Int> {
        val jdn = ethiopianToJdn(eYear, eMonth, eDay)
        return jdnToGregorian(jdn)
    }

    fun isEthiopianLeapYear(year: Int): Boolean {
        return (year % 4 == 3)
    }

    fun getDaysInEthiopianMonth(year: Int, month: Int): Int {
        return if (month in 1..12) {
            30
        } else if (month == 13) {
            if (isEthiopianLeapYear(year)) 6 else 5
        } else {
            30
        }
    }

    fun getMonthName(month: Int, amharic: Boolean = false): String {
        val index = (month - 1).coerceIn(0, 12)
        return if (amharic) MONTH_NAMES_AM[index] else MONTH_NAMES_EN[index]
    }

    fun formatEthiopian(eYear: Int, eMonth: Int, eDay: Int, format: String = "DD/MM/YYYY"): String {
        val monthStr = eMonth.toString().padStart(2, '0')
        val dayStr = eDay.toString().padStart(2, '0')
        val monthName = getMonthName(eMonth, false)
        return when (format) {
            "DD/MM/YYYY" -> "$dayStr/$monthStr/$eYear E.C."
            "YYYY-MM-DD" -> "$eYear-$monthStr-$dayStr E.C."
            "MM/DD/YYYY" -> "$monthStr/$dayStr/$eYear E.C."
            "Month DD, YYYY" -> "$monthName $eDay, $eYear E.C."
            else -> "$dayStr/$monthStr/$eYear E.C."
        }
    }

    fun getCurrentEthiopianDate(): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance()
        return gregorianToEthiopian(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun parseDateToIso(dateStr: String): String {
        return try {
            val trimmed = dateStr.trim()
            if (trimmed.contains("E.C.")) {
                // Parse Ethiopian string to ISO Gregorian
                val clean = trimmed.replace("E.C.", "").trim()
                val parts = clean.split("/", "-", " ")
                if (parts.size >= 3) {
                    val y = parts.last().toIntOrNull() ?: 2016
                    val m = parts[1].toIntOrNull() ?: 1
                    val d = parts[0].toIntOrNull() ?: 1
                    val (gy, gm, gd) = ethiopianToGregorian(y, m, d)
                    String.format(Locale.US, "%04d-%02d-%02d", gy, gm, gd)
                } else trimmed
            } else {
                trimmed
            }
        } catch (e: Exception) {
            dateStr
        }
    }
}
