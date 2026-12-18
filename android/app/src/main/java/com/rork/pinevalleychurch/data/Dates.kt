package com.rork.pinevalleychurch.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Date parsing/formatting helpers (java.util based for minSdk 24 compatibility).
 * Handles ISO8601 with or without fractional seconds, plus plain yyyy-MM-dd.
 */
object Dates {

    /** Parses Supabase/YouTube date strings into epoch millis. */
    fun parseIso(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        var str = raw.trim()

        // Plain date
        if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(str)) {
            return runCatching {
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                fmt.timeZone = TimeZone.getDefault()
                fmt.parse(str)?.time
            }.getOrNull()
        }

        // Normalize: Z -> +0000, +HH:MM -> +HHMM, trim fractional seconds to 3 digits
        str = str.replace("Z", "+0000")
        str = Regex("([+-]\\d{2}):(\\d{2})$").replace(str) { m ->
            "${m.groupValues[1]}${m.groupValues[2]}"
        }
        str = Regex("\\.(\\d{1,9})").replace(str) { m ->
            "." + m.groupValues[1].take(3).padEnd(3, '0')
        }

        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.US)
                if (!pattern.endsWith("Z")) fmt.timeZone = TimeZone.getTimeZone("UTC")
                fmt.parse(str)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    /** Combines a yyyy-MM-dd date string with an HH:mm:ss time string in the local timezone. */
    fun combineDateAndTime(dateMillis: Long, time: String?): Long {
        if (time.isNullOrBlank()) return dateMillis
        val dateStr = format(dateMillis, "yyyy-MM-dd")
        return runCatching {
            val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            fmt.timeZone = TimeZone.getDefault()
            fmt.parse("$dateStr $time")?.time
        }.getOrNull() ?: dateMillis
    }

    fun format(millis: Long, pattern: String): String {
        val fmt = SimpleDateFormat(pattern, Locale.US)
        return fmt.format(Date(millis))
    }

    fun isSameDay(a: Long, b: Long): Boolean {
        val calA = Calendar.getInstance().apply { timeInMillis = a }
        val calB = Calendar.getInstance().apply { timeInMillis = b }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
            calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }

    fun isToday(millis: Long): Boolean = isSameDay(millis, System.currentTimeMillis())

    fun startOfToday(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /** Next Sunday at 10:30 AM local time. */
    fun nextSunday1030(): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance()
        target.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        target.set(Calendar.HOUR_OF_DAY, 10)
        target.set(Calendar.MINUTE, 30)
        target.set(Calendar.SECOND, 0)
        target.set(Calendar.MILLISECOND, 0)
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.WEEK_OF_YEAR, 1)
        }
        return target.timeInMillis
    }

    fun nextWeekday(weekday: Int, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        while (cal.get(Calendar.DAY_OF_WEEK) != weekday) {
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun futureDate(days: Int, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, days)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
