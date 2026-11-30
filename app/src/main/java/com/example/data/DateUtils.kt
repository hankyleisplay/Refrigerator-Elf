package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Timezone-safe calendar date utilities for accurate shelf-life calculations.
 * Avoids raw millisecond truncation bugs and Daylight Saving Time 23h/25h drift.
 */
object DateUtils {
    private const val MILLIS_PER_DAY = 86_400_000L

    /**
     * Converts any epoch timestamp into a UTC day index based on its local (Year, Month, Day)
     * in [timeZone], ensuring midnight-aligned day comparisons free of DST drift.
     */
    fun toEpochDay(timeMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val localCal = Calendar.getInstance(timeZone).apply {
            this.timeInMillis = timeMillis
        }
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
        }
        return utcCal.timeInMillis / MILLIS_PER_DAY
    }

    /**
     * Returns calendar days remaining until [expiryMillis] relative to [currentTimeMillis].
     * - `< 0`: already expired (`-1` = expired yesterday)
     * - `0`: expires today
     * - `> 0`: days left
     */
    fun daysRemaining(
        expiryMillis: Long,
        currentTimeMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val expiryDay = toEpochDay(expiryMillis, timeZone)
        val currentDay = toEpochDay(currentTimeMillis, timeZone)
        return (expiryDay - currentDay).toInt()
    }

    /**
     * Returns a timestamp set to 23:59:59.999 after adding [daysToAdd] calendar days to [baseTimeMillis].
     */
    fun addDaysEndOfDay(
        daysToAdd: Int,
        baseTimeMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = baseTimeMillis
            add(Calendar.DAY_OF_YEAR, daysToAdd)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.timeInMillis
    }

    fun formatDate(timeMillis: Long, pattern: String = "yyyy/MM/dd"): String {
        val sdf = SimpleDateFormat(pattern, Locale.TAIWAN)
        return sdf.format(Date(timeMillis))
    }

    fun formatQuantity(quantity: Double): String {
        return if (quantity % 1.0 == 0.0) {
            quantity.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", quantity).trimEnd('0').trimEnd('.')
        }
    }
}
