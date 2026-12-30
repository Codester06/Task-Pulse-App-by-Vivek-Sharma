package com.example.taskpulse.data

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

data class DailySnapshot(
    val dateIso: String,
    val completedCount: Int,
    val totalCount: Int,
    val dailyDoneCount: Int,
    val dailyTotalCount: Int,
    val focusMinutes: Int
) {
    val completionPercent: Int
        get() = when {
            dailyTotalCount > 0 -> ((dailyDoneCount * 100f) / dailyTotalCount).toInt().coerceIn(0, 100)
            totalCount > 0 -> ((completedCount * 100f) / totalCount).toInt().coerceIn(0, 100)
            else -> 0
        }
}

enum class StatsRange(val label: String) {
    WEEK("7D"),
    DAYS_30("30D"),
    MONTHS_3("3M"),
    MONTHS_6("6M"),
    MONTHS_12("12M"),
    YEARLY("Year")
}

data class ChartPoint(
    val label: String,
    val percent: Int,
    val focusMinutes: Int,
    val hasData: Boolean
)

data class PerformanceSummary(
    val points: List<ChartPoint>,
    val avgPercent: Int,
    val bestPercent: Int,
    val totalFocusMinutes: Int,
    val currentStreakDays: Int
)

object PerformanceCalculator {

    fun compute(
        history: List<DailySnapshot>,
        range: StatsRange,
        today: LocalDate = LocalDate.now()
    ): PerformanceSummary {
        val byDate = history.associateBy { it.dateIso }

        val points = when (range) {
            StatsRange.WEEK -> {
                (6 downTo 0).map { offset ->
                    val d = today.minusDays(offset.toLong())
                    val snap = byDate[d.toString()]
                    ChartPoint(
                        label = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(2),
                        percent = snap?.completionPercent ?: 0,
                        focusMinutes = snap?.focusMinutes ?: 0,
                        hasData = snap != null
                    )
                }
            }

            StatsRange.DAYS_30 -> {
                // 6 buckets of 5 days each for crisp readability
                (5 downTo 0).map { bucket ->
                    val end = today.minusDays((bucket * 5).toLong())
                    val start = end.minusDays(4)
                    val snaps = (0L..4L).mapNotNull { byDate[start.plusDays(it).toString()] }
                    ChartPoint(
                        label = "${end.dayOfMonth}/${end.monthValue}",
                        percent = if (snaps.isNotEmpty()) snaps.map { it.completionPercent }.average().toInt() else 0,
                        focusMinutes = snaps.sumOf { it.focusMinutes },
                        hasData = snaps.isNotEmpty()
                    )
                }
            }

            StatsRange.MONTHS_3 -> monthBuckets(byDate, today, 3)
            StatsRange.MONTHS_6 -> monthBuckets(byDate, today, 6)
            StatsRange.MONTHS_12 -> monthBuckets(byDate, today, 12)

            StatsRange.YEARLY -> {
                val thisYear = today.year
                val years = (thisYear - 3..thisYear)
                years.map { year ->
                    val snaps = history.filter { it.dateIso.startsWith("$year-") }
                    ChartPoint(
                        label = year.toString(),
                        percent = if (snaps.isNotEmpty()) snaps.map { it.completionPercent }.average().toInt() else 0,
                        focusMinutes = snaps.sumOf { it.focusMinutes },
                        hasData = snaps.isNotEmpty()
                    )
                }
            }
        }

        val activePoints = points.filter { it.hasData }
        val avg = if (activePoints.isNotEmpty()) activePoints.map { it.percent }.average().toInt() else 0
        val best = activePoints.maxOfOrNull { it.percent } ?: 0
        val totalFocus = points.sumOf { it.focusMinutes }

        // Streak: consecutive days ending today (or yesterday) with >= 50% completion
        var streak = 0
        var cursor = today
        while (true) {
            val snap = byDate[cursor.toString()]
            if (snap != null && snap.completionPercent > 0) {
                streak++
                cursor = cursor.minusDays(1)
            } else if (cursor == today) {
                cursor = cursor.minusDays(1)
            } else {
                break
            }
        }

        return PerformanceSummary(
            points = points,
            avgPercent = avg,
            bestPercent = best,
            totalFocusMinutes = totalFocus,
            currentStreakDays = streak
        )
    }

    private fun monthBuckets(
        byDate: Map<String, DailySnapshot>,
        today: LocalDate,
        monthCount: Int
    ): List<ChartPoint> {
        return (monthCount - 1 downTo 0).map { offset ->
            val targetMonth = today.withDayOfMonth(1).minusMonths(offset.toLong())
            val prefix = String.format("%04d-%02d-", targetMonth.year, targetMonth.monthValue)
            val snaps = byDate.entries
                .filter { it.key.startsWith(prefix) }
                .map { it.value }
            ChartPoint(
                label = targetMonth.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                percent = if (snaps.isNotEmpty()) snaps.map { it.completionPercent }.average().toInt() else 0,
                focusMinutes = snaps.sumOf { it.focusMinutes },
                hasData = snaps.isNotEmpty()
            )
        }
    }
}
