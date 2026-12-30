package com.example.taskpulse.widget

import android.content.Context
import androidx.glance.appwidget.updateAll

object TaskWidgetUpdater {
    suspend fun refreshAll(context: Context) {
        TaskWidget().updateAll(context)
    }
}
