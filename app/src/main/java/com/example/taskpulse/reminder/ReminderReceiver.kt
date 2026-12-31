package com.example.taskpulse.reminder

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.taskpulse.MainActivity
import com.example.taskpulse.R
import com.example.taskpulse.data.TaskRepository

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ReminderScheduler.ACTION_DAILY_CHECK) {
            handleDailyIncompleteCheck(context)
            return
        }

        val taskId = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_ID) ?: return
        val taskTitle = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_TITLE) ?: "Remaining task"

        val stillRemaining = TaskRepository.get(context)
            .getSnapshot()
            .any { it.id == taskId && !it.isDone }
        if (!stillRemaining) return

        ReminderScheduler.ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            taskId.hashCode(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Task reminder")
            .setContentText(taskTitle)
            .setColor(0xFF10B981.toInt())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(taskId.hashCode(), notification)
    }

    private fun handleDailyIncompleteCheck(context: Context) {
        val repo = TaskRepository.get(context)
        val settings = repo.getSettings()
        if (!settings.dailyReminderEnabled) return

        // Always reschedule the next periodic check
        ReminderScheduler.scheduleDailyCheck(
            context = context,
            enabled = true,
            intervalMinutes = settings.dailyReminderIntervalMinutes,
            ringtoneUri = settings.reminderRingtoneUri
        )

        val incompleteDaily = repo.getSnapshot().filter { it.isDaily && !it.isDone }
        if (incompleteDaily.isEmpty()) return

        val channelId = ReminderScheduler.ensureDailyChannel(context, settings.reminderRingtoneUri)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            77_002,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val inbox = NotificationCompat.InboxStyle()
            .setBigContentTitle("${incompleteDaily.size} Daily Tasks Remaining")
            .setSummaryText("TaskPulse • Every ${formatInterval(settings.dailyReminderIntervalMinutes)}")
        incompleteDaily.take(6).forEach { task ->
            val extra = task.effectiveTargetMinutes?.let { "  (${it}m)" } ?: ""
            inbox.addLine("• ${task.title}$extra")
        }
        if (incompleteDaily.size > 6) {
            inbox.addLine("+ ${incompleteDaily.size - 6} more remaining")
        }

        val soundUri = if (settings.reminderRingtoneUri.isNotBlank()) {
            runCatching { Uri.parse(settings.reminderRingtoneUri) }
                .getOrElse { RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) }
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }

        val allDaily = repo.getSnapshot().filter { it.isDaily }
        val doneCount = allDaily.count { it.isDone }
        val total = allDaily.size
        val pct = if (total == 0) 0 else (doneCount * 100) / total
        val accentInt = repo.getAccentArgb().toInt()
        val titleText = "${incompleteDaily.size} daily task${if (incompleteDaily.size == 1) "" else "s"} left"
        val subText = "$doneCount of $total done • Every ${formatInterval(settings.dailyReminderIntervalMinutes)}"
        val taskLines = incompleteDaily.take(4).joinToString("\n") { t ->
            val extra = t.effectiveTargetMinutes?.let { "  (${it}m)" } ?: ""
            "•  ${t.title}$extra"
        } + if (incompleteDaily.size > 4) "\n+ ${incompleteDaily.size - 4} more remaining" else ""

        val collapsed = buildCollapsedView(context, titleText, subText, pct, accentInt)
        val expanded = buildExpandedView(context, titleText, subText, pct, taskLines, accentInt)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(titleText)
            .setContentText(subText)
            .setCustomContentView(collapsed)
            .setCustomBigContentView(expanded)
            .setColor(accentInt)
            .setSound(soundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .setOnlyAlertOnce(false)
            .setAutoCancel(false)
            .setContentIntent(contentIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(77_002, notification)
    }

    companion object {
        const val PERMANENT_NOTIF_ID = 77_002
        const val PERMANENT_CHANNEL_ID = "taskpulse_ongoing_silent"

        /**
         * Silently updates the permanent status-bar notification whenever tasks change
         * so it always mirrors exact live progress without ringing every checkbox tap.
         */
        fun updatePermanentSilent(context: Context) {
            val repo = TaskRepository.get(context)
            val settings = repo.getSettings()
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (!settings.dailyReminderEnabled) {
                manager.cancel(PERMANENT_NOTIF_ID)
                return
            }

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                if (manager.getNotificationChannel(PERMANENT_CHANNEL_ID) == null) {
                    val ch = android.app.NotificationChannel(
                        PERMANENT_CHANNEL_ID,
                        "Live Task Bar",
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "Permanent live status bar showing remaining daily tasks"
                        setSound(null, null)
                        enableVibration(false)
                    }
                    manager.createNotificationChannel(ch)
                }
            }

            val allDaily = repo.getSnapshot().filter { it.isDaily }
            val incompleteDaily = allDaily.filterNot { it.isDone }
            val doneCount = allDaily.count { it.isDone }

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentIntent = PendingIntent.getActivity(
                context,
                PERMANENT_NOTIF_ID,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val title = if (incompleteDaily.isEmpty() && allDaily.isNotEmpty()) {
                "All $doneCount daily tasks complete"
            } else {
                "${incompleteDaily.size} daily task${if (incompleteDaily.size == 1) "" else "s"} remaining"
            }
            val body = if (incompleteDaily.isEmpty()) {
                "Great work today — daily habits reset tomorrow"
            } else {
                incompleteDaily.take(3).joinToString(" • ") { it.title }
            }

            val inbox = NotificationCompat.InboxStyle()
                .setBigContentTitle(title)
                .setSummaryText("TaskPulse • $doneCount/${allDaily.size} done")
            incompleteDaily.take(6).forEach { t ->
                val extra = t.effectiveTargetMinutes?.let { "  (${it}m)" } ?: ""
                inbox.addLine("• ${t.title}$extra")
            }

            val total = allDaily.size
            val pct = if (total == 0) 0 else (doneCount * 100) / total
            val accentInt = repo.getAccentArgb().toInt()
            val taskLines = if (incompleteDaily.isEmpty()) {
                "Great work today — daily habits reset tomorrow"
            } else {
                incompleteDaily.take(4).joinToString("\n") { t ->
                    val extra = t.effectiveTargetMinutes?.let { "  (${it}m)" } ?: ""
                    "•  ${t.title}$extra"
                } + if (incompleteDaily.size > 4) "\n+ ${incompleteDaily.size - 4} more remaining" else ""
            }
            val subText = "$doneCount of $total done • Tap to open"
            val collapsed = buildCollapsedView(context, title, subText, pct, accentInt)
            val expanded = buildExpandedView(context, title, subText, pct, taskLines, accentInt)

            val notification = NotificationCompat.Builder(context, PERMANENT_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setCustomContentView(collapsed)
                .setCustomBigContentView(expanded)
                .setColor(accentInt)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setAutoCancel(false)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(contentIntent)
                .build()

            manager.notify(PERMANENT_NOTIF_ID, notification)
        }

        private fun buildCollapsedView(
            context: Context,
            title: String,
            subtitle: String,
            pct: Int,
            accentInt: Int
        ): RemoteViews = RemoteViews(context.packageName, R.layout.notif_daily_collapsed).apply {
            setTextViewText(R.id.notif_title, title)
            setTextViewText(R.id.notif_subtitle, subtitle)
            setTextViewText(R.id.notif_pct, "$pct%")
            setTextColor(R.id.notif_pct, accentInt)
            setProgressBar(R.id.notif_progress, 100, pct, false)
        }

        private fun buildExpandedView(
            context: Context,
            title: String,
            subtitle: String,
            pct: Int,
            taskLines: String,
            accentInt: Int
        ): RemoteViews = RemoteViews(context.packageName, R.layout.notif_daily_expanded).apply {
            setTextViewText(R.id.notif_title, title)
            setTextViewText(R.id.notif_subtitle, subtitle)
            setTextViewText(R.id.notif_pct, "$pct%")
            setTextColor(R.id.notif_pct, accentInt)
            setProgressBar(R.id.notif_progress, 100, pct, false)
            setTextViewText(R.id.notif_tasks, taskLines)
        }
    }

    private fun formatInterval(minutes: Int): String = when {
        minutes % 60 == 0 -> "${minutes / 60}h"
        else -> "${minutes}m"
    }
}
