package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Asia/Dhaka timezone formatter compatible with API 24+.
 * Always outputs English digits for amounts and dates as requested.
 */
object DhakaTime {
    val timeZone: TimeZone = TimeZone.getTimeZone("Asia/Dhaka")

    private val banglaMonths = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    private val englishShortMonths = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun currentDateKey(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = timeZone
        return sdf.format(Date(nowMs))
    }

    fun currentMonthKey(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        sdf.timeZone = timeZone
        return sdf.format(Date(nowMs))
    }

    fun currentYearKey(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy", Locale.US)
        sdf.timeZone = timeZone
        return sdf.format(Date(nowMs))
    }

    fun previousDateKey(dateKey: String, daysAgo: Int = 1): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = this@DhakaTime.timeZone
        }
        val parsed = runCatching { sdf.parse(dateKey) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance(timeZone).apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        return sdf.format(cal.time)
    }

    fun formatCutTimestampLabel(nowMs: Long = System.currentTimeMillis()): String {
        val dayFmt = SimpleDateFormat("dd", Locale.US).apply { timeZone = this@DhakaTime.timeZone }
        val monthFmt = SimpleDateFormat("MM", Locale.US).apply { timeZone = this@DhakaTime.timeZone }
        val yearFmt = SimpleDateFormat("yyyy", Locale.US).apply { timeZone = this@DhakaTime.timeZone }
        val timeFmt = SimpleDateFormat("hh:mm a", Locale.US).apply { timeZone = this@DhakaTime.timeZone }
        val date = Date(nowMs)
        val monthIdx = (monthFmt.format(date).toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        return "${dayFmt.format(date)} ${englishShortMonths[monthIdx]} ${yearFmt.format(date)}, ${timeFmt.format(date)}"
    }

    fun formatShortDateLabel(dateKey: String, language: AppLanguage = AppLanguage.ENGLISH): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return dateKey
        val monthIdx = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        val day = parts[2].trimStart('0').ifEmpty { "0" }
        return if (language == AppLanguage.BANGLA) {
            "$day ${banglaMonths[monthIdx]}"
        } else {
            "${englishShortMonths[monthIdx]} $day"
        }
    }

    fun formatMonthTitle(monthKey: String, language: AppLanguage = AppLanguage.ENGLISH): String {
        val parts = monthKey.split("-")
        if (parts.size != 2) return monthKey
        val year = parts[0]
        val monthIdx = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        return if (language == AppLanguage.BANGLA) {
            "${banglaMonths[monthIdx]} $year"
        } else {
            "${englishShortMonths[monthIdx]} $year"
        }
    }

    fun formatReminderTime(hour: Int, minute: Int): String {
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val period = if (hour < 12) "AM" else "PM"
        return String.format(Locale.US, "%02d:%02d %s", h12, minute, period)
    }

    fun formatTaka(amount: Int): String {
        val formatted = NumberFormat.getIntegerInstance(Locale.US).format(amount)
        return "$formatted ৳"
    }

    fun formatTakaPrefix(amount: Int): String {
        val formatted = NumberFormat.getIntegerInstance(Locale.US).format(amount)
        return "৳$formatted"
    }

    fun formatPercent(percent: Float): String {
        return String.format(Locale.US, "%.1f%%", percent.coerceIn(0f, 100f))
    }
}
