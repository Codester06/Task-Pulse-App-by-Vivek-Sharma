package com.example.taskpulse.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

data class ActiveWorkSession(
    val title: String,
    val category: String = "Work",
    val startedAtMillis: Long = System.currentTimeMillis()
)

data class WorkSessionEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String = "Work",
    val startedAtMillis: Long,
    val endedAtMillis: Long
) {
    val durationMillis: Long
        get() = (endedAtMillis - startedAtMillis).coerceAtLeast(0L)

    val dateIso: String
        get() = Instant.ofEpochMilli(startedAtMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .toString()

    fun formattedTimeRange(): String {
        val zone = ZoneId.systemDefault()
        val fmt = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
        val start = Instant.ofEpochMilli(startedAtMillis).atZone(zone).format(fmt)
        val end = Instant.ofEpochMilli(endedAtMillis).atZone(zone).format(fmt)
        return "$start → $end"
    }

    fun formattedDateShort(): String {
        val date = Instant.ofEpochMilli(startedAtMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val month = date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        return "$month ${date.dayOfMonth}"
    }

    companion object {
        val CATEGORIES = listOf("Work", "Study", "Coding", "Design", "Fitness", "Other")

        fun formatDuration(millis: Long): String {
            val totalSec = (millis / 1000L).coerceAtLeast(0L)
            val h = totalSec / 3600L
            val m = (totalSec % 3600L) / 60L
            val s = totalSec % 60L
            return when {
                h > 0L -> String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
                else -> String.format(Locale.getDefault(), "%02d:%02d", m, s)
            }
        }

        fun formatHoursMinutes(millis: Long): String {
            val totalSec = (millis / 1000L).coerceAtLeast(0L)
            val h = totalSec / 3600L
            val m = (totalSec % 3600L) / 60L
            val s = totalSec % 60L
            return when {
                h > 0L -> "${h}h ${m}m ${s}s"
                m > 0L -> "${m}m ${s}s"
                else -> "${s}s"
            }
        }
    }
}

data class WorkLogDayPoint(
    val label: String,
    val minutes: Int
)

data class WorkTopicBreakdown(
    val title: String,
    val totalMillis: Long,
    val sessionCount: Int
)

object WorkLogAnalytics {
    fun todayTotalMillis(
        sessions: List<WorkSessionEntry>,
        active: ActiveWorkSession?,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val today = LocalDate.now().toString()
        val past = sessions.filter { it.dateIso == today }.sumOf { it.durationMillis }
        val live = active?.let { (nowMillis - it.startedAtMillis).coerceAtLeast(0L) } ?: 0L
        return past + live
    }

    fun last7Days(
        sessions: List<WorkSessionEntry>,
        active: ActiveWorkSession?,
        nowMillis: Long = System.currentTimeMillis()
    ): List<WorkLogDayPoint> {
        val today = LocalDate.now()
        val todayIso = today.toString()
        val live = active?.let { (nowMillis - it.startedAtMillis).coerceAtLeast(0L) } ?: 0L
        val byDate = sessions.groupBy { it.dateIso }
            .mapValues { (_, list) -> list.sumOf { it.durationMillis } }
        return (6L downTo 0L).map { offset ->
            val d = today.minusDays(offset)
            val iso = d.toString()
            val ms = (byDate[iso] ?: 0L) + if (iso == todayIso) live else 0L
            WorkLogDayPoint(
                label = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(2),
                minutes = (ms / 60_000L).toInt()
            )
        }
    }

    fun topTopics(
        sessions: List<WorkSessionEntry>,
        active: ActiveWorkSession?,
        nowMillis: Long = System.currentTimeMillis(),
        limit: Int = 6
    ): List<WorkTopicBreakdown> {
        val totals = mutableMapOf<String, Pair<Long, Int>>()
        sessions.forEach { s ->
            val key = BookItem.toSmartTitleCase(s.title)
            val prev = totals[key] ?: (0L to 0)
            totals[key] = (prev.first + s.durationMillis) to (prev.second + 1)
        }
        active?.let { a ->
            val key = BookItem.toSmartTitleCase(a.title)
            val prev = totals[key] ?: (0L to 0)
            val live = (nowMillis - a.startedAtMillis).coerceAtLeast(0L)
            totals[key] = (prev.first + live) to (prev.second + 1)
        }
        return totals.entries
            .map { WorkTopicBreakdown(it.key, it.value.first, it.value.second) }
            .sortedByDescending { it.totalMillis }
            .take(limit)
    }
}
