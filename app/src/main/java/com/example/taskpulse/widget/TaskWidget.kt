package com.example.taskpulse.widget

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.taskpulse.MainActivity
import com.example.taskpulse.R
import com.example.taskpulse.data.TaskItem
import com.example.taskpulse.data.TaskPriority
import com.example.taskpulse.data.TaskRepository
import com.example.taskpulse.data.TaskWindowStatus
import com.example.taskpulse.data.WidgetStyle
import com.example.taskpulse.ui.theme.Palette
import com.example.taskpulse.ui.theme.TaskFontStyle
import com.example.taskpulse.ui.theme.onAccentColor
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

private object WidgetTheme {
    val Backdrop: ColorProvider get() = ColorProvider(Palette.BgBlack)
    val CardDark: ColorProvider get() = ColorProvider(Palette.SurfaceDark)
    val CardSoft: ColorProvider get() = ColorProvider(Palette.SurfaceElevated)
    val HeroDark: ColorProvider get() = ColorProvider(Palette.SurfaceElevated)
    val HeroChip: ColorProvider get() = ColorProvider(Palette.BorderHairline)
    val Ink: ColorProvider get() = ColorProvider(Palette.OnWhitePill)
    val TextPrimary: ColorProvider get() = ColorProvider(Palette.TextPrimary)
    val TextSecondary: ColorProvider get() = ColorProvider(Palette.TextSecondary)
    val TextMuted: ColorProvider get() = ColorProvider(Palette.TextMuted)
    val LowStroke: ColorProvider get() = ColorProvider(Palette.LowStroke)
    val MedStroke: ColorProvider get() = ColorProvider(Palette.MediumStroke)
    val HighStroke: ColorProvider get() = ColorProvider(Palette.HighStroke)
    val HighBg: ColorProvider get() = ColorProvider(Palette.HighBg)
    val HighText: ColorProvider get() = ColorProvider(Palette.HighText)
    val MedText: ColorProvider get() = ColorProvider(Palette.MediumText)
}

class TaskWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = TaskRepository.get(context)
        val dailyTasks = repo.getWidgetDailyTasks()
        val oneTimeRemaining = repo.getWidgetOneTimeRemaining()
        val allTasks = repo.getSnapshot()
        val fontFamily = repo.getFontStyle().toGlanceFontFamily()
        val widgetStyle = repo.getSettings().widgetStyle
        val preset = repo.getSettings().layoutPreset
        Palette.applyPreset(preset)
        val accentColor = Color(repo.getAccentArgb().toInt())
        val accentSoft = accentColor.copy(alpha = 0.22f)
        val onAccent = accentColor.onAccentColor()

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val quickAddIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_ADD, true)
        }

        val zone = ZoneId.systemDefault()
        val nextMidnightMillis = LocalDate.now(zone)
            .plusDays(1)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()
        val millisLeftToday = (nextMidnightMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        val timerViews = RemoteViews(context.packageName, R.layout.widget_timer).apply {
            setChronometerCountDown(R.id.widget_countdown, true)
            setChronometer(
                R.id.widget_countdown,
                SystemClock.elapsedRealtime() + millisLeftToday,
                "%s",
                true
            )
        }

        provideContent {
            val accent = ColorProvider(accentColor)
            val soft = ColorProvider(accentSoft)
            val onAcc = ColorProvider(onAccent)

            when (widgetStyle) {
                WidgetStyle.NORFOLK_WEEK -> NorfolkWidgetContent(
                    tasks = dailyTasks + oneTimeRemaining,
                    fontFamily = fontFamily,
                    accent = accent,
                    openAppIntent = openAppIntent,
                    quickAddIntent = quickAddIntent
                )

                WidgetStyle.PAPER_DOTS -> PaperDotsWidgetContent(
                    tasks = dailyTasks + oneTimeRemaining,
                    dailyDone = dailyTasks.count { it.isDone },
                    dailyTotal = dailyTasks.size,
                    totalCount = allTasks.size,
                    doneCount = allTasks.count { it.isDone },
                    fontFamily = fontFamily,
                    accent = accent,
                    openAppIntent = openAppIntent,
                    quickAddIntent = quickAddIntent
                )

                WidgetStyle.FROSTED_DARK -> FrostedDarkWidgetContent(
                    context = context,
                    tasks = dailyTasks + oneTimeRemaining,
                    totalCount = allTasks.size,
                    doneCount = allTasks.count { it.isDone },
                    fontFamily = fontFamily,
                    accent = accent,
                    accentSoft = soft,
                    onAccent = onAcc,
                    timerViews = timerViews,
                    openAppIntent = openAppIntent,
                    quickAddIntent = quickAddIntent
                )

                WidgetStyle.MINIMAL_LIST -> MinimalWidgetContent(
                    tasks = (dailyTasks + oneTimeRemaining).take(5),
                    fontFamily = fontFamily,
                    accent = accent,
                    onAccent = onAcc,
                    openAppIntent = openAppIntent,
                    quickAddIntent = quickAddIntent
                )

                WidgetStyle.COMPACT_COUNTER -> CompactStatsWidgetContent(
                    totalCount = allTasks.size,
                    doneCount = allTasks.count { it.isDone },
                    leftCount = dailyTasks.count { !it.isDone } + oneTimeRemaining.size,
                    dailyDone = dailyTasks.count { it.isDone },
                    dailyTotal = dailyTasks.size,
                    fontFamily = fontFamily,
                    accent = accent,
                    accentSoft = soft,
                    onAccent = onAcc,
                    timerViews = timerViews,
                    openAppIntent = openAppIntent,
                    quickAddIntent = quickAddIntent
                )

                WidgetStyle.TIMELINE -> TimelineWidgetContent(
                    context = context,
                    tasks = (dailyTasks + oneTimeRemaining)
                        .sortedBy { it.windowStartMinutes ?: Int.MAX_VALUE }
                        .take(4),
                    fontFamily = fontFamily,
                    accent = accent,
                    accentSoft = soft,
                    onAccent = onAcc,
                    openAppIntent = openAppIntent,
                    quickAddIntent = quickAddIntent
                )

                WidgetStyle.FOCUS_TIMER -> FocusTimerWidgetContent(
                    context = context,
                    tasks = dailyTasks + oneTimeRemaining,
                    fontFamily = fontFamily,
                    accent = accent,
                    accentSoft = soft,
                    onAccent = onAcc,
                    openAppIntent = openAppIntent
                )

                WidgetStyle.GLASS_OUTLINE -> FramedWidgetContent(
                    context = context,
                    dailyTasks = dailyTasks,
                    oneTimeRemaining = oneTimeRemaining,
                    totalCount = allTasks.size,
                    doneCount = allTasks.count { it.isDone },
                    fontFamily = fontFamily,
                    accent = accent,
                    accentSoft = soft,
                    onAccent = onAcc,
                    timerViews = timerViews,
                    openAppIntent = openAppIntent,
                    quickAddIntent = quickAddIntent
                )
            }
        }
    }
}

private fun TaskFontStyle.toGlanceFontFamily(): FontFamily = FontFamily.SansSerif

