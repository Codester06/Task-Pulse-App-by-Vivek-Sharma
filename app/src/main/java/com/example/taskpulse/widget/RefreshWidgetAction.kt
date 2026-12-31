package com.example.taskpulse.widget

import android.content.Context
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.example.taskpulse.data.TaskRepository

class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val repo = TaskRepository.get(context)
        repo.refreshDailyResetIfNeeded()
        TaskWidgetUpdater.refreshAll(context)
    }
}
