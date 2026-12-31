package com.example.taskpulse.data

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class TaskPriority(val label: String, val sortOrder: Int) {
    HIGH("High", 0),
    MEDIUM("Medium", 1),
    LOW("Low", 2);

    companion object {
        fun fromName(value: String?): TaskPriority =
            entries.firstOrNull { it.name == value } ?: MEDIUM
    }
}

enum class TaskWindowStatus {
    NO_WINDOW,
    UPCOMING,       // Before startMinuteOfDay (can start early)
    ON_TIME_GRACE,  // Between start and start + grace (start now!)
    STARTED_ACTIVE, // Already started on time today (can pause/resume/overtime)
    LATE_LOCKED     // Past start + grace without starting — cannot start late
}

data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val isDone: Boolean = false,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueAtMillis: Long? = null,
    val isDaily: Boolean = false,
    val lastCompletedDate: String? = null,
    val scheduledDateIso: String? = null,
    val targetDurationMinutes: Int? = null,
    val windowStartMinutes: Int? = null,
    val windowEndMinutes: Int? = null,
    val elapsedMillisToday: Long = 0L,
    val timerStartedAtMillis: Long? = null,
    val startedOnTimeDate: String? = null,
    val missedReason: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val hasTimerFeature: Boolean
        get() = targetDurationMinutes != null || (windowStartMinutes != null && windowEndMinutes != null)

    val effectiveTargetMinutes: Int?
        get() {
            if (targetDurationMinutes != null && targetDurationMinutes > 0) return targetDurationMinutes
            val start = windowStartMinutes
            val end = windowEndMinutes
            if (start != null && end != null) {
                val diff = if (end >= start) end - start else (24 * 60 - start) + end
                if (diff > 0) return diff
            }
            return null
        }

    val isTimerRunning: Boolean
        get() = timerStartedAtMillis != null

    fun currentElapsedMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val runningDelta = timerStartedAtMillis?.let { (nowMillis - it).coerceAtLeast(0L) } ?: 0L
        return elapsedMillisToday + runningDelta
    }

    fun isOvertime(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val targetMin = effectiveTargetMinutes ?: return false
        return currentElapsedMillis(nowMillis) >= targetMin * 60_000L
    }

    fun windowStatus(
        todayIso: String = LocalDate.now().toString(),
        nowMinutesOfDay: Int = LocalTime.now().let { it.hour * 60 + it.minute }
    ): TaskWindowStatus {
        val start = windowStartMinutes ?: return TaskWindowStatus.NO_WINDOW
        if (windowEndMinutes == null) return TaskWindowStatus.NO_WINDOW
        if (isTimerRunning || startedOnTimeDate == todayIso || elapsedMillisToday > 0L) {
            return TaskWindowStatus.STARTED_ACTIVE
        }
        return when {
            nowMinutesOfDay <= start -> TaskWindowStatus.UPCOMING
            nowMinutesOfDay <= start + LATE_START_GRACE_MINUTES -> TaskWindowStatus.ON_TIME_GRACE
            else -> TaskWindowStatus.LATE_LOCKED
        }
    }

    companion object {
        const val LATE_START_GRACE_MINUTES = 5

        fun formatDuration(millis: Long): String {
            val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
            val hours = totalSeconds / 3600L
            val minutes = (totalSeconds % 3600L) / 60L
            val seconds = totalSeconds % 60L
            return if (hours > 0) {
                String.format("%d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format("%02d:%02d", minutes, seconds)
            }
        }

        fun formatMinutesOfDay(minutesOfDay: Int): String {
            val normalized = ((minutesOfDay % 1440) + 1440) % 1440
            val hour24 = normalized / 60
            val minute = normalized % 60
            val suffix = if (hour24 >= 12) "PM" else "AM"
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            return if (minute == 0) "$hour12 $suffix" else String.format("%d:%02d %s", hour12, minute, suffix)
        }

        fun formatWindow(startMinutes: Int?, endMinutes: Int?): String? {
            if (startMinutes == null || endMinutes == null) return null
            return "${formatMinutesOfDay(startMinutes)} – ${formatMinutesOfDay(endMinutes)}"
        }

        fun formatShortDate(dateIso: String): String {
            return runCatching {
                val date = LocalDate.parse(dateIso)
                val today = LocalDate.now()
                when (date) {
                    today -> "Today"
                    today.plusDays(1) -> "Tomorrow"
                    today.minusDays(1) -> "Yesterday"
                    else -> "${date.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }} ${date.dayOfMonth}"
                }
            }.getOrDefault(dateIso)
        }
    }
}
