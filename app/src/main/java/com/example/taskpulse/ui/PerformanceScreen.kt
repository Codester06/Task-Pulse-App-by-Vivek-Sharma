package com.example.taskpulse.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.sin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.taskpulse.data.ChartPoint
import com.example.taskpulse.data.ActiveWorkSession
import com.example.taskpulse.data.BookItem
import com.example.taskpulse.data.GraphStyle
import com.example.taskpulse.data.HomeLayoutStyle
import com.example.taskpulse.data.WorkLogAnalytics
import com.example.taskpulse.data.WorkSessionEntry
import com.example.taskpulse.data.PerformanceSummary
import com.example.taskpulse.data.ScreenTimeHelper
import com.example.taskpulse.data.ScreenTimeSnapshot
import com.example.taskpulse.data.StatsRange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.taskpulse.ui.theme.LocalAccentColor
import com.example.taskpulse.ui.theme.Palette
import com.example.taskpulse.ui.theme.accentSoftBg
import com.example.taskpulse.ui.theme.onAccentColor

private enum class StatsPage(val title: String, val subtitle: String) {
    MENU("Performance\nAnalytics", "Choose a metric category to explore"),
    COMPLETION("Completion Rate", "7D–Year • Zigzag sweep & 8 chart styles"),
    SCREEN_TIME("Screen Time", "Live usage • Zigzag, Glow, Bars & Dots"),
    BREAKDOWN("Period Breakdown", "Segmented period-by-period progress"),
    WORK_LOG("Work Log\nAnalytics", "7-day session bars & exact second logs"),
    LIBRARY("Library Reading\nAnalytics", "Progress graph & every book breakdown")
}

