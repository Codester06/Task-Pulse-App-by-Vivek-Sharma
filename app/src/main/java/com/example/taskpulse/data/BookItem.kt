package com.example.taskpulse.data

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

data class BookReadingLog(
    val dateIso: String,
    val pagesRead: Int = 0,
    val readingMillis: Long = 0L
)

data class BookDayChartPoint(
    val label: String,
    val dateIso: String,
    val pages: Int,
    val minutes: Int
)

data class BookItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val author: String = "",
    val itemType: String = "Book",
    val coverUrl: String? = null,
    val totalPages: Int,
    val pagesRead: Int = 0,
    val dailyGoalPages: Int? = null,
    val totalReadingMillis: Long = 0L,
    val sessionStartedAtMillis: Long? = null,
    val readingLogs: List<BookReadingLog> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val safeTotal: Int
        get() = totalPages.coerceAtLeast(1)

    val safeRead: Int
        get() = pagesRead.coerceIn(0, safeTotal)

    val remainingPages: Int
        get() = (safeTotal - safeRead).coerceAtLeast(0)

    val progressFraction: Float
        get() = (safeRead.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)

    val progressPercent: Int
        get() = (progressFraction * 100f).toInt().coerceIn(0, 100)

    val isFinished: Boolean
        get() = safeRead >= safeTotal

    val isSessionRunning: Boolean
        get() = sessionStartedAtMillis != null

    fun currentTotalReadingMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val active = sessionStartedAtMillis?.let { (nowMillis - it).coerceAtLeast(0L) } ?: 0L
        return totalReadingMillis + active
    }

    fun todayReadingMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val todayIso = LocalDate.now().toString()
        val logged = readingLogs.firstOrNull { it.dateIso == todayIso }?.readingMillis ?: 0L
        val active = sessionStartedAtMillis?.let { (nowMillis - it).coerceAtLeast(0L) } ?: 0L
        return logged + active
    }

    fun todayPagesRead(): Int {
        val todayIso = LocalDate.now().toString()
        return readingLogs.firstOrNull { it.dateIso == todayIso }?.pagesRead ?: 0
    }

    fun pagesPerHour(nowMillis: Long = System.currentTimeMillis()): Int? {
        val totalMs = currentTotalReadingMillis(nowMillis)
        if (totalMs < 60_000L || safeRead <= 0) return null
        val hours = totalMs / 3_600_000.0
        return (safeRead / hours).toInt().coerceIn(1, 500)
    }

    fun estimatedDaysLeft(): Int? {
        if (isFinished) return 0
        val goal = dailyGoalPages?.takeIf { it > 0 }
        val avgDaily = readingLogs.filter { it.pagesRead > 0 }.takeLast(7).let { logs ->
            if (logs.isNotEmpty()) logs.map { it.pagesRead }.average().toInt().coerceAtLeast(1) else null
        }
        val pace = goal ?: avgDaily ?: return null
        return ((remainingPages + pace - 1) / pace).coerceAtLeast(1)
    }

    fun last7DaysPoints(nowMillis: Long = System.currentTimeMillis()): List<BookDayChartPoint> {
        val today = LocalDate.now()
        val todayIso = today.toString()
        val activeMs = sessionStartedAtMillis?.let { (nowMillis - it).coerceAtLeast(0L) } ?: 0L
        val byDate = readingLogs.associateBy { it.dateIso }
        return (6L downTo 0L).map { offset ->
            val d = today.minusDays(offset)
            val iso = d.toString()
            val log = byDate[iso]
            val ms = (log?.readingMillis ?: 0L) + if (iso == todayIso) activeMs else 0L
            BookDayChartPoint(
                label = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                dateIso = iso,
                pages = log?.pagesRead ?: 0,
                minutes = (ms / 60_000L).toInt()
            )
        }
    }

    companion object {
        private val MINOR_WORDS = setOf(
            "a", "an", "the", "of", "in", "on", "at", "to", "for", "and", "or", "but", "nor", "by", "with", "from"
        )

        /**
         * Formats book or author names into clean Title Case (e.g. "the psychology of money" -> "The Psychology of Money").
         * Keeps minor connecting words lowercase in the middle, and always capitalizes first, last, and post-punctuation words.
         */
        fun toSmartTitleCase(raw: String): String {
            val trimmed = raw.trim().replace(Regex("\\s+"), " ")
            if (trimmed.isEmpty()) return ""
            val words = trimmed.split(" ")
            return words.mapIndexed { index, word ->
                if (word.isEmpty()) return@mapIndexed word
                val lower = word.lowercase(Locale.getDefault())
                val prevEndsColon = index > 0 && (words[index - 1].endsWith(":") || words[index - 1].endsWith("-"))
                val isFirstOrLast = index == 0 || index == words.lastIndex
                // Preserve intentional short uppercase acronyms (e.g. "AI", "UI", "SQL") if user typed them uppercase
                val isAcronym = word.length in 2..4 && word.all { it.isUpperCase() }
                when {
                    isAcronym -> word
                    !isFirstOrLast && !prevEndsColon && lower in MINOR_WORDS -> lower
                    else -> lower.replaceFirstChar { ch ->
                        if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString()
                    }
                }
            }.joinToString(" ")
        }

        fun formatReadingTime(millis: Long): String {
            val totalSec = (millis / 1000L).coerceAtLeast(0L)
            val h = totalSec / 3600L
            val m = (totalSec % 3600L) / 60L
            val s = totalSec % 60L
            return when {
                h > 0L -> String.format(Locale.getDefault(), "%dh %02dm", h, m)
                m > 0L -> String.format(Locale.getDefault(), "%dm %02ds", m, s)
                else -> String.format(Locale.getDefault(), "%ds", s)
            }
        }
    }
}
