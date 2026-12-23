package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun parseHexColor(hex: String, fallback: Color = Color(0xFF6D5CE7)): Color {
    return runCatching { Color(AndroidColor.parseColor(hex)) }.getOrDefault(fallback)
}

fun formatNumberId(value: Int): String {
    return NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(value)
}

fun formatRelativeTimeId(timestamp: Long, now: Long = System.currentTimeMillis()): String {
    val diff = (now - timestamp).coerceAtLeast(0L)
    val minute = 60_000L
    val hour = 60 * minute
    val day = 24 * hour
    return when {
        diff < minute -> "Baru saja"
        diff < hour -> "${diff / minute} mnt lalu"
        diff < day -> "${diff / hour} jam lalu"
        diff < 2 * day -> "Kemarin"
        diff < 7 * day -> "${diff / day} hari lalu"
        else -> {
            val fmt = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID"))
            fmt.format(Date(timestamp))
        }
    }
}

fun formatDateTimeId(timestamp: Long): String {
    val fmt = SimpleDateFormat("d MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return fmt.format(Date(timestamp))
}

fun formatShortDateId(timestamp: Long): String {
    val fmt = SimpleDateFormat("d MMM", Locale.forLanguageTag("id-ID"))
    return fmt.format(Date(timestamp))
}

fun formatTodayHeaderId(now: Long = System.currentTimeMillis()): String {
    val fmt = SimpleDateFormat("EEEE, d MMM", Locale.forLanguageTag("id-ID"))
    return fmt.format(Date(now)).replaceFirstChar { it.uppercase() }
}

fun initialsFromName(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
        else -> "${parts[0].first()}${parts[1].first()}".uppercase(Locale.getDefault())
    }
}

fun greetingByTimeId(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..10 -> "Pagi"
        in 11..14 -> "Siang"
        in 15..18 -> "Sore"
        else -> "Malam"
    }
}

data class DaySlot(
    val dayKey: String,
    val dayLabel: String,
    val dayNumber: String,
    val isToday: Boolean,
    val startOfDayMs: Long,
    val endOfDayMs: Long
)

fun buildCurrentWeekDays(): List<DaySlot> {
    val locale = Locale.forLanguageTag("id-ID")
    val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val labelFmt = SimpleDateFormat("EEE", locale)

    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val todayKey = keyFmt.format(today.time)

    val cursor = Calendar.getInstance().apply {
        timeInMillis = today.timeInMillis
        add(Calendar.DAY_OF_YEAR, -3)
    }

    return (0 until 7).map {
        val start = cursor.timeInMillis
        val end = start + 86_400_000L - 1L
        val key = keyFmt.format(cursor.time)
        val rawLabel = labelFmt.format(cursor.time).replace(".", "").take(3)
            .replaceFirstChar { ch -> ch.uppercase(locale) }
        val slot = DaySlot(
            dayKey = key,
            dayLabel = rawLabel,
            dayNumber = cursor.get(Calendar.DAY_OF_MONTH).toString(),
            isToday = key == todayKey,
            startOfDayMs = start,
            endOfDayMs = end
        )
        cursor.add(Calendar.DAY_OF_YEAR, 1)
        slot
    }
}
