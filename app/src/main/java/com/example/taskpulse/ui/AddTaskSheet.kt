package com.example.taskpulse.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.taskpulse.data.TaskItem
import com.example.taskpulse.data.TaskPriority
import com.example.taskpulse.ui.theme.LocalAccentColor
import com.example.taskpulse.ui.theme.Palette
import com.example.taskpulse.ui.theme.onAccentColor
import java.time.LocalDate

private enum class QuickReminder(val label: String, val offsetMillis: Long?) {
    NONE("None", null),
    IN_1_HOUR("1 hr", 60L * 60L * 1000L),
    IN_3_HOURS("3 hrs", 3L * 60L * 60L * 1000L),
    TOMORROW("Tomorrow", 24L * 60L * 60L * 1000L)
}

private enum class ScheduleMode(val label: String) {
    NONE("Flexible"),
    DURATION("Duration"),
    WINDOW("Time Slot")
}

private val DURATION_PRESETS = listOf(15, 30, 45, 60, 90)

/**
 * Full-screen "Add New Task" sheet modeled directly on Screen 3 of the reference mockup:
 * soft lilac-peach backdrop, circular X and ✓ buttons, crisp white inputs,
 * pastel Low / Medium / High pills, Daily Repeat toggle, Duration / Time Slot controls,
 * and full-width dark pill "Create Task" button.
 */
