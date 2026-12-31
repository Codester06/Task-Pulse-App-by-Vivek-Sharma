package com.example.taskpulse.widget

import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll

object TaskWidgetUpdater {
    suspend fun refreshAll(context: Context) {
        val appCtx = context.applicationContext
        runCatching {
            val widget = TaskWidget()
            val manager = GlanceAppWidgetManager(appCtx)
            val ids = manager.getGlanceIds(TaskWidget::class.java)
            ids.forEach { id -> widget.update(appCtx, id) }
            widget.updateAll(appCtx)
        }
        // Fallback broadcast for launchers (e.g. ColorOS/OPPO) that cache RemoteViews aggressively
        runCatching {
            val intent = Intent(appCtx, TaskWidgetReceiver::class.java).apply {
                action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
            }
            appCtx.sendBroadcast(intent)
        }
    }
}