@Composable
private fun NorfolkWidgetContent(
    tasks: List<TaskItem>,
    fontFamily: FontFamily,
    accent: ColorProvider,
    openAppIntent: Intent,
    quickAddIntent: Intent
) {
    val today = LocalDate.now()
    val monthLabel = today.month.name
    val yearLabel = today.year.toString()
    val weekStart = today.minusDays(today.dayOfWeek.value.toLong() % 7)
    val weekDays = (0L..6L).map { weekStart.plusDays(it) }
    val dayNames = listOf("S", "M", "T", "W", "T", "F", "S")

    val sageBg = ColorProvider(Color(0xFFC2C7C2))
    val inkBlack = ColorProvider(Color(0xFF0E100F))
    val white = ColorProvider(Color(0xFFFFFFFF))
    val muted = ColorProvider(Color(0xFF3E4440))

    // Thin black frame matching the Norfolk Widgy pack photo
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(inkBlack)
            .padding(2.dp)
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(20.dp)
                .background(sageBg)
        ) {
            // Solid black month/year strip with 3-color stripe
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(inkBlack)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .clickable(actionStartActivity(openAppIntent)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = GlanceModifier.size(width = 3.dp, height = 12.dp).background(ColorProvider(Color(0xFFF43F5E)))) {}
                Spacer(modifier = GlanceModifier.width(2.dp))
                Box(modifier = GlanceModifier.size(width = 3.dp, height = 12.dp).background(ColorProvider(Color(0xFFF59E0B)))) {}
                Spacer(modifier = GlanceModifier.width(2.dp))
                Box(modifier = GlanceModifier.size(width = 3.dp, height = 12.dp).background(ColorProvider(Color(0xFF3B82F6)))) {}
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = monthLabel,
                    style = TextStyle(color = white, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = yearLabel,
                    style = TextStyle(color = ColorProvider(Color(0xFFD1D5DB)), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                )
            }

            // Week strip with today highlighted in black circle
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                weekDays.forEachIndexed { idx, day ->
                    val isToday = day == today
                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dayNames[idx],
                            style = TextStyle(color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                        )
                        Spacer(modifier = GlanceModifier.height(3.dp))
                        Box(
                            modifier = GlanceModifier
                                .size(24.dp)
                                .cornerRadius(12.dp)
                                .background(if (isToday) inkBlack else sageBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.dayOfMonth.toString(),
                                style = TextStyle(
                                    color = if (isToday) white else inkBlack,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = fontFamily
                                )
                            )
                        }
                    }
                }
            }

            // Upcoming tasks divider + interactive rows
            Box(modifier = GlanceModifier.fillMaxWidth().height(1.dp).background(ColorProvider(Color(0xFF9EA5A0)))) {}

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                val preview = tasks.filterNot { it.isDone }.take(2)
                if (preview.isEmpty()) {
                    Text(
                        text = "• All caught up today — tap + to add",
                        style = TextStyle(color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily),
                        modifier = GlanceModifier.clickable(actionStartActivity(quickAddIntent))
                    )
                } else {
                    preview.forEach { task ->
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable(actionRunCallback<ToggleTaskAction>(actionParametersOf(TaskIdKey to task.id))),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = GlanceModifier.size(7.dp).cornerRadius(4.dp).background(accent)) {}
                            Spacer(modifier = GlanceModifier.width(7.dp))
                            Text(
                                text = task.title.uppercase(Locale.getDefault()),
                                style = TextStyle(color = inkBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily),
                                maxLines = 1,
                                modifier = GlanceModifier.defaultWeight()
                            )
                            task.windowStartMinutes?.let {
                                Text(
                                    text = TaskItem.formatMinutesOfDay(it),
                                    style = TextStyle(color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaperDotsWidgetContent(
    tasks: List<TaskItem>,
    dailyDone: Int,
    dailyTotal: Int,
    totalCount: Int,
    doneCount: Int,
    fontFamily: FontFamily,
    accent: ColorProvider,
    openAppIntent: Intent,
    quickAddIntent: Intent
) {
    val today = LocalDate.now()
    val paperBg = ColorProvider(Color(0xFFF6F5F2))
    val ink = ColorProvider(Color(0xFF18181B))
    val muted = ColorProvider(Color(0xFF71717A))
    val monthLabel = today.month.name.lowercase().replaceFirstChar { it.uppercase() }
    val dayName = today.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }

    // Crisp hairline rounded paper card matching Image 2
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(26.dp)
            .background(ink)
            .padding(2.dp)
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(24.dp)
                .background(paperBg)
                .padding(14.dp)
        ) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .clickable(actionStartActivity(openAppIntent)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = today.dayOfMonth.toString(),
                    style = TextStyle(color = ink, fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(text = monthLabel, style = TextStyle(color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
                    Text(text = dayName, style = TextStyle(color = muted, fontSize = 11.sp, fontFamily = fontFamily))
                }
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(12.dp)
                        .background(ink)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                        .clickable(actionStartActivity(quickAddIntent))
                ) {
                    Text(text = "+", style = TextStyle(color = paperBg, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Dot-circle tracker row (filled dot = completed, outlined dot = remaining)
            val dotTotal = if (dailyTotal > 0) dailyTotal.coerceIn(1, 7) else totalCount.coerceIn(1, 7)
            val dotFilled = if (dailyTotal > 0) dailyDone.coerceIn(0, dotTotal) else doneCount.coerceIn(0, dotTotal)
            Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                for (i in 0 until dotTotal) {
                    val filled = i < dotFilled
                    Box(
                        modifier = GlanceModifier
                            .size(22.dp)
                            .cornerRadius(11.dp)
                            .background(if (filled) ink else ColorProvider(Color(0xFF18181B)))
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .fillMaxSize()
                                .cornerRadius(9.dp)
                                .background(if (filled) accent else paperBg)
                        ) {}
                    }
                    Spacer(modifier = GlanceModifier.width(6.dp))
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            val preview = tasks.take(2)
            preview.forEach { task ->
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable(actionRunCallback<ToggleTaskAction>(actionParametersOf(TaskIdKey to task.id))),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (task.isDone) "●" else "○",
                        style = TextStyle(color = if (task.isDone) accent else ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Text(
                        text = task.title,
                        style = TextStyle(
                            color = if (task.isDone) muted else ink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun FrostedDarkWidgetContent(
    context: Context,
    tasks: List<TaskItem>,
    totalCount: Int,
    doneCount: Int,
    fontFamily: FontFamily,
    accent: ColorProvider,
    accentSoft: ColorProvider,
    onAccent: ColorProvider,
    timerViews: RemoteViews,
    openAppIntent: Intent,
    quickAddIntent: Intent
) {
    val pct = if (totalCount > 0) (doneCount * 100) / totalCount else 0
    val left = (totalCount - doneCount).coerceAtLeast(0)
    val now = System.currentTimeMillis()
    val syncedTime = formatWidgetTime(now)
    val white = ColorProvider(Color(0xFFFFFFFF))
    val muted = ColorProvider(Color(0xFF9CA3AF))

    // Real XML rounded drawable background so Android 11 (ColorOS) renders TRUE smooth curves!
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(R.drawable.widget_bg_outer))
            .padding(14.dp)
    ) {
        // Floating smoked-glass completion card (XML rounded inner surface)
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ImageProvider(R.drawable.widget_bg_inner))
                .padding(horizontal = 14.dp, vertical = 11.dp)
                .clickable(actionStartActivity(openAppIntent)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "$pct%",
                    style = TextStyle(color = white, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                )
                Text(
                    text = "$doneCount done • $left left",
                    style = TextStyle(color = muted, fontSize = 10.sp, fontFamily = fontFamily)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "⏱ ",
                        style = TextStyle(color = accent, fontSize = 9.sp, fontFamily = fontFamily)
                    )
                    AndroidRemoteViews(remoteViews = timerViews)
                    Text(
                        text = "  •  $syncedTime",
                        style = TextStyle(color = muted, fontSize = 9.sp, fontFamily = fontFamily)
                    )
                }
            }

            // Manual Refresh button — instantly pulls latest tasks from real app!
            Box(
                modifier = GlanceModifier
                    .size(32.dp)
                    .background(ImageProvider(R.drawable.widget_bg_pill))
                    .clickable(actionRunCallback<RefreshWidgetAction>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "↻",
                    style = TextStyle(color = white, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = GlanceModifier.width(6.dp))

            // Quick Add Task button
            Box(
                modifier = GlanceModifier
                    .cornerRadius(14.dp)
                    .background(accent)
                    .padding(horizontal = 11.dp, vertical = 7.dp)
                    .clickable(actionStartActivity(quickAddIntent))
            ) {
                Text(
                    text = "+ Task",
                    style = TextStyle(color = onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        val preview = tasks.take(3)
        if (preview.isEmpty()) {
            Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "All tasks completed", style = TextStyle(color = muted, fontSize = 12.sp, fontFamily = fontFamily))
            }
        } else {
            preview.forEach { task ->
                WidgetTaskRow(
                    context = context,
                    task = task,
                    nowMillis = now,
                    fontFamily = fontFamily,
                    accent = accent,
                    accentSoft = accentSoft,
                    onAccent = onAccent
                )
                Spacer(modifier = GlanceModifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun MinimalWidgetContent(
    tasks: List<TaskItem>,
    fontFamily: FontFamily,
    accent: ColorProvider,
    onAccent: ColorProvider,
    openAppIntent: Intent,
    quickAddIntent: Intent
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(WidgetTheme.Backdrop)
            .padding(14.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tasks",
                style = TextStyle(color = WidgetTheme.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily),
                modifier = GlanceModifier.defaultWeight().clickable(actionStartActivity(openAppIntent))
            )
            Box(
                modifier = GlanceModifier
                    .cornerRadius(10.dp)
                    .background(accent)
                    .padding(horizontal = 10.dp, vertical = 2.dp)
                    .clickable(actionStartActivity(quickAddIntent))
            ) {
                Text(text = "+", style = TextStyle(color = onAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold))
            }
        }
        Spacer(modifier = GlanceModifier.height(8.dp))
        if (tasks.isEmpty()) {
            Box(modifier = GlanceModifier.fillMaxSize().clickable(actionStartActivity(openAppIntent)), contentAlignment = Alignment.Center) {
                Text(text = "All done!", style = TextStyle(color = WidgetTheme.TextSecondary, fontSize = 13.sp, fontFamily = fontFamily))
            }
        } else {
            tasks.forEach { task ->
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable(actionRunCallback<ToggleTaskAction>(actionParametersOf(TaskIdKey to task.id))),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(18.dp)
                            .cornerRadius(5.dp)
                            .background(if (task.isDone) accent else WidgetTheme.HeroChip),
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.isDone) {
                            Text(text = "✓", style = TextStyle(color = onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold))
                        }
                    }
                    Spacer(modifier = GlanceModifier.width(10.dp))
                    Text(
                        text = task.title,
                        style = TextStyle(
                            color = if (task.isDone) WidgetTheme.TextMuted else WidgetTheme.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactStatsWidgetContent(
    totalCount: Int,
    doneCount: Int,
    leftCount: Int,
    dailyDone: Int,
    dailyTotal: Int,
    fontFamily: FontFamily,
    accent: ColorProvider,
    accentSoft: ColorProvider,
    onAccent: ColorProvider,
    timerViews: RemoteViews,
    openAppIntent: Intent,
    quickAddIntent: Intent
) {
    val pct = if (totalCount > 0) (doneCount * 100) / totalCount else 0
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(WidgetTheme.Backdrop)
            .padding(14.dp)
            .clickable(actionStartActivity(openAppIntent))
    ) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(text = "$pct%", style = TextStyle(color = accent, fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
                Text(text = "Completed today", style = TextStyle(color = WidgetTheme.TextSecondary, fontSize = 11.sp, fontFamily = fontFamily))
            }
            Box(
                modifier = GlanceModifier
                    .cornerRadius(12.dp)
                    .background(accent)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clickable(actionStartActivity(quickAddIntent))
            ) {
                Text(text = "+ Task", style = TextStyle(color = onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
            }
        }
        Spacer(modifier = GlanceModifier.height(12.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            StatTile(value = "$leftCount", label = "LEFT", accent = accent, soft = accentSoft, fontFamily = fontFamily, modifier = GlanceModifier.defaultWeight())
            Spacer(modifier = GlanceModifier.width(8.dp))
            StatTile(value = "$dailyDone/$dailyTotal", label = "DAILY", accent = accent, soft = accentSoft, fontFamily = fontFamily, modifier = GlanceModifier.defaultWeight())
            Spacer(modifier = GlanceModifier.width(8.dp))
            StatTile(value = "$doneCount", label = "DONE", accent = accent, soft = accentSoft, fontFamily = fontFamily, modifier = GlanceModifier.defaultWeight())
        }
        Spacer(modifier = GlanceModifier.height(10.dp))
        Box(modifier = GlanceModifier.cornerRadius(8.dp).background(WidgetTheme.HeroDark).padding(horizontal = 6.dp, vertical = 2.dp)) {
            AndroidRemoteViews(remoteViews = timerViews)
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    accent: ColorProvider,
    soft: ColorProvider,
    fontFamily: FontFamily,
    modifier: GlanceModifier
) {
    Column(
        modifier = modifier.cornerRadius(12.dp).background(soft).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, style = TextStyle(color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
        Text(text = label, style = TextStyle(color = WidgetTheme.TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
    }
}

@Composable
private fun TimelineWidgetContent(
    context: Context,
    tasks: List<TaskItem>,
    fontFamily: FontFamily,
    accent: ColorProvider,
    accentSoft: ColorProvider,
    onAccent: ColorProvider,
    openAppIntent: Intent,
    quickAddIntent: Intent
) {
    val now = System.currentTimeMillis()
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(WidgetTheme.Backdrop)
            .padding(12.dp)
    ) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Today's Slots",
                style = TextStyle(color = WidgetTheme.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily),
                modifier = GlanceModifier.defaultWeight().clickable(actionStartActivity(openAppIntent))
            )
            Box(
                modifier = GlanceModifier.cornerRadius(9.dp).background(accent).padding(horizontal = 9.dp, vertical = 2.dp).clickable(actionStartActivity(quickAddIntent))
            ) {
                Text(text = "+", style = TextStyle(color = onAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold))
            }
        }
        Spacer(modifier = GlanceModifier.height(8.dp))
        tasks.forEach { task ->
            val slot = task.windowStartMinutes?.let { TaskItem.formatMinutesOfDay(it) } ?: "ANY"
            Row(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = slot,
                    style = TextStyle(color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily),
                    modifier = GlanceModifier.width(52.dp)
                )
                Box(modifier = GlanceModifier.defaultWeight()) {
                    WidgetTaskRow(context = context, task = task, nowMillis = now, fontFamily = fontFamily, accent = accent, accentSoft = accentSoft, onAccent = onAccent)
                }
            }
        }
    }
}

@Composable
private fun FocusTimerWidgetContent(
    context: Context,
    tasks: List<TaskItem>,
    fontFamily: FontFamily,
    accent: ColorProvider,
    accentSoft: ColorProvider,
    onAccent: ColorProvider,
    openAppIntent: Intent
) {
    val active = tasks.firstOrNull { it.isTimerRunning }
        ?: tasks.firstOrNull { !it.isDone && it.hasTimerFeature }
        ?: tasks.firstOrNull { !it.isDone }
    val now = System.currentTimeMillis()

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(WidgetTheme.Backdrop)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (active == null) {
            Text(text = "No Active Task", style = TextStyle(color = WidgetTheme.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
        } else {
            val isLocked = active.windowStatus() == TaskWindowStatus.LATE_LOCKED && !active.isDone
            Text(
                text = if (active.isTimerRunning) "FOCUSING NOW" else "NEXT FOCUS",
                style = TextStyle(color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = active.title,
                style = TextStyle(color = WidgetTheme.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily),
                maxLines = 1,
                modifier = GlanceModifier.clickable(actionStartActivity(openAppIntent))
            )
            Spacer(modifier = GlanceModifier.height(8.dp))
            if (active.isTimerRunning) {
                val taskTimerViews = RemoteViews(context.packageName, R.layout.widget_task_timer).apply {
                    setChronometerCountDown(R.id.widget_task_chronometer, false)
                    setChronometer(R.id.widget_task_chronometer, SystemClock.elapsedRealtime() - active.currentElapsedMillis(now), "%s", true)
                    setTextColor(R.id.widget_task_chronometer, 0xFFFFFFFF.toInt())
                }
                Box(modifier = GlanceModifier.cornerRadius(14.dp).background(accentSoft).padding(horizontal = 16.dp, vertical = 6.dp)) {
                    AndroidRemoteViews(remoteViews = taskTimerViews)
                }
            } else {
                Text(
                    text = active.effectiveTargetMinutes?.let { "Goal: ${it}m • overtime allowed" } ?: "Tap to start",
                    style = TextStyle(color = WidgetTheme.TextSecondary, fontSize = 11.sp, fontFamily = fontFamily)
                )
            }
            Spacer(modifier = GlanceModifier.height(10.dp))
            Row {
                if (active.hasTimerFeature) {
                    Box(
                        modifier = GlanceModifier
                            .cornerRadius(14.dp)
                            .background(if (isLocked) WidgetTheme.HighBg else accent)
                            .padding(horizontal = 18.dp, vertical = 7.dp)
                            .clickable(actionRunCallback<ToggleTimerAction>(actionParametersOf(TimerTaskIdKey to active.id)))
                    ) {
                        Text(
                            text = when {
                                isLocked -> "LOCKED"
                                active.isTimerRunning -> "PAUSE"
                                else -> "START"
                            },
                            style = TextStyle(color = if (isLocked) WidgetTheme.HighText else onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(8.dp))
                }
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(14.dp)
                        .background(WidgetTheme.HeroChip)
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                        .clickable(actionRunCallback<ToggleTaskAction>(actionParametersOf(TaskIdKey to active.id)))
                ) {
                    Text(text = "DONE ✓", style = TextStyle(color = WidgetTheme.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
                }
            }
        }
    }
}

@Composable
private fun FramedWidgetContent(
    context: Context,
    dailyTasks: List<TaskItem>,
    oneTimeRemaining: List<TaskItem>,
    totalCount: Int,
    doneCount: Int,
    fontFamily: FontFamily,
    accent: ColorProvider,
    accentSoft: ColorProvider,
    onAccent: ColorProvider,
    timerViews: RemoteViews,
    openAppIntent: Intent,
    quickAddIntent: Intent
) {
    // High-contrast accent outer frame wrapping the obsidian card
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(accent)
            .padding(2.dp)
    ) {
        DashboardWidgetContent(
            context = context,
            dailyTasks = dailyTasks,
            oneTimeRemaining = oneTimeRemaining,
            totalCount = totalCount,
            doneCount = doneCount,
            fontFamily = fontFamily,
            accent = accent,
            accentSoft = accentSoft,
            onAccent = onAccent,
            timerViews = timerViews,
            openAppIntent = openAppIntent,
            quickAddIntent = quickAddIntent
        )
    }
}

@Composable
private fun DashboardWidgetContent(
    context: Context,
    dailyTasks: List<TaskItem>,
    oneTimeRemaining: List<TaskItem>,
    totalCount: Int,
    doneCount: Int,
    fontFamily: FontFamily,
    accent: ColorProvider,
    accentSoft: ColorProvider,
    onAccent: ColorProvider,
    timerViews: RemoteViews,
    openAppIntent: Intent,
    quickAddIntent: Intent
) {
    val dailyDone = dailyTasks.count { it.isDone }
    val pct = if (totalCount > 0) (doneCount * 100) / totalCount else 0
    val nowMillis = System.currentTimeMillis()

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(WidgetTheme.Backdrop)
            .padding(12.dp)
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(16.dp)
                .background(WidgetTheme.HeroDark)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Today's Tasks",
                    style = TextStyle(color = WidgetTheme.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily),
                    modifier = GlanceModifier.defaultWeight().clickable(actionStartActivity(openAppIntent))
                )
                Box(modifier = GlanceModifier.cornerRadius(10.dp).background(accent).padding(horizontal = 8.dp, vertical = 2.dp)) {
                    Text(text = "$pct%", style = TextStyle(color = onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
                }
                Spacer(modifier = GlanceModifier.width(6.dp))
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(10.dp)
                        .background(WidgetTheme.CardDark)
                        .padding(horizontal = 9.dp, vertical = 2.dp)
                        .clickable(actionStartActivity(quickAddIntent))
                ) {
                    Text(text = "+", style = TextStyle(color = WidgetTheme.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
                }
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = GlanceModifier.cornerRadius(8.dp).background(WidgetTheme.HeroChip).clickable(actionStartActivity(openAppIntent))) {
                    AndroidRemoteViews(remoteViews = timerViews)
                }
                Spacer(modifier = GlanceModifier.width(6.dp))
                if (dailyTasks.isNotEmpty()) {
                    Box(modifier = GlanceModifier.cornerRadius(8.dp).background(WidgetTheme.HeroChip).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text(text = "DAILY $dailyDone/${dailyTasks.size}", style = TextStyle(color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
                    }
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        if (dailyTasks.isEmpty() && oneTimeRemaining.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(16.dp)
                    .background(WidgetTheme.CardDark)
                    .clickable(actionStartActivity(openAppIntent)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "All clear! Tap + to add a task.", style = TextStyle(color = WidgetTheme.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
            }
        } else {
            val dailyToShow = dailyTasks.take(3)
            dailyToShow.forEach { task ->
                WidgetTaskRow(context = context, task = task, nowMillis = nowMillis, fontFamily = fontFamily, accent = accent, accentSoft = accentSoft, onAccent = onAccent)
                Spacer(modifier = GlanceModifier.height(6.dp))
            }
            val oneTimeToShow = oneTimeRemaining.take((4 - dailyToShow.size).coerceAtLeast(0))
            oneTimeToShow.forEach { task ->
                WidgetTaskRow(context = context, task = task, nowMillis = nowMillis, fontFamily = fontFamily, accent = accent, accentSoft = accentSoft, onAccent = onAccent)
                Spacer(modifier = GlanceModifier.height(6.dp))
            }
            val hidden = (dailyTasks.size - dailyToShow.size) + (oneTimeRemaining.size - oneTimeToShow.size)
            if (hidden > 0) {
                Text(
                    text = "+$hidden more tasks",
                    style = TextStyle(color = WidgetTheme.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily),
                    modifier = GlanceModifier.clickable(actionStartActivity(openAppIntent))
                )
            }
        }
    }
}

@Composable
private fun WidgetTaskRow(
    context: Context,
    task: TaskItem,
    nowMillis: Long,
    fontFamily: FontFamily,
    accent: ColorProvider,
    accentSoft: ColorProvider,
    onAccent: ColorProvider
) {
    val borderColor = when {
        task.isDone -> WidgetTheme.Ink
        task.priority == TaskPriority.HIGH -> WidgetTheme.HighStroke
        task.priority == TaskPriority.MEDIUM -> WidgetTheme.MedStroke
        else -> WidgetTheme.LowStroke
    }
    val isLocked = task.windowStatus() == TaskWindowStatus.LATE_LOCKED && !task.isDone
    val elapsed = task.currentElapsedMillis(nowMillis)
    val isOvertime = task.isOvertime(nowMillis)

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(14.dp)
            .background(if (task.isDone) WidgetTheme.CardSoft else WidgetTheme.CardDark)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .size(20.dp)
                .cornerRadius(6.dp)
                .background(if (task.isDone) accent else borderColor)
                .padding(2.dp)
                .clickable(actionRunCallback<ToggleTaskAction>(actionParametersOf(TaskIdKey to task.id))),
            contentAlignment = Alignment.Center
        ) {
            if (task.isDone) {
                Text(text = "✓", style = TextStyle(color = onAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold))
            } else {
                Box(modifier = GlanceModifier.fillMaxSize().cornerRadius(4.dp).background(WidgetTheme.CardDark)) {}
            }
        }

        Spacer(modifier = GlanceModifier.width(9.dp))

        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .clickable(actionRunCallback<ToggleTaskAction>(actionParametersOf(TaskIdKey to task.id)))
        ) {
            Text(
                text = task.title,
                style = TextStyle(
                    color = if (task.isDone) WidgetTheme.TextMuted else WidgetTheme.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                ),
                maxLines = 1
            )
            if (task.hasTimerFeature && !task.isDone) {
                val windowText = TaskItem.formatWindow(task.windowStartMinutes, task.windowEndMinutes)
                val targetText = task.effectiveTargetMinutes?.let { "${it}m" }
                val sub = when {
                    isLocked -> "Late start locked"
                    isOvertime -> "Overtime • ${TaskItem.formatDuration(elapsed)}"
                    task.isTimerRunning && targetText != null -> "Running • goal $targetText"
                    windowText != null -> windowText
                    targetText != null -> "$targetText • flexible"
                    else -> null
                }
                if (sub != null) {
                    Text(
                        text = sub,
                        style = TextStyle(
                            color = when {
                                isLocked -> WidgetTheme.HighText
                                isOvertime -> WidgetTheme.MedText
                                task.isTimerRunning -> accent
                                else -> WidgetTheme.TextSecondary
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        when {
            task.hasTimerFeature && !task.isDone && task.isTimerRunning -> {
                val taskTimerViews = RemoteViews(context.packageName, R.layout.widget_task_timer).apply {
                    setChronometerCountDown(R.id.widget_task_chronometer, false)
                    setChronometer(R.id.widget_task_chronometer, SystemClock.elapsedRealtime() - elapsed, "%s", true)
                    setTextColor(R.id.widget_task_chronometer, 0xFFFFFFFF.toInt())
                }
                Spacer(modifier = GlanceModifier.width(6.dp))
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(12.dp)
                        .background(if (isOvertime) WidgetTheme.MedStroke else accent)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .clickable(actionRunCallback<ToggleTimerAction>(actionParametersOf(TimerTaskIdKey to task.id)))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "⏸ ", style = TextStyle(color = WidgetTheme.CardDark, fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        AndroidRemoteViews(remoteViews = taskTimerViews)
                    }
                }
            }
            task.hasTimerFeature && !task.isDone -> {
                Spacer(modifier = GlanceModifier.width(6.dp))
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(12.dp)
                        .background(if (isLocked) WidgetTheme.HighBg else WidgetTheme.HeroChip)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                        .clickable(actionRunCallback<ToggleTimerAction>(actionParametersOf(TimerTaskIdKey to task.id)))
                ) {
                    Text(
                        text = if (isLocked) "LOCK" else "▶",
                        style = TextStyle(
                            color = if (isLocked) WidgetTheme.HighText else WidgetTheme.TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily
                        )
                    )
                }
            }
            task.isDaily -> {
                Spacer(modifier = GlanceModifier.width(6.dp))
                Box(modifier = GlanceModifier.cornerRadius(10.dp).background(accentSoft).padding(horizontal = 7.dp, vertical = 2.dp)) {
                    Text(text = "DAILY", style = TextStyle(color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
                }
            }
            else -> {
                task.dueAtMillis?.let { due ->
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Text(text = formatWidgetTime(due), style = TextStyle(color = WidgetTheme.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily))
                }
            }
        }
    }
}

private fun formatWidgetTime(millis: Long): String {
    val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
    return formatter.format(Date(millis))
}
