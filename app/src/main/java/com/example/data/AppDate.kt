package com.example.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class AppDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
) : Comparable<AppDate> {

    val key: String
        get() = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    override fun compareTo(other: AppDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    /** 1 = Monday, ..., 7 = Sunday */
    fun dayOfWeek(): Int {
        val cal = Calendar.getInstance(UzbekDateFormat.uzbekistanTimeZone).apply {
            clear()
            set(year, month - 1, day)
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun dayOfYear(): Int {
        val cal = Calendar.getInstance(UzbekDateFormat.uzbekistanTimeZone).apply {
            clear()
            set(year, month - 1, day)
        }
        return cal.get(Calendar.DAY_OF_YEAR)
    }

    fun daysInYear(): Int {
        val cal = Calendar.getInstance(UzbekDateFormat.uzbekistanTimeZone).apply {
            clear()
            set(year, month - 1, day)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_YEAR)
    }

    fun weekOfYear(): Int {
        val cal = Calendar.getInstance(UzbekDateFormat.uzbekistanTimeZone).apply {
            clear()
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            set(year, month - 1, day)
        }
        return cal.get(Calendar.WEEK_OF_YEAR)
    }

    fun monthName(): String = UzbekDateFormat.monthName(month)

    fun dayOfWeekName(): String = UzbekDateFormat.weekdayFull(dayOfWeek())

    fun formattedFull(): String =
        "${dayOfWeekName()}, $day-${monthName().lowercase(Locale.ROOT)} $year"

    fun formattedShort(): String =
        "$day-${monthName().lowercase(Locale.ROOT)}"

    companion object {
        fun today(): AppDate {
            val cal = Calendar.getInstance(UzbekDateFormat.uzbekistanTimeZone)
            return AppDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }
    }
}

data class YearMonthValue(
    val year: Int,
    val month: Int, // 1..12
) {
    fun title(): String = "${UzbekDateFormat.monthName(month)} $year"

    fun previous(): YearMonthValue =
        if (month == 1) YearMonthValue(year - 1, 12) else YearMonthValue(year, month - 1)

    fun next(): YearMonthValue =
        if (month == 12) YearMonthValue(year + 1, 1) else YearMonthValue(year, month + 1)

    fun daysInMonth(): Int {
        val cal = Calendar.getInstance(UzbekDateFormat.uzbekistanTimeZone).apply {
            clear()
            set(year, month - 1, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** Returns 42 cells (or 35) starting on Monday, null for leading/trailing empty slots */
    fun buildCalendarGrid(): List<AppDate?> {
        val firstDay = AppDate(year, month, 1)
        val leadingEmpty = firstDay.dayOfWeek() - 1 // Monday=0 .. Sunday=6
        val totalDays = daysInMonth()
        val cells = mutableListOf<AppDate?>()
        repeat(leadingEmpty) { cells.add(null) }
        for (d in 1..totalDays) {
            cells.add(AppDate(year, month, d))
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    companion object {
        fun current(): YearMonthValue {
            val today = AppDate.today()
            return YearMonthValue(today.year, today.month)
        }
    }
}

object UzbekDateFormat {
    val uzbekistanTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Tashkent")

    private val months = listOf(
        "Yanvar", "Fevral", "Mart", "Aprel", "May", "Iyun",
        "Iyul", "Avgust", "Sentabr", "Oktabr", "Noyabr", "Dekabr"
    )

    private val weekdaysFull = listOf(
        "Dushanba", "Seshanba", "Chorshanba", "Payshanba",
        "Juma", "Shanba", "Yakshanba"
    )

    val weekdaysShort = listOf("Du", "Se", "Ch", "Pa", "Ju", "Sh", "Ya")

    fun monthName(month: Int): String = months.getOrElse(month - 1) { "" }

    fun weekdayFull(dayOfWeek: Int): String = weekdaysFull.getOrElse(dayOfWeek - 1) { "" }

    fun formatElapsed(millis: Long, includeHoursIfNeeded: Boolean = true): String {
        val safe = millis.coerceAtLeast(0L)
        val totalSeconds = safe / 1000L
        val centiseconds = (safe % 1000L) / 10L
        val seconds = totalSeconds % 60L
        val minutes = (totalSeconds / 60L) % 60L
        val hours = totalSeconds / 3600L
        return if (includeHoursIfNeeded && hours > 0L) {
            String.format(Locale.US, "%02d:%02d:%02d.%02d", hours, minutes, seconds, centiseconds)
        } else {
            String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centiseconds)
        }
    }

    fun formatLapShort(millis: Long): String {
        val safe = millis.coerceAtLeast(0L)
        val totalSeconds = safe / 1000L
        val centiseconds = (safe % 1000L) / 10L
        val seconds = totalSeconds % 60L
        val minutes = totalSeconds / 60L
        return String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centiseconds)
    }
}
