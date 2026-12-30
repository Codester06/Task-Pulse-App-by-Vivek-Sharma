package com.example.taskpulse.widget

import android.content.Context
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.example.taskpulse.data.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val TimerTaskIdKey = ActionParameters.Key<String>("timer_task_id")

class ToggleTimerAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TimerTaskIdKey] ?: return
        val allowed = TaskRepository.get(context).toggleTimer(taskId)
        if (!allowed) {
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    "Late start blocked — time window already passed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
