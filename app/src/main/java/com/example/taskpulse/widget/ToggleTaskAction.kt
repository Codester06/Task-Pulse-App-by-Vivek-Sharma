package com.example.taskpulse.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.example.taskpulse.data.TaskRepository

val TaskIdKey = ActionParameters.Key<String>("task_id")

class ToggleTaskAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TaskIdKey] ?: return
        TaskRepository.get(context).toggleTask(taskId)
    }
}
