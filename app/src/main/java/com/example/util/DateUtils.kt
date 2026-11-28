package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class YearMonthKey(
    val year: Int,
    val month: Int // 0-indexed (Calendar.JANUARY = 0 .. Calendar.DECEMBER = 11)
) : Comparable<YearMonthKey> {
    override fun compareTo(other: YearMonthKey): Int {
        return if (year != other.year) year.compareTo(other.year) else month.compareTo(other.month)
    }

    fun previous(): YearMonthKey =
        if (month == Calendar.JANUARY) YearMonthKey(year - 1, Calendar.DECEMBER)
        else YearMonthKey(year, month - 1)

    fun next(): YearMonthKey =
        if (month == Calendar.DECEMBER) YearMonthKey(year + 1, Calendar.JANUARY)
        else YearMonthKey(year, month + 1)

    fun startMillis(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun endMillis(): Long = next().startMillis()

    fun daysInMonth(): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun formatMonthYear(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun formatShortMonth(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
    }

    companion object {
        fun current(): YearMonthKey {
            val cal = Calendar.getInstance()
            return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
        }

        fun fromMillis(millis: Long): YearMonthKey {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
        }
    }
}

object DateUtils {
    fun startOfDayMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun dayOfMonth(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.DAY_OF_MONTH)
    }

    fun formatDayHeader(dayStartMillis: Long): String {
        val todayStart = startOfDayMillis(System.currentTimeMillis())
        val yesterdayCal = Calendar.getInstance().apply {
            timeInMillis = todayStart
            add(Calendar.DAY_OF_MONTH, -1)
        }
        val yesterdayStart = yesterdayCal.timeInMillis

        return when (dayStartMillis) {
            todayStart -> "Today"
            yesterdayStart -> "Yesterday"
            else -> SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date(dayStartMillis))
        }
    }

    fun formatFullDate(millis: Long): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
    }

    fun elapsedDaysInMonth(month: YearMonthKey): Int {
        val current = YearMonthKey.current()
        return when {
            month < current -> month.daysInMonth()
            month > current -> 1
            else -> Calendar.getInstance().get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
        }
    }
}
