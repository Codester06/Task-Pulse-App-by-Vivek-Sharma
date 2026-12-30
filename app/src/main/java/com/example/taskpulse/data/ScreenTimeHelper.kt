package com.example.taskpulse.data

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import java.time.LocalDate
import java.time.ZoneId

data class AppUsageEntry(
    val appName: String,
    val foregroundMillis: Long
)

data class DailyScreenTimePoint(
    val label: String,
    val minutes: Int,
    val dateText: String = ""
)

data class ScreenTimeSnapshot(
    val hasPermission: Boolean,
    val totalTodayMillis: Long,
    val topApps: List<AppUsageEntry>,
    val last7Days: List<DailyScreenTimePoint>,
    val last30Days: List<DailyScreenTimePoint> = emptyList(),
    val avg7DayMinutes: Int = 0,
    val peak7DayMinutes: Int = 0,
    val peak7DayDate: String = ""
)

object ScreenTimeHelper {

    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openUsageAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    fun readToday(context: Context): ScreenTimeSnapshot = runCatching {
        if (!hasUsageAccess(context)) {
            return@runCatching ScreenTimeSnapshot(
                hasPermission = false,
                totalTodayMillis = 0L,
                topApps = emptyList(),
                last7Days = emptyList()
            )
        }

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val startOfDay = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val now = System.currentTimeMillis()
        val pm = context.packageManager

        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startOfDay, now)
            ?: emptyList()

        val byPackage = mutableMapOf<String, Long>()
        stats.forEach { entry ->
            val fg = entry.totalTimeInForeground
            if (fg > 60_000L && !entry.packageName.contains("launcher", ignoreCase = true)) {
                byPackage[entry.packageName] = (byPackage[entry.packageName] ?: 0L) + fg
            }
        }

        val totalMillis = byPackage.values.sum()
        val topApps = byPackage.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { (pkg, ms) ->
                val label = runCatching {
                    val info = pm.getApplicationInfo(pkg, 0)
                    pm.getApplicationLabel(info).toString()
                }.getOrElse { pkg.substringAfterLast('.') }
                AppUsageEntry(appName = label, foregroundMillis = ms)
            }

        // Real 7-day Screen Time bar graph points
        val last7Days = (6L downTo 0L).map { daysAgo ->
            val date = today.minusDays(daysAgo)
            val dStart = date.atStartOfDay(zone).toInstant().toEpochMilli()
            val dEnd = if (daysAgo == 0L) now else date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            val dayStats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, dStart, dEnd) ?: emptyList()
            val dayMillis = dayStats
                .filter { it.totalTimeInForeground > 60_000L && !it.packageName.contains("launcher", ignoreCase = true) }
                .sumOf { it.totalTimeInForeground }
            val label = date.dayOfWeek.getDisplayName(
                java.time.format.TextStyle.SHORT,
                java.util.Locale.getDefault()
            ).take(2)
            val monthShort = date.month.getDisplayName(
                java.time.format.TextStyle.SHORT,
                java.util.Locale.getDefault()
            )
            val dateText = "$monthShort ${date.dayOfMonth}, ${date.year}"
            DailyScreenTimePoint(label = label, minutes = (dayMillis / 60_000L).toInt(), dateText = dateText)
        }

        // 30-day Screen Time points grouped in 5-day buckets (single fast query instead of 30 IPC calls!)
        val thirtyStart = today.minusDays(29L).atStartOfDay(zone).toInstant().toEpochMilli()
        val allMonthStats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, thirtyStart, now) ?: emptyList()
        val dailyTotalsMap = mutableMapOf<Long, Long>()
        allMonthStats.forEach { entry ->
            val fg = entry.totalTimeInForeground
            if (fg > 60_000L && !entry.packageName.contains("launcher", ignoreCase = true)) {
                val dayEpoch = java.time.Instant.ofEpochMilli(entry.firstTimeStamp)
                    .atZone(zone).toLocalDate().toEpochDay()
                dailyTotalsMap[dayEpoch] = (dailyTotalsMap[dayEpoch] ?: 0L) + fg
            }
        }
        val last30Days = (5 downTo 0).map { bucket ->
            val endDaysAgo = bucket * 5L
            val startDaysAgo = endDaysAgo + 4L
            var bucketMillis = 0L
            for (dAgo in startDaysAgo downTo endDaysAgo) {
                val dayEpoch = today.minusDays(dAgo).toEpochDay()
                bucketMillis += dailyTotalsMap[dayEpoch] ?: 0L
            }
            val avgDayMin = ((bucketMillis / 5L) / 60_000L).toInt()
            val lbl = if (bucket == 0) "Now" else "-${endDaysAgo}d"
            DailyScreenTimePoint(label = lbl, minutes = avgDayMin)
        }

        val avg7 = if (last7Days.isNotEmpty()) last7Days.map { it.minutes }.average().toInt() else 0
        val peakEntry = last7Days.maxByOrNull { it.minutes }
        val peak7 = peakEntry?.minutes ?: 0
        val peakDate = peakEntry?.dateText.orEmpty()

        ScreenTimeSnapshot(
            hasPermission = true,
            totalTodayMillis = totalMillis,
            topApps = topApps,
            last7Days = last7Days,
            last30Days = last30Days,
            avg7DayMinutes = avg7,
            peak7DayMinutes = peak7,
            peak7DayDate = peakDate
        )
    }.getOrElse {
        ScreenTimeSnapshot(
            hasPermission = false,
            totalTodayMillis = 0L,
            topApps = emptyList(),
            last7Days = emptyList()
        )
    }

    fun formatHoursMinutes(millis: Long): String {
        val totalMinutes = (millis / 60_000L).toInt().coerceAtLeast(0)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
    }
}