@Composable
fun AddTaskSheet(
    defaultDaily: Boolean = false,
    defaultDateIso: String = LocalDate.now().toString(),
    onDismiss: () -> Unit,
    onAdd: (
        title: String,
        note: String,
        priority: TaskPriority,
        dueAtMillis: Long?,
        isDaily: Boolean,
        scheduledDateIso: String?,
        targetDurationMinutes: Int?,
        windowStartMinutes: Int?,
        windowEndMinutes: Int?
    ) -> Unit
) {
    val context = LocalContext.current
    val accent = LocalAccentColor.current
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var reminder by remember { mutableStateOf(QuickReminder.NONE) }
    var isDaily by remember { mutableStateOf(defaultDaily) }
    var selectedDateIso by remember { mutableStateOf(defaultDateIso) }

    var scheduleMode by remember { mutableStateOf(ScheduleMode.NONE) }
    var customDurationText by remember { mutableStateOf("45") }
    var windowStartMinutes by remember { mutableIntStateOf(16 * 60) }
    var windowEndMinutes by remember { mutableIntStateOf(17 * 60) }

    val durationMinutes = customDurationText.toIntOrNull()?.takeIf { it > 0 }
    val canSubmit = title.isNotBlank() && (scheduleMode != ScheduleMode.DURATION || durationMinutes != null)

    val submit: () -> Unit = {
        if (canSubmit) {
            val dueAt = reminder.offsetMillis?.let { System.currentTimeMillis() + it }
            val target = if (scheduleMode == ScheduleMode.DURATION) durationMinutes else null
            val start = if (scheduleMode == ScheduleMode.WINDOW) windowStartMinutes else null
            val end = if (scheduleMode == ScheduleMode.WINDOW) windowEndMinutes else null
            val dateToSave = if (isDaily) null else selectedDateIso
            onAdd(title, note, priority, dueAt, isDaily, dateToSave, target, start, end)
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent,
        focusedContainerColor = Palette.SurfaceWhite,
        unfocusedContainerColor = Palette.SurfaceWhite,
        focusedTextColor = Palette.TextPrimary,
        unfocusedTextColor = Palette.TextPrimary,
        focusedPlaceholderColor = Palette.TextMuted,
        unfocusedPlaceholderColor = Palette.TextMuted,
        cursorColor = Palette.Ink
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Palette.BackdropBrush)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 86.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top bar matching Screen 3 (circular X, title, circular ✓)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Palette.SurfaceWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { onDismiss() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = Palette.TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isDaily) "Add Daily Task" else "Add New Task",
                        style = MaterialTheme.typography.titleMedium,
                        color = Palette.TextOnDark
                    )

                    Surface(
                        shape = CircleShape,
                        color = if (canSubmit) Palette.SurfaceWhite else Palette.SurfaceWhite.copy(alpha = 0.55f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .clickable(enabled = canSubmit) { submit() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Save",
                                tint = if (canSubmit) Palette.TextPrimary else Palette.TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Task Title
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Task Title",
                        style = MaterialTheme.typography.labelLarge,
                        color = Palette.TextOnDark
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("Book reading, workout, finish slides…") },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        shape = RoundedCornerShape(18.dp),
                        colors = fieldColors,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Description
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.labelLarge,
                        color = Palette.TextOnDark
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        placeholder = { Text("Add optional details or goal notes…") },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        shape = RoundedCornerShape(18.dp),
                        colors = fieldColors,
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Repeat Daily card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Palette.SurfaceWhite,
                    border = BorderStroke(
                        width = if (isDaily) 1.5.dp else 1.dp,
                        color = if (isDaily) Palette.LowStroke else Palette.CardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isDaily = !isDaily }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    if (isDaily) Palette.LowBg else Palette.SurfaceSoft,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = if (isDaily) Palette.LowText else Palette.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Compulsory",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Palette.TextPrimary
                            )
                            Text(
                                text = "Repeats every day automatically",
                                style = MaterialTheme.typography.bodySmall,
                                color = Palette.TextSecondary
                            )
                        }
                        Switch(
                            checked = isDaily,
                            onCheckedChange = { isDaily = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Palette.OnWhitePill,
                                checkedTrackColor = accent,
                                uncheckedThumbColor = Palette.TextSecondary,
                                uncheckedTrackColor = Palette.SurfaceSoft
                            )
                        )
                    }
                }

                // Schedule Date picker (hidden for Daily tasks since they run every day)
                if (!isDaily) {
                    val todayIso = LocalDate.now().toString()
                    val tomorrowIso = LocalDate.now().plusDays(1).toString()
                    val parsedDate = runCatching { LocalDate.parse(selectedDateIso) }.getOrDefault(LocalDate.now())

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Schedule Date",
                            style = MaterialTheme.typography.labelLarge,
                            color = Palette.TextOnDark
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(todayIso to "Today", tomorrowIso to "Tomorrow").forEach { (iso, lbl) ->
                                val selected = selectedDateIso == iso
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (selected) Palette.Ink else Palette.SurfaceDark,
                                    border = if (selected) null else BorderStroke(1.dp, Palette.BorderHairline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedDateIso = iso }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = lbl,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Palette.OnWhitePill else Palette.TextPrimary
                                        )
                                    }
                                }
                            }

                            val isCustom = selectedDateIso != todayIso && selectedDateIso != tomorrowIso
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isCustom) accent else Palette.SurfaceDark,
                                border = if (isCustom) null else BorderStroke(1.dp, Palette.BorderHairline),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .clickable {
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, dayOfMonth ->
                                                selectedDateIso = LocalDate.of(year, month + 1, dayOfMonth).toString()
                                            },
                                            parsedDate.year,
                                            parsedDate.monthValue - 1,
                                            parsedDate.dayOfMonth
                                        ).show()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = if (isCustom) Palette.OnWhitePill else Palette.TextPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isCustom) TaskItem.formatShortDate(selectedDateIso) else "Pick Date",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCustom) Palette.OnWhitePill else Palette.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Priority pastel pills (exact match to Screen 3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Priority",
                        style = MaterialTheme.typography.labelLarge,
                        color = Palette.TextOnDark
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PriorityPill(
                            label = "Low",
                            selected = priority == TaskPriority.LOW,
                            bg = Palette.LowBg,
                            stroke = Palette.LowStroke,
                            text = Palette.LowText,
                            modifier = Modifier.weight(1f),
                            onClick = { priority = TaskPriority.LOW }
                        )
                        PriorityPill(
                            label = "Medium",
                            selected = priority == TaskPriority.MEDIUM,
                            bg = Palette.MediumBg,
                            stroke = Palette.MediumStroke,
                            text = Palette.MediumText,
                            modifier = Modifier.weight(1f),
                            onClick = { priority = TaskPriority.MEDIUM }
                        )
                        PriorityPill(
                            label = "High",
                            selected = priority == TaskPriority.HIGH,
                            bg = Palette.HighBg,
                            stroke = Palette.HighStroke,
                            text = Palette.HighText,
                            modifier = Modifier.weight(1f),
                            onClick = { priority = TaskPriority.HIGH }
                        )
                    }
                }

                // Schedule / Timer mode
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Duration & Time Slot",
                        style = MaterialTheme.typography.labelLarge,
                        color = Palette.TextOnDark
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScheduleMode.entries.forEach { mode ->
                            val selected = scheduleMode == mode
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = if (selected) Palette.Ink else Palette.SurfaceWhite,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { scheduleMode = mode }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Palette.OnWhitePill else Palette.TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    when (scheduleMode) {
                        ScheduleMode.NONE -> Unit
                        ScheduleMode.DURATION -> {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Palette.SurfaceWhite,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Timer,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Start anytime  •  Overtime allowed",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Palette.TextSecondary
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        DURATION_PRESETS.forEach { preset ->
                                            val selected = customDurationText == preset.toString()
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = if (selected) accent else Palette.SurfaceSoft,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { customDurationText = preset.toString() }
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(vertical = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "${preset}m",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (selected) Palette.OnWhitePill else Palette.TextPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    OutlinedTextField(
                                        value = customDurationText,
                                        onValueChange = { value ->
                                            customDurationText = value.filter { it.isDigit() }.take(3)
                                        },
                                        placeholder = { Text("Custom minutes (e.g. 45)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Palette.SurfaceSoft,
                                            unfocusedContainerColor = Palette.SurfaceSoft,
                                            focusedBorderColor = Palette.Ink,
                                            unfocusedBorderColor = Color.Transparent,
                                            focusedTextColor = Palette.TextPrimary,
                                            unfocusedTextColor = Palette.TextPrimary
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                        ScheduleMode.WINDOW -> {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Palette.SurfaceWhite,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = Palette.MediumText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Overtime allowed  •  No late start (5m grace)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Palette.TextSecondary
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        TimePickerTile(
                                            label = "Start Time",
                                            timeText = TaskItem.formatMinutesOfDay(windowStartMinutes),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                TimePickerDialog(
                                                    context,
                                                    { _, hour, minute ->
                                                        windowStartMinutes = hour * 60 + minute
                                                        if (windowEndMinutes <= windowStartMinutes) {
                                                            windowEndMinutes = (windowStartMinutes + 60) % 1440
                                                        }
                                                    },
                                                    windowStartMinutes / 60,
                                                    windowStartMinutes % 60,
                                                    false
                                                ).show()
                                            }
                                        )
                                        TimePickerTile(
                                            label = "End Time",
                                            timeText = TaskItem.formatMinutesOfDay(windowEndMinutes),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                TimePickerDialog(
                                                    context,
                                                    { _, hour, minute ->
                                                        windowEndMinutes = hour * 60 + minute
                                                    },
                                                    windowEndMinutes / 60,
                                                    windowEndMinutes % 60,
                                                    false
                                                ).show()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Optional quick reminder alert
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Reminder Alert",
                        style = MaterialTheme.typography.labelLarge,
                        color = Palette.TextOnDark
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickReminder.entries.forEach { option ->
                            val selected = reminder == option
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) accent.copy(alpha = 0.16f) else Palette.SurfaceWhite,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) accent else Palette.CardBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { reminder = option }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) accent else Palette.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full-width Royal Blue pill "Create Task" CTA anchored at bottom
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Palette.BgBlack.copy(alpha = 0.88f))
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = submit,
                    enabled = canSubmit,
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Palette.Ink,
                        contentColor = Palette.OnWhitePill,
                        disabledContainerColor = Palette.InkElevated
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = if (isDaily) "Create Daily Task" else "Create Task",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PriorityPill(
    label: String,
    selected: Boolean,
    bg: Color,
    stroke: Color,
    text: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (selected) bg else bg.copy(alpha = 0.48f),
        border = BorderStroke(width = if (selected) 1.5.dp else 1.dp, color = if (selected) stroke else stroke.copy(alpha = 0.35f)),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = text
            )
        }
    }
}

@Composable
private fun TimePickerTile(
    label: String,
    timeText: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = Palette.SurfaceSoft,
        border = BorderStroke(1.dp, Palette.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Palette.TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = timeText,
                style = MaterialTheme.typography.titleMedium,
                color = Palette.TextPrimary
            )
        }
    }
}
