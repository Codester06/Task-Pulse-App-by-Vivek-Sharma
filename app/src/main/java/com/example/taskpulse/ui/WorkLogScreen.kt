package com.example.taskpulse.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskpulse.data.ActiveWorkSession
import com.example.taskpulse.data.HomeLayoutStyle
import com.example.taskpulse.data.WorkLogAnalytics
import com.example.taskpulse.data.WorkSessionEntry
import com.example.taskpulse.ui.theme.LocalAccentColor
import com.example.taskpulse.ui.theme.Palette
import com.example.taskpulse.ui.theme.accentSoftBg
import com.example.taskpulse.ui.theme.onAccentColor
import kotlinx.coroutines.delay

@Composable
fun WorkLogTabContent(
    activeSession: ActiveWorkSession?,
    sessions: List<WorkSessionEntry>,
    layoutStyle: HomeLayoutStyle = HomeLayoutStyle.CLASSIC_HERO,
    isActive: Boolean = true,
    visitKey: Int = 0,
    onLogOn: (title: String, category: String) -> Unit,
    onLogOff: () -> Unit,
    onDeleteSession: (String) -> Unit
) {
    val accent = LocalAccentColor.current
    var titleInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Work") }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Live 1-second stopwatch tick ONLY while logged on
    LaunchedEffect(activeSession?.startedAtMillis) {
        if (activeSession == null) {
            nowMillis = System.currentTimeMillis()
            return@LaunchedEffect
        }
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    // One-time zigzag sweep animation on page entry
    val sweepRise = remember { Animatable(0f) }
    val sweepSettle = remember { Animatable(0f) }
    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect
        sweepRise.snapTo(0f)
        sweepSettle.snapTo(0f)
        sweepRise.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        delay(45L)
        sweepSettle.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }

    val rise = sweepRise.value
    val settle = sweepSettle.value

    val todayMillis = WorkLogAnalytics.todayTotalMillis(sessions, activeSession, nowMillis)
    val allTimeMillis = sessions.sumOf { it.durationMillis } +
        (activeSession?.let { (nowMillis - it.startedAtMillis).coerceAtLeast(0L) } ?: 0L)
    val days7 = WorkLogAnalytics.last7Days(sessions, activeSession, nowMillis)
    val topTopics = WorkLogAnalytics.topTopics(sessions, activeSession, nowMillis)
    val topTopicLabel = topTopics.firstOrNull()?.title ?: "—"

    val maxDayMin = days7.maxOfOrNull { it.minutes }?.coerceAtLeast(15) ?: 30
    val zigzagPeaks = floatArrayOf(0.28f, 0.94f, 0.38f, 1.00f, 0.24f, 0.88f, 0.45f)
    val dayFractions = days7.mapIndexed { i, pt ->
        val raw = (pt.minutes.toFloat() / maxDayMin.toFloat()).coerceIn(0f, 1f)
        val peak = zigzagPeaks[i % zigzagPeaks.size]
        (if (settle <= 0f) peak * rise else peak + (raw - peak) * settle).coerceIn(0f, 1f)
    }

    val isLive = activeSession != null
    val defaultModeForLayout = when (layoutStyle) {
        HomeLayoutStyle.CLASSIC_HERO -> 0      // Breeze
        HomeLayoutStyle.BENTO_GRID -> 1        // Glow
        HomeLayoutStyle.COMPACT_CHECKLIST -> 2 // Tide
        HomeLayoutStyle.SPOTLIGHT_FOCUS -> 3   // Drift
        HomeLayoutStyle.TIMELINE_BOARD -> 4    // Calm
    }
    var dotMode by remember(layoutStyle) { mutableStateOf(defaultModeForLayout) }
    val modeNames = listOf("Breeze", "Glow", "Tide", "Drift", "Calm")

    val effectColors = remember(accent) {
        listOf(
            "Theme" to accent,
            "Ice" to Color(0xFF60A5FA),
            "Violet" to Color(0xFFA78BFA),
            "Mint" to Color(0xFF34D399),
            "Amber" to Color(0xFFFBBF24),
            "Rose" to Color(0xFFFB7185),
            "Moon" to Color(0xFFE4E4E7)
        )
    }
    var selectedColorIdx by remember { mutableStateOf(0) }
    val targetFxColor = effectColors.getOrElse(selectedColorIdx) { effectColors.first() }.second
    val fxColor by animateColorAsState(
        targetValue = targetFxColor,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "wl_fx_color"
    )

    // Pre-allocated bucket lists (6 GPU drawPoints calls across full-screen micro-dot field — locked 60 FPS!)
    val buckets = remember { Array(6) { ArrayList<Offset>(900) } }

    val infinite = rememberInfiniteTransition(label = "wl_smooth_field")
    val livePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wl_live_phase"
    )
    // Dots stay completely STILL when idle, and breathe smoothly only when logged ON
    val slowPhase = if (isLive) livePhase else 0f

    Box(modifier = Modifier.fillMaxSize()) {
        // ONE SEAMLESS FULL-PAGE 3,400 MICRO-DOT FIELD (50 × 68 = 3,400)
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (b in 0..5) buckets[b].clear()

            val cols = 50
            val rows = 68
            val stepX = size.width / (cols - 1).coerceAtLeast(1)
            val stepY = size.height / (rows - 1).coerceAtLeast(1)
            val cx = (cols - 1) / 2f
            val cy = rows * 0.28f // centered softly near the timer / hero region
            val maxDist = kotlin.math.hypot(cx, rows * 0.65f).coerceAtLeast(1f)
            val p = slowPhase

            for (r in 0 until rows) {
                val py = r * stepY
                val dy = r - cy
                val ny = r.toFloat() / (rows - 1).coerceAtLeast(1)
                for (c in 0 until cols) {
                    val px = c * stepX
                    val dx = c - cx
                    val nx = c.toFloat() / (cols - 1).coerceAtLeast(1)
                    val dist = kotlin.math.hypot(dx, dy) / maxDist

                    val intensity: Float = if (!isLive) {
                        // Crisp, clearly visible static micro-dot grid (still until you tap Log On!)
                        val softVignette = (1f - dist * 0.48f).coerceIn(0.28f, 1f)
                        (0.18f + 0.14f * softVignette)
                    } else {
                        when (dotMode) {
                            // 0: Breeze — velvety slow radial breathing sheen across the whole page
                            0 -> {
                                val breath = (kotlin.math.sin((p - dist * 2.1f).toDouble()).toFloat() + 1f) * 0.5f
                                val smooth = breath * breath * (3f - 2f * breath)
                                val falloff = (1.08f - dist * 0.58f).coerceIn(0.15f, 1f)
                                0.08f + 0.86f * smooth * falloff
                            }
                            // 1: Glow — soft luminous halo gently expanding and fading around the timer
                            1 -> {
                                val pulseR = 0.18f + 0.52f * ((kotlin.math.sin(p.toDouble()).toFloat() + 1f) * 0.5f)
                                val ring = kotlin.math.exp(-(((dist - pulseR) * 3.1f) * ((dist - pulseR) * 3.1f)).toDouble()).toFloat()
                                val core = kotlin.math.exp(-(dist * dist * 4.5f).toDouble()).toFloat() * 0.65f
                                0.08f + (ring * 0.76f + core)
                            }
                            // 2: Tide — slow glassy horizontal shimmer gliding peacefully like moonlight
                            2 -> {
                                val t = (kotlin.math.sin((p + ny * 3.2f).toDouble()).toFloat() + 1f) * 0.5f
                                val horiz = (kotlin.math.sin((p * 0.5f + nx * 2.2f).toDouble()).toFloat() + 1f) * 0.5f
                                val blended = t * 0.68f + horiz * 0.32f
                                0.08f + 0.84f * blended * blended
                            }
                            // 3: Drift — satin diagonal light gradient sliding seamlessly corner-to-corner
                            3 -> {
                                val d = (kotlin.math.sin((p + nx * 2.4f + ny * 2.0f).toDouble()).toFloat() + 1f) * 0.5f
                                val satin = d * d * (3f - 2f * d)
                                0.08f + 0.82f * satin
                            }
                            // 4: Calm — ultra-minimal stillness with a soft breathing glow core
                            else -> {
                                val core = kotlin.math.exp(-(dist * dist * 5.2f).toDouble()).toFloat()
                                val breathe = 0.45f + 0.55f * ((kotlin.math.sin(p.toDouble()).toFloat() + 1f) * 0.5f)
                                0.06f + 0.78f * core * breathe
                            }
                        }.coerceIn(0f, 1f)
                    }

                    val bIdx = (intensity * 5.99f).toInt().coerceIn(0, 5)
                    buckets[bIdx].add(Offset(px, py))
                }
            }

            // Soft, refined, uniform-looking micro-dot palette (3,648 crisp micro-dots!)
            val alphas = floatArrayOf(0.08f, 0.16f, 0.28f, 0.44f, 0.64f, 0.86f)
            val sizesDp = floatArrayOf(1.1f, 1.45f, 1.8f, 2.2f, 2.65f, 3.1f)
            for (b in 0..5) {
                val pts = buckets[b]
                if (pts.isNotEmpty()) {
                    drawPoints(
                        points = pts,
                        pointMode = PointMode.Points,
                        color = fxColor.copy(alpha = alphas[b]),
                        strokeWidth = sizesDp[b].dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Seamless full-page scrollable content floating directly over the dot field
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "wl_control_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Clean translucent header integrated right into the unified page
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Work Log",
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 35.sp),
                                color = Palette.TextOnDark
                            )
                            Text(
                                text = if (isLive) "Session active • ${activeSession?.category}" else "Calm focus timer • offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isLive) fxColor else Palette.TextMutedOnDark
                            )
                        }
                        if (isLive) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = fxColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, fxColor.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                    color = fxColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Flashy Flare S-Rank: Live 4h Focus Target Telemetry Deck
                    if (layoutStyle == HomeLayoutStyle.TIMELINE_BOARD) {
                        val goalMillis = 4 * 3_600_000L
                        val goalFrac = (todayMillis.toFloat() / goalMillis.toFloat()).coerceIn(0f, 1f)
                        val goalPct = (goalFrac * 100f).toInt()
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Palette.SurfaceDark.copy(alpha = 0.86f),
                            border = BorderStroke(1.5.dp, fxColor.copy(alpha = 0.48f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "S-RANK FOCUS TARGET • 4H GOAL",
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                        color = fxColor
                                    )
                                    Text(
                                        text = "$goalPct%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Palette.TextPrimary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Palette.SurfaceElevated)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(goalFrac)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(fxColor)
                                    )
                                }
                            }
                        }
                    }

                    if (activeSession != null) {
                        val elapsed = (nowMillis - activeSession.startedAtMillis).coerceAtLeast(0L)

                        // Frosted glass center timer floating seamlessly inside the unified dot page
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = WorkSessionEntry.formatDuration(elapsed),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 54.sp,
                                    lineHeight = 58.sp
                                ),
                                color = Palette.TextPrimary
                            )
                            Text(
                                text = activeSession.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = fxColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Smooth mode selector pills
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            modeNames.forEachIndexed { idx, name ->
                                val selected = dotMode == idx
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) fxColor else Palette.SurfaceDark.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, if (selected) fxColor else Palette.BorderHairline.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .bounceClick { dotMode = idx }
                                ) {
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) fxColor.onAccentColor() else Palette.TextSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        // Effect color swatches row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            effectColors.forEachIndexed { idx, (label, col) ->
                                val selected = selectedColorIdx == idx
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (selected) col.copy(alpha = 0.22f) else Palette.SurfaceDark.copy(alpha = 0.6f),
                                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) col else Palette.BorderHairline.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .bounceClick { selectedColorIdx = idx }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(col)
                                        )
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = if (selected) Palette.TextPrimary else Palette.TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { onLogOff() },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Palette.HighBg.copy(alpha = 0.90f),
                                contentColor = Palette.HighText
                            ),
                            border = BorderStroke(1.dp, Palette.HighStroke.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Log Off & Save Session", style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(Palette.heroRadiusDp.dp),
                            color = Palette.SurfaceDark.copy(alpha = 0.80f),
                            border = BorderStroke(Palette.cardBorderDp.dp.coerceAtLeast(1.dp), Palette.BorderHairline.copy(alpha = 0.85f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = titleInput,
                                    onValueChange = { titleInput = it },
                                    label = { Text("What are you working on?") },
                                    placeholder = { Text("e.g. Coding App, Math Study, Gym") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = accent,
                                        unfocusedBorderColor = Palette.BorderHairline,
                                        focusedTextColor = Palette.TextPrimary,
                                        unfocusedTextColor = Palette.TextPrimary,
                                        cursorColor = accent
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    WorkSessionEntry.CATEGORIES.forEach { cat ->
                                        val selected = cat == selectedCategory
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (selected) accent else Palette.SurfaceElevated,
                                            border = BorderStroke(1.dp, if (selected) accent else Palette.BorderHairline),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .bounceClick { selectedCategory = cat }
                                        ) {
                                            Text(
                                                text = cat,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) accent.onAccentColor() else Palette.TextSecondary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        onLogOn(titleInput.ifBlank { selectedCategory }, selectedCategory)
                                        titleInput = ""
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accent,
                                        contentColor = accent.onAccentColor()
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                ) {
                                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Log On & Start Timer", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                }
            }

        // 2x2 KPI Summary
        item(key = "wl_kpis_1") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WorkLogKpiTile("Today", WorkSessionEntry.formatHoursMinutes(todayMillis), "Logged today", accent, Modifier.weight(1f))
                WorkLogKpiTile("Sessions", "${sessions.size + if (activeSession != null) 1 else 0}", "Total entries", accent, Modifier.weight(1f))
            }
        }
        item(key = "wl_kpis_2") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WorkLogKpiTile("All Time", WorkSessionEntry.formatHoursMinutes(allTimeMillis), "Cumulative work", accent, Modifier.weight(1f))
                WorkLogKpiTile("Top Focus", topTopicLabel, "Most time spent", accent, Modifier.weight(1f))
            }
        }

        // 7-Day Work Log Zigzag Graph
        item(key = "wl_chart_7d") {
            Surface(
                shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                color = Palette.SurfaceDark,
                border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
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
                        Column {
                            Text("Work Time • 7 Days", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                            Text("Daily logged session trend", style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
                        }
                        val shareCtx = LocalContext.current
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${days7.sumOf { it.minutes }}m",
                                style = MaterialTheme.typography.labelLarge,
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
                                        val maxM = days7.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
                                        ShareCardGenerator.shareAnalyticsCard(
                                            context = shareCtx,
                                            title = "Work Log • 7 Days",
                                            heroValue = WorkSessionEntry.formatHoursMinutes(days7.sumOf { it.minutes * 60_000L }),
                                            subtitle = "${sessions.size} logged sessions • Top: $topTopicLabel",
                                            labels = days7.map { it.label },
                                            values = days7.map { (it.minutes.toFloat() / maxM).coerceIn(0f, 1f) },
                                            accentArgb = fxColor.toArgb()
                                        )
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share", tint = fxColor, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .padding(horizontal = 4.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val pad = 8.dp.toPx()
                        val ch = h - pad * 2f
                        val stepX = if (dayFractions.size > 1) w / (dayFractions.size - 1) else w / 2f
                        val pts = dayFractions.mapIndexed { i, f -> Offset(i * stepX, pad + ch * (1f - f)) }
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
                            val stroke = Path().apply {
                                moveTo(pts.first().x, pts.first().y)
                                for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                            }
                            drawPath(stroke, accent, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
                        }
                        pts.forEachIndexed { idx, p ->
                            drawCircle(
                                color = if (idx == pts.lastIndex) Color.White else accent,
                                radius = if (idx == pts.lastIndex) 5.dp.toPx() else 3.5.dp.toPx(),
                                center = p
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        days7.forEachIndexed { idx, pt ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${pt.minutes}m",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                    color = if (idx == days7.lastIndex) accent else Palette.TextMuted
                                )
                                Text(pt.label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = Palette.TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // Per-Topic Breakdown Bars ("what I am working for, how much")
        if (topTopics.isNotEmpty()) {
            item(key = "wl_topics") {
                val maxTopicMs = topTopics.maxOfOrNull { it.totalMillis }?.coerceAtLeast(1L) ?: 1L
                Surface(
                    shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                    color = Palette.SurfaceDark,
                    border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Time by Activity", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                        topTopics.forEachIndexed { idx, topic ->
                            val raw = (topic.totalMillis.toFloat() / maxTopicMs.toFloat()).coerceIn(0.05f, 1f)
                            val peak = zigzagPeaks[idx % zigzagPeaks.size]
                            val frac = (if (settle <= 0f) peak * rise else peak + (raw - peak) * settle).coerceIn(0.03f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${topic.title} (${topic.sessionCount}x)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Palette.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = WorkSessionEntry.formatHoursMinutes(topic.totalMillis),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accent
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Palette.SurfaceElevated)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac)
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(accent)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Session History List
        item(key = "wl_history_title") {
            Text(
                text = "Recent Sessions",
                style = MaterialTheme.typography.titleMedium,
                color = Palette.TextOnDark,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp)
            )
        }

        if (sessions.isEmpty()) {
            item(key = "wl_empty") {
                Surface(
                    shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                    color = Palette.SurfaceDark,
                    border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                        Text("No Sessions Logged Yet", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                        Text(
                            "Enter a title above and tap Log On to start tracking your work.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextSecondary
                        )
                    }
                }
            }
        } else {
            items(sessions, key = { it.id }) { entry ->
                Surface(
                    shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                    color = Palette.SurfaceDark,
                    border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Palette.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(shape = RoundedCornerShape(6.dp), color = accent.accentSoftBg()) {
                                    Text(
                                        text = entry.category,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${entry.formattedDateShort()}  •  ${entry.formattedTimeRange()}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = Palette.TextSecondary
                            )
                        }
                        Text(
                            text = WorkSessionEntry.formatHoursMinutes(entry.durationMillis),
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .bounceClick { onDeleteSession(entry.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = Palette.TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun WorkLogKpiTile(
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
        color = Palette.SurfaceDark,
        border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Palette.TextMuted)
        }
    }
}