@Composable
fun PerformanceTabContent(
    summary: PerformanceSummary,
    selectedRange: StatsRange,
    graphStyle: GraphStyle = GraphStyle.SMOOTH_LINE,
    layoutStyle: HomeLayoutStyle = HomeLayoutStyle.CLASSIC_HERO,
    workSessions: List<WorkSessionEntry> = emptyList(),
    activeWorkSession: ActiveWorkSession? = null,
    books: List<BookItem> = emptyList(),
    isActive: Boolean = true,
    visitKey: Int = 0,
    onRangeSelected: (StatsRange) -> Unit,
    onGraphStyleSelected: (GraphStyle) -> Unit = {}
) {
    val context = LocalContext.current
    val accent = LocalAccentColor.current
    var statsPage by remember { mutableStateOf(StatsPage.MENU) }
    var screenTime by remember {
        mutableStateOf(
            ScreenTimeSnapshot(hasPermission = false, totalTodayMillis = 0L, topApps = emptyList(), last7Days = emptyList())
        )
    }
    var chartTapKey by remember { mutableIntStateOf(0) }
    var screenTimeTapKey by remember { mutableIntStateOf(0) }
    var screenTimeStyle by remember { mutableStateOf(0) } // 0=Zigzag Line, 1=Glow Bars, 2=Capsules, 3=Dots
    var refreshStKey by remember { mutableIntStateOf(0) }

    // Two-phase speedometer zigzag sweep: 0% -> zigzag peaks -> actual value (even when actual is 0%!)
    val sweepRise = remember { Animatable(0f) }
    val sweepSettle = remember { Animatable(0f) }

    // Load Screen Time asynchronously off the main thread so app startup stays instant & crash-free!
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        refreshStKey++
    }
    LaunchedEffect(isActive, refreshStKey, statsPage) {
        if (!isActive) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) { ScreenTimeHelper.readToday(context) }
        screenTime = loaded
    }
    LaunchedEffect(isActive, statsPage, selectedRange, graphStyle) {
        if (!isActive) return@LaunchedEffect
        sweepRise.snapTo(0f)
        sweepSettle.snapTo(0f)
        sweepRise.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
        )
        kotlinx.coroutines.delay(55L)
        sweepSettle.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
        )
    }

    val screenTimeSweep = rememberSpeedometerFraction(
        actualFraction = 1f,
        triggerKey = Pair(statsPage, isActive),
        isActive = isActive
    )
    val rise = sweepRise.value
    val settle = sweepSettle.value
    // Helper: 0 -> 100 -> actualPct smoothly!
    val speedoPercent: (Float) -> Float = { actualPct ->
        val safeActual = actualPct.coerceIn(0f, 100f)
        if (settle <= 0f) 100f * rise
        else 100f + (safeActual - 100f) * settle
    }
    val animatedAvgPct = speedoPercent(summary.avgPercent.toFloat()).toInt().coerceIn(0, 100)
    val animatedBestPct = speedoPercent(summary.bestPercent.toFloat()).toInt().coerceIn(0, 100)
    val revealProgress = rise

    AnimatedContent(
        targetState = statsPage,
        transitionSpec = {
            val forward = targetState != StatsPage.MENU
            (fadeIn(tween(180)) + slideInHorizontally(tween(240)) { if (forward) it / 5 else -it / 5 }) togetherWith
                (fadeOut(tween(140)) + slideOutHorizontally(tween(180)) { if (forward) -it / 5 else it / 5 })
        },
        modifier = Modifier.fillMaxSize(),
        label = "stats_subpage"
    ) { page ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "stats_header_${page.name}") {
                PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (page != StatsPage.MENU) {
                            Surface(
                                shape = CircleShape,
                                color = Palette.SurfaceDark,
                                border = BorderStroke(1.dp, Palette.BorderHairline),
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .bounceClick { statsPage = StatsPage.MENU }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Palette.TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = page.title,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = if (page == StatsPage.MENU) 30.sp else 24.sp,
                                    lineHeight = if (page == StatsPage.MENU) 35.sp else 29.sp
                                ),
                                color = Palette.TextOnDark
                            )
                            Text(
                                text = page.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Palette.TextMutedOnDark
                            )
                        }
                        if (page == StatsPage.MENU) {
                            Surface(
                                shape = CircleShape,
                                color = accent.accentSoftBg(),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .bounceClick {
                                        val nowMs = System.currentTimeMillis()
                                        val wlToday = WorkLogAnalytics.todayTotalMillis(workSessions, activeWorkSession, nowMs)
                                        val wlDays = WorkLogAnalytics.last7Days(workSessions, activeWorkSession, nowMs)
                                        val wlMax = wlDays.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
                                        val wlTop = WorkLogAnalytics.topTopics(workSessions, activeWorkSession, nowMs).firstOrNull()?.title ?: "—"
                                        val stMax = screenTime.last7Days.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
                                        val totP = books.sumOf { it.safeTotal }
                                        val readP = books.sumOf { it.safeRead }
                                        val libPct = if (totP > 0) (readP * 100) / totP else 0
                                        ShareCardGenerator.shareAllAnalyticsCard(
                                            context = context,
                                            rangeLabel = selectedRange.label,
                                            avgPct = summary.avgPercent,
                                            bestPct = summary.bestPercent,
                                            screenTimeText = if (screenTime.hasPermission) ScreenTimeHelper.formatHoursMinutes(screenTime.totalTodayMillis) else "—",
                                            screenTimePeakText = if (screenTime.hasPermission) "${stMax}m" else "—",
                                            workLogTodayText = WorkSessionEntry.formatHoursMinutes(wlToday),
                                            workLogSessions = workSessions.size,
                                            workLogTopTopic = wlTop,
                                            libraryBooks = books.size,
                                            libraryPct = libPct,
                                            libraryPagesText = "$readP/$totP p",
                                            miniBars = summary.points.map { (it.percent / 100f).coerceIn(0f, 1f) },
                                            screenBars = screenTime.last7Days.map { (it.minutes.toFloat() / stMax).coerceIn(0f, 1f) },
                                            workBars = wlDays.map { (it.minutes.toFloat() / wlMax).coerceIn(0f, 1f) },
                                            accentArgb = accent.toArgb()
                                        )
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share All Analytics", tint = accent, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (page == StatsPage.MENU) {
                // Clean 2x2 summary KPIs at the top
                item(key = "kpi_row_1") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 50) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatKpiCard(
                                title = "Average",
                                value = "${animatedAvgPct}%",
                                subtitle = "Completion",
                                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                badgeBg = accent.accentSoftBg(),
                                badgeTint = accent,
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            )
                            StatKpiCard(
                                title = "Streak",
                                value = "${(summary.currentStreakDays * revealProgress).toInt()}d",
                                subtitle = "Active days",
                                icon = Icons.Rounded.LocalFireDepartment,
                                badgeBg = Palette.MediumBg,
                                badgeTint = Palette.MediumText,
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                item(key = "kpi_row_2") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 90) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatKpiCard(
                                title = "Best Peak",
                                value = "${animatedBestPct}%",
                                subtitle = "Highest period",
                                icon = Icons.Rounded.WorkspacePremium,
                                badgeBg = accent.accentSoftBg(),
                                badgeTint = accent,
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            )
                            StatKpiCard(
                                title = "Focus Time",
                                value = formatFocusMinutes((summary.totalFocusMinutes * revealProgress).toInt()),
                                subtitle = "Timer logged",
                                icon = Icons.Rounded.Timer,
                                badgeBg = Palette.LowBg,
                                badgeTint = Palette.LowText,
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Progressive Rank Analytics HUD (S -> A -> B -> C; Classic E-Rank untouched!)
                if (layoutStyle != HomeLayoutStyle.CLASSIC_HERO) {
                    item(key = "ff_stats_hud") {
                        val isS = layoutStyle == HomeLayoutStyle.TIMELINE_BOARD
                        val rankTitle = when (layoutStyle) {
                            HomeLayoutStyle.TIMELINE_BOARD -> "S-RANK ANALYTICS HUD"
                            HomeLayoutStyle.SPOTLIGHT_FOCUS -> "A-RANK QUANTUM STATS"
                            HomeLayoutStyle.COMPACT_CHECKLIST -> "B-RANK CYBER STATS"
                            HomeLayoutStyle.BENTO_GRID -> "C-RANK NEON • ${summary.avgPercent}%"
                            else -> ""
                        }
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Palette.SurfaceDark,
                            border = BorderStroke(if (isS) 1.5.dp else 1.dp, accent.copy(alpha = if (isS) 0.55f else 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = rankTitle,
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                        color = accent
                                    )
                                    Text(selectedRange.label, style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
                                }
                                when (layoutStyle) {
                                    HomeLayoutStyle.TIMELINE_BOARD -> {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(shape = RoundedCornerShape(12.dp), color = accent.accentSoftBg(), modifier = Modifier.weight(1f)) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("${summary.avgPercent}%", style = MaterialTheme.typography.titleMedium, color = accent)
                                                    Text("Avg", style = MaterialTheme.typography.labelSmall, color = accent)
                                                }
                                            }
                                            Surface(shape = RoundedCornerShape(12.dp), color = Palette.SurfaceElevated, modifier = Modifier.weight(1f)) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("${summary.bestPercent}%", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                                    Text("Peak", style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
                                                }
                                            }
                                            Surface(shape = RoundedCornerShape(12.dp), color = Palette.SurfaceElevated, modifier = Modifier.weight(1f)) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = if (screenTime.hasPermission) ScreenTimeHelper.formatHoursMinutes(screenTime.totalTodayMillis) else "—",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = Palette.TextPrimary
                                                    )
                                                    Text("Screen", style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
                                                }
                                            }
                                        }
                                    }
                                    HomeLayoutStyle.SPOTLIGHT_FOCUS -> {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(shape = RoundedCornerShape(12.dp), color = accent.accentSoftBg(), modifier = Modifier.weight(1f)) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("${summary.avgPercent}%", style = MaterialTheme.typography.titleMedium, color = accent)
                                                    Text("Avg", style = MaterialTheme.typography.labelSmall, color = accent)
                                                }
                                            }
                                            Surface(shape = RoundedCornerShape(12.dp), color = Palette.SurfaceElevated, modifier = Modifier.weight(1f)) {
                                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("${summary.bestPercent}%", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                                    Text("Peak", style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
                                                }
                                            }
                                        }
                                    }
                                    HomeLayoutStyle.COMPACT_CHECKLIST -> {
                                        Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Palette.SurfaceElevated)) {
                                            Box(modifier = Modifier.fillMaxWidth((summary.avgPercent / 100f).coerceIn(0f, 1f)).height(6.dp).clip(RoundedCornerShape(3.dp)).background(accent))
                                        }
                                    }
                                    else -> Unit
                                }
                            }
                        }
                    }
                }

                // Categorized graph navigation buttons
                item(key = "cat_title") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 125) {
                        Text(
                            text = "Explore Graphs & Logs",
                            style = MaterialTheme.typography.titleMedium,
                            color = Palette.TextOnDark,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                item(key = "cat_worklog_summary") {
                    val wlToday = WorkLogAnalytics.todayTotalMillis(workSessions, activeWorkSession, System.currentTimeMillis())
                    val wlTop = WorkLogAnalytics.topTopics(workSessions, activeWorkSession, System.currentTimeMillis()).firstOrNull()?.title ?: "No sessions yet"
                    StatsCategoryButton(
                        icon = Icons.Rounded.Timer,
                        title = "Work Log",
                        subtitle = "${workSessions.size} sessions • Top: $wlTop",
                        badge = WorkSessionEntry.formatHoursMinutes(wlToday),
                        accent = accent,
                        onClick = { statsPage = StatsPage.WORK_LOG }
                    )
                }
                item(key = "cat_library_summary") {
                    val totPages = books.sumOf { it.safeTotal }
                    val readPages = books.sumOf { it.safeRead }
                    val libPct = if (totPages > 0) (readPages * 100) / totPages else 0
                    StatsCategoryButton(
                        icon = Icons.Rounded.BarChart,
                        title = "Library Reading",
                        subtitle = "${books.size} books • $readPages / $totPages pages read",
                        badge = "$libPct%",
                        accent = accent,
                        onClick = { statsPage = StatsPage.LIBRARY }
                    )
                }
                item(key = "cat_completion") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 145) {
                        StatsCategoryButton(
                            icon = Icons.Rounded.ShowChart,
                            title = "Completion Graph",
                            subtitle = "7D, 30D, 3M, 6M, 12M & Year • 8 styles",
                            badge = "${summary.avgPercent}%",
                            accent = accent,
                            onClick = { statsPage = StatsPage.COMPLETION }
                        )
                    }
                }
                item(key = "cat_screen_time") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 175) {
                        StatsCategoryButton(
                            icon = Icons.Rounded.PhoneAndroid,
                            title = "Screen Time",
                            subtitle = "7-day phone usage • Zigzag, Glow, Bars & Dots",
                            badge = if (screenTime.hasPermission) ScreenTimeHelper.formatHoursMinutes(screenTime.totalTodayMillis) else "Setup",
                            accent = accent,
                            onClick = { statsPage = StatsPage.SCREEN_TIME }
                        )
                    }
                }
                item(key = "cat_breakdown") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 205) {
                        StatsCategoryButton(
                            icon = Icons.Rounded.BarChart,
                            title = "Period Breakdown",
                            subtitle = "Segmented meter bars for each period",
                            badge = "${summary.points.size} pts",
                            accent = accent,
                            onClick = { statsPage = StatsPage.BREAKDOWN }
                        )
                    }
                }
            }

            if (page == StatsPage.COMPLETION) {
                // Timeframe selector pills: 7D, 30D, 3M, 6M, 12M, Year
                item(key = "range_pills") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                    StatsRange.entries.forEach { range ->
                        val selected = range == selectedRange
                        val bg by animateColorAsState(
                            targetValue = if (selected) accent else Palette.InkElevated,
                            animationSpec = tween(160),
                            label = "stats_range_bg"
                        )
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = bg,
                            border = if (selected) null else BorderStroke(1.dp, Palette.BorderHairline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .bounceClick { onRangeSelected(range) }
                        ) {
                            Text(
                                text = range.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) accent.onAccentColor() else Palette.TextOnDark,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
        }

        // Hero Graph Card with animated curve/bars/glow/wave/step/dots/meters/rings
        item(key = "hero_chart") {
            PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 95) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Palette.HeroBrush)
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(26.dp))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Completion Rate",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Palette.TextMutedOnDark
                                )
                                Text(
                                    text = "${animatedAvgPct}% avg",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Palette.TextOnDark
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = accent.accentSoftBg()
                                ) {
                                    Text(
                                        text = selectedRange.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Palette.SurfaceElevated,
                                    border = BorderStroke(1.dp, Palette.BorderHairline),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .bounceClick {
                                            ShareCardGenerator.shareAnalyticsCard(
                                                context = context,
                                                title = "Completion Rate • ${selectedRange.label}",
                                                heroValue = "${summary.avgPercent}% avg",
                                                subtitle = "Best ${summary.bestPercent}% • ${selectedRange.label} trend",
                                                labels = summary.points.map { it.label },
                                                values = summary.points.map { (it.percent / 100f).coerceIn(0f, 1f) },
                                                accentArgb = accent.toArgb()
                                            )
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Share, contentDescription = "Share", tint = accent, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        // Live Graph Style Switcher (8 modern chart styles!)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GraphStyle.entries.forEach { gStyle ->
                                val active = gStyle == graphStyle
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) accent else Palette.SurfaceElevated,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .bounceClick { onGraphStyleSelected(gStyle) }
                                ) {
                                    Text(
                                        text = gStyle.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (active) accent.onAccentColor() else Palette.TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        PerformanceLineChart(
                            points = summary.points,
                            accent = accent,
                            graphStyle = graphStyle,
                            sweepRise = rise,
                            sweepSettle = settle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        )

                        if (graphStyle != GraphStyle.HORIZONTAL_METERS) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                summary.points.forEach { pt ->
                                    Text(
                                        text = pt.label,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                        color = Palette.TextMutedOnDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // end hero_chart

        // Graph 2 on Completion page: Concentric Distribution Rings
        item(key = "comp_rings_card") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Palette.SurfaceDark,
                border = BorderStroke(1.dp, Palette.BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Momentum Rings", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                            Text("Last 5 periods layered radially", style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
                        }
                        Text("${summary.bestPercent}% peak", style = MaterialTheme.typography.labelLarge, color = accent)
                    }
                    PerformanceLineChart(
                        points = summary.points,
                        accent = accent,
                        graphStyle = GraphStyle.RADIAL_RINGS,
                        sweepRise = rise,
                        sweepSettle = settle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(195.dp)
                    )
                }
            }
        }

        // Graph 3 on Completion page: Tall Glow Gradient Columns
        item(key = "comp_glow_card") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Palette.SurfaceDark,
                border = BorderStroke(1.dp, Palette.BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Period Volume", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                            Text("Peak comparison across ${selectedRange.label}", style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
                        }
                        Text("${summary.currentStreakDays}d streak", style = MaterialTheme.typography.labelLarge, color = accent)
                    }
                    PerformanceLineChart(
                        points = summary.points,
                        accent = accent,
                        graphStyle = GraphStyle.GRADIENT_COLUMNS,
                        sweepRise = rise,
                        sweepSettle = settle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        summary.points.forEach { pt ->
                            Text(
                                text = pt.label,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = Palette.TextMuted
                            )
                        }
                    }
                }
            }
        }
        } // end StatsPage.COMPLETION

        if (page == StatsPage.SCREEN_TIME) {
        // Screen Time card (reads live phone usage via UsageStatsManager)
        item(key = "screen_time_card") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Palette.SurfaceDark,
                border = BorderStroke(1.dp, Palette.BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(accent.accentSoftBg(), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.PhoneAndroid,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Screen Time Today",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Palette.TextPrimary
                                )
                                Text(
                                    text = if (screenTime.hasPermission) {
                                        "Live phone foreground usage"
                                    } else {
                                        "Tap Enable to grant Usage Access"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Palette.TextSecondary
                                )
                            }
                        }

                        if (screenTime.hasPermission) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = ScreenTimeHelper.formatHoursMinutes(screenTime.totalTodayMillis),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accent
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Palette.SurfaceElevated,
                                    border = BorderStroke(1.dp, Palette.BorderHairline),
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .bounceClick {
                                            val maxM = screenTime.last7Days.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
                                            ShareCardGenerator.shareAnalyticsCard(
                                                context = context,
                                                title = "Screen Time • 7 Days",
                                                heroValue = ScreenTimeHelper.formatHoursMinutes(screenTime.totalTodayMillis),
                                                subtitle = "Today • 7-Day Avg ${ScreenTimeHelper.formatHoursMinutes(screenTime.avg7DayMinutes * 60_000L)}",
                                                labels = screenTime.last7Days.map { it.label },
                                                values = screenTime.last7Days.map { (it.minutes.toFloat() / maxM).coerceIn(0f, 1f) },
                                                accentArgb = accent.toArgb()
                                            )
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Share, contentDescription = "Share", tint = accent, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = accent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .bounceClick { ScreenTimeHelper.openUsageAccessSettings(context) }
                            ) {
                                Text(
                                    text = "Enable",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent.onAccentColor(),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Dedicated Screen Time Graph Style Switcher (Line, Glow, Bars, Dots)
                    if (screenTime.hasPermission && screenTime.last7Days.isNotEmpty()) {
                        val stLabels = listOf("Zigzag", "Glow", "Bars", "Dots")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            stLabels.forEachIndexed { idx, label ->
                                val active = screenTimeStyle == idx
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) accent else Palette.SurfaceElevated,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .bounceClick {
                                            screenTimeStyle = idx
                                            screenTimeTapKey++
                                        }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (active) accent.onAccentColor() else Palette.TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        val maxMin = screenTime.last7Days.maxOfOrNull { it.minutes }?.coerceAtLeast(30) ?: 60
                        val stZigzag = floatArrayOf(0.32f, 0.92f, 0.42f, 1.00f, 0.28f, 0.86f, 0.52f)
                        val stFractions = screenTime.last7Days.mapIndexed { idx, pt ->
                            val rawRatio = (pt.minutes.toFloat() / maxMin.toFloat()).coerceIn(0f, 1f)
                            val stPeak = stZigzag[idx % stZigzag.size]
                            val valAnim = if (settle <= 0f) stPeak * rise else stPeak + (rawRatio - stPeak) * settle
                            (valAnim * screenTimeSweep).coerceIn(0.02f, 1f)
                        }

                        if (screenTimeStyle == 0 || screenTimeStyle == 3) {
                            // Crisp sharp Zigzag Line or Dot-Stem chart for Screen Time!
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(196.dp)
                                    .padding(top = 6.dp, start = 8.dp, end = 8.dp)
                            ) {
                                val w = size.width
                                val h = size.height
                                val pad = 8.dp.toPx()
                                val ch = h - pad * 2f
                                val stepX = if (stFractions.size > 1) w / (stFractions.size - 1) else w / 2f
                                val pts = stFractions.mapIndexed { i, f ->
                                    Offset(i * stepX, pad + ch * (1f - f))
                                }

                                listOf(0f, 0.5f, 1f).forEach { lvl ->
                                    val y = pad + ch * (1f - lvl)
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.1f),
                                        start = Offset(0f, y),
                                        end = Offset(w, y),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }

                                if (screenTimeStyle == 0 && pts.size > 1) {
                                    // Sharp zigzag fill + stroke
                                    val fill = Path().apply {
                                        moveTo(pts.first().x, h - pad)
                                        pts.forEach { lineTo(it.x, it.y) }
                                        lineTo(pts.last().x, h - pad)
                                        close()
                                    }
                                    drawPath(
                                        path = fill,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(accent.copy(alpha = 0.34f), Color.Transparent),
                                            startY = pad,
                                            endY = h
                                        )
                                    )
                                    val stroke = Path().apply {
                                        moveTo(pts.first().x, pts.first().y)
                                        for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                                    }
                                    drawPath(
                                        path = stroke,
                                        color = accent,
                                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    pts.forEachIndexed { idx, p ->
                                        val isToday = idx == pts.lastIndex
                                        drawCircle(color = if (isToday) Color.White else accent, radius = if (isToday) 5.dp.toPx() else 3.5.dp.toPx(), center = p)
                                    }
                                } else {
                                    // Dot-Stems
                                    pts.forEachIndexed { idx, p ->
                                        val isToday = idx == pts.lastIndex
                                        drawLine(
                                            color = accent.copy(alpha = if (isToday) 0.9f else 0.45f),
                                            start = Offset(p.x, h - pad),
                                            end = p,
                                            strokeWidth = 2.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                        drawCircle(color = if (isToday) Color.White else accent, radius = if (isToday) 6.dp.toPx() else 4.5.dp.toPx(), center = p)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                screenTime.last7Days.forEachIndexed { idx, pt ->
                                    val isToday = idx == screenTime.last7Days.lastIndex
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = if (pt.minutes >= 60) "${pt.minutes / 60}h" else "${pt.minutes}m",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                            color = if (isToday) accent else Palette.TextMuted
                                        )
                                        Text(
                                            text = pt.label,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                            color = if (isToday) Palette.TextPrimary else Palette.TextMuted
                                        )
                                    }
                                }
                            }
                        } else {
                            // Glow Gradient Columns (1) or Capsule Bars (2)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                screenTime.last7Days.forEachIndexed { idx, pt ->
                                    val barFraction = stFractions[idx]
                                    val isToday = idx == screenTime.last7Days.lastIndex
                                    val barBg = if (screenTimeStyle == 1) {
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                if (isToday) accent else accent.copy(alpha = 0.6f),
                                                accent.copy(alpha = 0.1f)
                                            )
                                        )
                                    } else {
                                        Brush.verticalGradient(
                                            colors = if (isToday) listOf(accent, accent) else listOf(Palette.SurfaceElevated, Palette.SurfaceElevated)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom
                                    ) {
                                        Text(
                                            text = if (pt.minutes >= 60) "${pt.minutes / 60}h" else "${pt.minutes}m",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                            color = if (isToday) accent else Palette.TextMuted
                                        )
                                        Box(
                                            modifier = Modifier
                                                .padding(vertical = 4.dp)
                                                .size(width = 24.dp, height = (150f * barFraction).dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(barBg)
                                        )
                                        Text(
                                            text = pt.label,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                            color = if (isToday) Palette.TextPrimary else Palette.TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // end screen_time_card

        // Graph 2 on Screen Time page: Today vs 7-Day Average vs Peak Day comparison
        if (screenTime.hasPermission) {
            item(key = "screen_time_compare") {
                val todayMin = (screenTime.totalTodayMillis / 60_000L).toInt()
                val maxCompare = maxOf(todayMin, screenTime.avg7DayMinutes, screenTime.peak7DayMinutes, 60)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Palette.SurfaceDark,
                    border = BorderStroke(1.dp, Palette.BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Usage Benchmarks", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                        val peakLabel = if (screenTime.peak7DayDate.isNotBlank()) {
                            "Peak Day • ${screenTime.peak7DayDate}"
                        } else {
                            "Peak Day"
                        }
                        val rows = listOf(
                            Triple("Today", todayMin, accent),
                            Triple("7-Day Avg", screenTime.avg7DayMinutes, accent.copy(alpha = 0.72f)),
                            Triple(peakLabel, screenTime.peak7DayMinutes, Palette.MediumText)
                        )
                        rows.forEachIndexed { idx, (label, mins, col) ->
                            val raw = (mins.toFloat() / maxCompare.toFloat()).coerceIn(0f, 1f)
                            val f = (raw * screenTimeSweep).coerceIn(0.03f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelLarge, color = Palette.TextSecondary)
                                    Text(ScreenTimeHelper.formatHoursMinutes(mins * 60_000L), style = MaterialTheme.typography.labelLarge, color = col)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Palette.SurfaceElevated)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(f)
                                            .height(12.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(col)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Graph 3 on Screen Time page: 30-Day Trend (tall zigzag line chart)
            if (screenTime.last30Days.isNotEmpty()) {
                item(key = "screen_time_30d") {
                    val max30 = screenTime.last30Days.maxOfOrNull { it.minutes }?.coerceAtLeast(30) ?: 60
                    val zz30 = floatArrayOf(0.28f, 0.90f, 0.40f, 1.00f, 0.34f, 0.85f)
                    val fr30 = screenTime.last30Days.mapIndexed { i, pt ->
                        val raw = (pt.minutes.toFloat() / max30.toFloat()).coerceIn(0f, 1f)
                        val peak = zz30[i % zz30.size]
                        val v = if (settle <= 0f) peak * rise else peak + (raw - peak) * settle
                        (v * screenTimeSweep).coerceIn(0.02f, 1f)
                    }
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Palette.SurfaceDark,
                        border = BorderStroke(1.dp, Palette.BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("30-Day Daily Avg", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                    Text("5-day rolling trend across last month", style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
                                }
                                Text(
                                    ScreenTimeHelper.formatHoursMinutes(screenTime.last30Days.last().minutes * 60_000L),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(185.dp)
                                    .padding(horizontal = 6.dp)
                            ) {
                                val w = size.width
                                val h = size.height
                                val pad = 8.dp.toPx()
                                val ch = h - pad * 2f
                                val stepX = if (fr30.size > 1) w / (fr30.size - 1) else w / 2f
                                val pts = fr30.mapIndexed { i, f -> Offset(i * stepX, pad + ch * (1f - f)) }
                                listOf(0f, 0.5f, 1f).forEach { lvl ->
                                    val y = pad + ch * (1f - lvl)
                                    drawLine(Color.White.copy(alpha = 0.09f), Offset(0f, y), Offset(w, y), 1.dp.toPx())
                                }
                                if (pts.size > 1) {
                                    val fill = Path().apply {
                                        moveTo(pts.first().x, h - pad)
                                        pts.forEach { lineTo(it.x, it.y) }
                                        lineTo(pts.last().x, h - pad)
                                        close()
                                    }
                                    drawPath(
                                        fill,
                                        Brush.verticalGradient(listOf(accent.copy(alpha = 0.34f), Color.Transparent), pad, h)
                                    )
                                    val line = Path().apply {
                                        moveTo(pts.first().x, pts.first().y)
                                        for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                                    }
                                    drawPath(line, accent, style = Stroke(2.8.dp.toPx(), cap = StrokeCap.Round))
                                }
                                pts.forEachIndexed { idx, p ->
                                    drawCircle(
                                        color = if (idx == pts.lastIndex) Color.White else accent,
                                        radius = if (idx == pts.lastIndex) 5.5.dp.toPx() else 3.8.dp.toPx(),
                                        center = p
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                screenTime.last30Days.forEach { pt ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(ScreenTimeHelper.formatHoursMinutes(pt.minutes * 60_000L), style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp), color = Palette.TextMuted)
                                        Text(pt.label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = Palette.TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        } // end StatsPage.SCREEN_TIME

        if (page == StatsPage.BREAKDOWN) {
        item(key = "breakdown_title") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatsRange.entries.forEach { range ->
                    val selected = range == selectedRange
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (selected) accent else Palette.InkElevated,
                        border = if (selected) null else BorderStroke(1.dp, Palette.BorderHairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .bounceClick { onRangeSelected(range) }
                    ) {
                        Text(
                            text = range.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) accent.onAccentColor() else Palette.TextOnDark,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Graph + Hybrid Matrix on Period Breakdown page
        item(key = "breakdown_graph") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Palette.HeroBrush)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(26.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Period Trend", style = MaterialTheme.typography.titleMedium, color = Palette.TextOnDark)
                            Text("Sharp zigzag progress across ${selectedRange.label}", style = MaterialTheme.typography.bodySmall, color = Palette.TextMutedOnDark)
                        }
                        Text("${animatedAvgPct}% avg", style = MaterialTheme.typography.titleMedium, color = accent)
                    }
                    PerformanceLineChart(
                        points = summary.points,
                        accent = accent,
                        graphStyle = GraphStyle.SMOOTH_LINE,
                        sweepRise = rise,
                        sweepSettle = settle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(215.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        summary.points.forEach { pt ->
                            Text(pt.label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = Palette.TextMutedOnDark)
                        }
                    }
                }
            }
        }

        item(key = "breakdown_summary_row") {
            val highPct = summary.points.maxOfOrNull { it.percent } ?: 0
            val lowPct = summary.points.minOfOrNull { it.percent } ?: 0
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatKpiCard("Peak", "$highPct%", "Highest", Icons.Rounded.WorkspacePremium, accent.accentSoftBg(), accent, {}, Modifier.weight(1f))
                StatKpiCard("Average", "${summary.avgPercent}%", "Mean", Icons.AutoMirrored.Rounded.TrendingUp, Palette.LowBg, Palette.LowText, {}, Modifier.weight(1f))
                StatKpiCard("Lowest", "$lowPct%", "Floor", Icons.Rounded.Timer, Palette.MediumBg, Palette.MediumText, {}, Modifier.weight(1f))
            }
        }

        item(key = "breakdown_card") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Palette.SurfaceWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    summary.points.forEachIndexed { idx, pt ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = pt.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = Palette.TextPrimary,
                                modifier = Modifier.size(width = 44.dp, height = 20.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Palette.SurfaceSoft)
                            ) {
                                val bdPeaks = floatArrayOf(0.28f, 0.94f, 0.38f, 1.00f, 0.24f, 0.88f, 0.45f, 0.96f)
                                val peak = bdPeaks[idx % bdPeaks.size]
                                val raw = (pt.percent / 100f).coerceIn(0f, 1f)
                                val fraction = (if (settle <= 0f) peak * rise else peak + (raw - peak) * settle).coerceIn(0f, 1f)
                                // Sleek segmented pill-meter bar distinct from the hero & Screen Time charts
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val totalSegs = 12
                                    val litSegs = (fraction * totalSegs).toInt()
                                    for (s in 0 until totalSegs) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(if (s < litSegs) accent else Palette.BorderHairline)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${pt.percent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Palette.TextSecondary
                            )
                        }
                    }
                }
            }
        }
        } // end StatsPage.BREAKDOWN

        if (page == StatsPage.WORK_LOG) {
            val nowMs = System.currentTimeMillis()
            val wlDays = WorkLogAnalytics.last7Days(workSessions, activeWorkSession, nowMs)
            val wlMax = wlDays.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
            val wlTodayMs = WorkLogAnalytics.todayTotalMillis(workSessions, activeWorkSession, nowMs)
            item(key = "stats_wl_graph") {
                Surface(
                    shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                    color = Palette.SurfaceDark,
                    border = BorderStroke(1.dp, Palette.BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("7-Day Work Log", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                            Text(WorkSessionEntry.formatHoursMinutes(wlTodayMs), style = MaterialTheme.typography.titleMedium, color = accent)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            wlDays.forEach { pt ->
                                val frac = (pt.minutes.toFloat() / wlMax).coerceIn(0.06f, 1f)
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom, modifier = Modifier.weight(1f)) {
                                    Text("${pt.minutes}m", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Palette.TextMuted)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(width = 18.dp, height = (110f * frac).dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(accent)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(pt.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Palette.TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
            if (workSessions.isEmpty()) {
                item(key = "stats_wl_empty") {
                    Text("No work sessions logged yet.", style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
                }
            } else {
                workSessions.take(15).forEach { s ->
                    item(key = "stats_wl_${s.id}") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Palette.SurfaceDark,
                            border = BorderStroke(1.dp, Palette.BorderHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.title, style = MaterialTheme.typography.titleSmall, color = Palette.TextPrimary)
                                    Text("${s.category} • ${s.formattedDateShort()}", style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
                                }
                                Text(WorkSessionEntry.formatHoursMinutes(s.durationMillis), style = MaterialTheme.typography.labelLarge, color = accent)
                            }
                        }
                    }
                }
            }
        } // end StatsPage.WORK_LOG

        if (page == StatsPage.LIBRARY) {
            val totPages = books.sumOf { it.safeTotal }
            val readPages = books.sumOf { it.safeRead }
            val leftPages = (totPages - readPages).coerceAtLeast(0)
            val libPct = if (totPages > 0) (readPages * 100) / totPages else 0
            item(key = "stats_lib_hero") {
                Surface(
                    shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                    color = Palette.SurfaceDark,
                    border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Overall Reading Progress", style = MaterialTheme.typography.titleLarge, color = Palette.TextPrimary)
                            Text("$libPct%", style = MaterialTheme.typography.headlineMedium, color = accent)
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(Palette.SurfaceElevated)) {
                            Box(modifier = Modifier.fillMaxWidth((libPct / 100f).coerceIn(0f, 1f)).height(12.dp).clip(RoundedCornerShape(6.dp)).background(accent))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$readPages Pages Read", style = MaterialTheme.typography.bodyMedium, color = accent)
                            Text("$leftPages Pages Remaining", style = MaterialTheme.typography.bodyMedium, color = Palette.TextSecondary)
                        }
                    }
                }
            }
            if (books.isNotEmpty()) {
                item(key = "stats_lib_bar_graph") {
                    Surface(
                        shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                        color = Palette.SurfaceDark,
                        border = BorderStroke(1.dp, Palette.BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Book Completion Graph", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                            Row(
                                modifier = Modifier.fillMaxWidth().height(180.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                books.take(7).forEach { b ->
                                    val bpct = if (b.safeTotal > 0) (b.safeRead * 100) / b.safeTotal else 0
                                    val frac = (bpct / 100f).coerceIn(0.06f, 1f)
                                    val shortTitle = b.title.trim().split(" ").firstOrNull()?.take(8) ?: "Book"
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("$bpct%", style = MaterialTheme.typography.labelLarge, color = accent)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(width = 24.dp, height = 115.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Palette.SurfaceElevated),
                                            contentAlignment = Alignment.BottomCenter
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height((115f * frac).dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(accent)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(shortTitle, style = MaterialTheme.typography.labelMedium, color = Palette.TextPrimary, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (books.isEmpty()) {
                item(key = "stats_lib_empty") {
                    Text("No books added to your Library yet.", style = MaterialTheme.typography.bodyMedium, color = Palette.TextSecondary)
                }
            } else {
                books.forEach { b ->
                    val bpct = if (b.safeTotal > 0) (b.safeRead * 100) / b.safeTotal else 0
                    val bLeft = (b.safeTotal - b.safeRead).coerceAtLeast(0)
                    item(key = "stats_lib_${b.id}") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Palette.SurfaceDark,
                            border = BorderStroke(1.dp, Palette.BorderHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.title, style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                        if (b.author.isNotBlank()) Text(b.author, style = MaterialTheme.typography.bodyMedium, color = Palette.TextMuted)
                                    }
                                    Text("$bpct%", style = MaterialTheme.typography.titleMedium, color = accent)
                                }
                                Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(Palette.SurfaceElevated)) {
                                    Box(modifier = Modifier.fillMaxWidth((bpct / 100f).coerceIn(0f, 1f)).height(10.dp).clip(RoundedCornerShape(5.dp)).background(accent))
                                }
                                Text("${b.safeRead} / ${b.safeTotal} Pages Read  •  $bLeft Remaining", style = MaterialTheme.typography.bodyMedium, color = Palette.TextSecondary)
                            }
                        }
                    }
                }
            }
        } // end StatsPage.LIBRARY
        } // end LazyColumn
    } // end AnimatedContent
}

@Composable
private fun StatsCategoryButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
        color = Palette.SurfaceDark,
        border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Palette.cardRadiusDp.dp))
            .bounceClick { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(accent.accentSoftBg(), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary, maxLines = 1)
            }
            Surface(shape = RoundedCornerShape(10.dp), color = accent.accentSoftBg()) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Palette.TextMuted, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun PerformanceLineChart(
    points: List<ChartPoint>,
    accent: Color,
    graphStyle: GraphStyle,
    sweepRise: Float,
    sweepSettle: Float,
    modifier: Modifier = Modifier
) {
    // Speedometer zigzag sweep for every point: 0% -> lively zigzag mountain peaks -> actual pt.percent!
    val effectivePercent: (ChartPoint, Int) -> Float = { pt, idx ->
        val raw = pt.percent.coerceIn(0, 100).toFloat()
        // Alternating high/low peak envelope so the chart sweeps in an energetic zigzag pattern,
        // never a flat uniform wall going straight up and down!
        val zigzagPeaks = floatArrayOf(0.28f, 0.94f, 0.38f, 1.00f, 0.24f, 0.88f, 0.45f, 0.96f)
        val peakHeight = 100f * zigzagPeaks[idx % zigzagPeaks.size]
        val waveLead = (idx.toFloat() / (points.size.coerceAtLeast(2) - 1)) * 0.16f
        if (sweepSettle <= 0f) {
            val localRise = ((sweepRise - waveLead) / (1f - waveLead).coerceAtLeast(0.2f)).coerceIn(0f, 1f)
            peakHeight * localRise
        } else {
            val localSettle = ((sweepSettle - waveLead * 0.55f) / (1f - waveLead * 0.55f).coerceAtLeast(0.2f)).coerceIn(0f, 1f)
            (peakHeight + (raw - peakHeight) * localSettle).coerceIn(0f, 100f)
        }
    }
    val revealFraction = sweepRise
    val zeroWaveAmount = (1f - sweepSettle) * sweepRise

    if (graphStyle == GraphStyle.HORIZONTAL_METERS) {
        Column(
            modifier = modifier.padding(vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            points.take(6).forEachIndexed { idx, pt ->
                val pct = effectivePercent(pt, idx) / 100f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Palette.TextMutedOnDark,
                        maxLines = 1,
                        modifier = Modifier.size(width = 36.dp, height = 16.dp)
                    )
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(12.dp)
                    ) {
                        val segments = 16
                        val gap = 3.dp.toPx()
                        val segW = (size.width - gap * (segments - 1)) / segments
                        val filledSegs = (pct * segments)
                        for (s in 0 until segments) {
                            val x = s * (segW + gap)
                            val isLit = s < filledSegs
                            val alpha = if (isLit) (0.55f + 0.45f * (s.toFloat() / segments)) else 0.12f
                            drawRoundRect(
                                color = if (isLit) accent.copy(alpha = alpha) else Color.White.copy(alpha = 0.08f),
                                topLeft = Offset(x, 0f),
                                size = Size(segW.coerceAtLeast(2f), size.height),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        }
                    }
                    Text(
                        text = "${(pct * 100f).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (pt.hasData || pct > 0.01f) accent else Palette.TextMutedOnDark,
                        modifier = Modifier.size(width = 34.dp, height = 16.dp)
                    )
                }
            }
        }
        return
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val topPad = 14.dp.toPx()
        val botPad = 10.dp.toPx()
        val chartH = h - topPad - botPad

        if (points.isEmpty()) return@Canvas

        // RADIAL_RINGS style: sleek concentric progress rings (sweeps gently even at 0%!)
        if (graphStyle == GraphStyle.RADIAL_RINGS) {
            val center = Offset(w / 2f, h / 2f)
            val displayPts = points.takeLast(5)
            val maxRadius = (minOf(w, h) / 2f) - 10.dp.toPx()
            val strokeW = (maxRadius / (displayPts.size + 1.2f)).coerceAtMost(11.dp.toPx())
            displayPts.forEachIndexed { i, pt ->
                val r = maxRadius - i * (strokeW + 5.dp.toPx())
                if (r <= 8f) return@forEachIndexed
                val ringAlpha = (1f - i * 0.16f).coerceAtLeast(0.32f)
                val pctVal = effectivePercent(pt, i)
                val sweepDeg = 360f * (pctVal / 100f)
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = r,
                    center = center,
                    style = Stroke(width = strokeW)
                )
                if (sweepDeg > 0.5f) {
                    drawArc(
                        color = accent.copy(alpha = if (pt.percent > 0) ringAlpha else ringAlpha * 0.65f),
                        startAngle = -90f,
                        sweepAngle = sweepDeg,
                        useCenter = false,
                        topLeft = Offset(center.x - r, center.y - r),
                        size = Size(r * 2f, r * 2f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
            }
            return@Canvas
        }

        // Animated horizontal gridline reveal
        listOf(0f, 0.5f, 1f).forEach { level ->
            val y = topPad + chartH * (1f - level)
            drawLine(
                color = Color.White.copy(alpha = 0.12f * revealFraction.coerceAtLeast(0.25f)),
                start = Offset(0f, y),
                end = Offset(w * revealFraction.coerceAtLeast(0.15f), y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val stepX = if (points.size > 1) w / (points.size - 1) else w / 2f
        val coords = points.mapIndexed { index, pt ->
            val x = if (points.size > 1) index * stepX else w / 2f
            val animatedPct = effectivePercent(pt, index)
            val y = topPad + chartH * (1f - (animatedPct / 100f))
            Offset(x, y)
        }

        when (graphStyle) {
            GraphStyle.CAPSULE_BARS -> {
                val barSlot = w / points.size
                val barW = (barSlot * 0.52f).coerceIn(10.dp.toPx(), 28.dp.toPx())
                points.forEachIndexed { idx, pt ->
                    val cx = barSlot * idx + barSlot / 2f
                    val animatedPct = effectivePercent(pt, idx)
                    val barH = (chartH * (animatedPct / 100f)).coerceAtLeast(4.dp.toPx())
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.06f),
                        topLeft = Offset(cx - barW / 2f, topPad),
                        size = Size(barW, chartH),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                    drawRoundRect(
                        color = if (pt.hasData || animatedPct > 1f) accent else Palette.LimeTrack,
                        topLeft = Offset(cx - barW / 2f, (h - botPad) - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }

            GraphStyle.GRADIENT_COLUMNS -> {
                val barSlot = w / points.size
                val barW = (barSlot * 0.62f).coerceIn(12.dp.toPx(), 34.dp.toPx())
                points.forEachIndexed { idx, pt ->
                    val cx = barSlot * idx + barSlot / 2f
                    val animatedPct = effectivePercent(pt, idx)
                    val barH = (chartH * (animatedPct / 100f)).coerceAtLeast(3.dp.toPx())
                    val topY = (h - botPad) - barH
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.92f), accent.copy(alpha = 0.14f)),
                            startY = topY,
                            endY = h - botPad
                        ),
                        topLeft = Offset(cx - barW / 2f, topY),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                    // Crisp peak highlight bar
                    drawRoundRect(
                        color = if (pt.hasData || animatedPct > 1f) Color.White.copy(alpha = 0.85f) else Palette.LimeTrack,
                        topLeft = Offset(cx - barW / 2f, topY),
                        size = Size(barW, 3.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
            }

            GraphStyle.WAVE_PULSE -> {
                val midY = topPad + chartH / 2f
                val maxAmp = chartH * 0.46f
                val count = (points.size * 3).coerceAtLeast(18)
                val slotW = w / count
                val barW = (slotW * 0.56f).coerceIn(3.dp.toPx(), 8.dp.toPx())
                // Center axis hairline
                drawLine(
                    color = Color.White.copy(alpha = 0.12f),
                    start = Offset(0f, midY),
                    end = Offset(w, midY),
                    strokeWidth = 1.dp.toPx()
                )
                for (i in 0 until count) {
                    val srcIdx = ((i.toFloat() / count) * points.size).toInt().coerceIn(0, points.lastIndex)
                    val pct = effectivePercent(points[srcIdx], srcIdx) / 100f
                    val waveMod = 0.55f + 0.45f * kotlin.math.abs(sin(i * 0.85 + zeroWaveAmount * 2.2).toFloat())
                    val halfH = (maxAmp * pct * waveMod).coerceAtLeast(2.dp.toPx())
                    val cx = i * slotW + slotW / 2f
                    drawRoundRect(
                        color = if (pct > 0.01f) accent.copy(alpha = 0.55f + 0.45f * waveMod) else Palette.LimeTrack,
                        topLeft = Offset(cx - barW / 2f, midY - halfH),
                        size = Size(barW, halfH * 2f),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }

            GraphStyle.STEP_AREA -> {
                if (coords.size > 1) {
                    val fillPath = Path().apply {
                        moveTo(coords.first().x, h - botPad)
                        lineTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            lineTo(coords[i].x, coords[i - 1].y)
                            lineTo(coords[i].x, coords[i].y)
                        }
                        lineTo(coords.last().x, h - botPad)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.34f), Color.Transparent),
                            startY = topPad,
                            endY = h
                        )
                    )
                    val strokePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            lineTo(coords[i].x, coords[i - 1].y)
                            lineTo(coords[i].x, coords[i].y)
                        }
                    }
                    drawPath(path = strokePath, color = accent, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))
                }
            }

            GraphStyle.DOT_STEMS -> {
                coords.forEachIndexed { idx, pt ->
                    val active = points[idx].hasData || effectivePercent(points[idx], idx) > 1f
                    drawLine(
                        color = if (active) accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.1f),
                        start = Offset(pt.x, h - botPad),
                        end = pt,
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = if (active) accent else Palette.LimeTrack,
                        radius = if (active) 7.dp.toPx() else 4.dp.toPx(),
                        center = pt
                    )
                    if (active) {
                        drawCircle(color = Palette.SurfaceDark, radius = 3.dp.toPx(), center = pt)
                    }
                }
            }

            else -> {
                // SMOOTH_LINE
                if (coords.size > 1) {
                    val fillPath = Path().apply {
                        moveTo(coords.first().x, h - botPad)
                        lineTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            val prev = coords[i - 1]
                            val curr = coords[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                        lineTo(coords.last().x, h - botPad)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.36f), Color.Transparent),
                            startY = topPad,
                            endY = h
                        )
                    )
                    val strokePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            val prev = coords[i - 1]
                            val curr = coords[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    drawPath(path = strokePath, color = accent, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                }
                coords.forEachIndexed { idx, pt ->
                    val active = points[idx].hasData || effectivePercent(points[idx], idx) > 1f
                    drawCircle(
                        color = if (active) accent else Palette.LimeTrack,
                        radius = if (active) 5.dp.toPx() else 3.5.dp.toPx(),
                        center = pt
                    )
                    if (active) {
                        drawCircle(color = Palette.SurfaceDark, radius = 2.2.dp.toPx(), center = pt)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    badgeBg: Color,
    badgeTint: Color,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.bounceClick(scaleDown = 0.96f) { onClick() },
        shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
        color = Palette.SurfaceWhite,
        border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(badgeBg, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = badgeTint, modifier = Modifier.size(18.dp))
            }
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = Palette.TextPrimary)
            Column {
                Text(text = title, style = MaterialTheme.typography.labelLarge, color = Palette.TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
            }
        }
    }
}

private fun formatFocusMinutes(totalMinutes: Int): String {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
