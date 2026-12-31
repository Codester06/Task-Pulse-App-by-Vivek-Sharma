package com.example.taskpulse.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.taskpulse.data.TaskItem
import com.example.taskpulse.ui.theme.LocalAccentColor
import com.example.taskpulse.ui.theme.Palette
import com.example.taskpulse.ui.theme.onAccentColor

private val QUICK_MISSED_REASONS = listOf("No Time", "Low Energy", "Forgot", "Health", "Unplanned Work")

/**
 * Mandatory accountability dialog shown when a task from a past date was missed
 * without a recorded reason yet. Cannot be dismissed until a reason is saved.
 */
@Composable
fun MandatoryMissedReasonDialog(
    task: TaskItem,
    onSaveReason: (String) -> Unit
) {
    val accent = LocalAccentColor.current
    var reasonInput by remember(task.id) { mutableStateOf("") }
    val canSubmit = reasonInput.trim().isNotEmpty()

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Palette.BgBlack.copy(alpha = 0.90f))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Palette.SurfaceDark,
                border = BorderStroke(1.5.dp, Palette.HighStroke.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Palette.HighBg) {
                        Text(
                            text = "MISSED TASK • REASON REQUIRED",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = Palette.HighText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Palette.TextPrimary
                    )
                    Text(
                        text = "Scheduled ${task.scheduledDateIso?.let { TaskItem.formatShortDate(it) } ?: "earlier"} • Explain why you missed this task to continue.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Palette.TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QUICK_MISSED_REASONS.forEach { preset ->
                            val sel = reasonInput.equals(preset, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) accent else Palette.SurfaceElevated,
                                border = BorderStroke(1.dp, if (sel) accent else Palette.BorderHairline),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .bounceClick { reasonInput = preset }
                            ) {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sel) accent.onAccentColor() else Palette.TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reasonInput,
                        onValueChange = { reasonInput = it },
                        label = { Text("Reason (required)") },
                        placeholder = { Text("Pick a chip above or write why...") },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = Palette.BorderHairline,
                            focusedTextColor = Palette.TextPrimary,
                            unfocusedTextColor = Palette.TextPrimary,
                            cursorColor = accent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { if (canSubmit) onSaveReason(reasonInput.trim()) },
                        enabled = canSubmit,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = accent.onAccentColor()
                        ),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Save Reason & Continue", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
