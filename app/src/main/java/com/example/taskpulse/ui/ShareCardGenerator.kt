package com.example.taskpulse.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.taskpulse.R
import com.example.taskpulse.data.TaskRepository
import com.example.taskpulse.ui.theme.TaskFontStyle
import java.io.File
import java.io.FileOutputStream

object ShareCardGenerator {

    fun shareAnalyticsCard(
        context: Context,
        title: String,
        heroValue: String,
        subtitle: String,
        labels: List<String>,
        values: List<Float>, // normalized 0f..1f
        accentArgb: Int
    ) {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val repo = TaskRepository.get(context)
        val settings = repo.getSettings()
        val preset = settings.layoutPreset
        val bgColorInt = preset.bgHex.toInt()
        val cardColorInt = preset.surfaceHex.toInt()
        val borderColorInt = preset.borderHex.toInt()
        val textPrimaryInt = preset.textPrimaryHex.toInt()
        val textSecondaryInt = preset.textSecondaryHex.toInt()
        val textMutedInt = preset.textMutedHex.toInt()

        // 1. Theme-matched background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColorInt }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Subtle ambient accent glow behind card top
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h * 0.45f,
                intArrayOf((accentArgb and 0x00FFFFFF) or 0x26000000, bgColorInt and 0x00FFFFFF),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), glowPaint)

        // 2. Theme-matched rounded showcase card
        val cardRect = RectF(64f, 120f, w - 64f, h - 160f)
        val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardColorInt }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = borderColorInt
        }
        canvas.drawRoundRect(cardRect, 56f, 56f, cardBg)
        canvas.drawRoundRect(cardRect, 56f, 56f, cardStroke)

        val appFontStyle = repo.getFontStyle()
        val fontResId = when (appFontStyle) {
            TaskFontStyle.MODERN_SANS -> R.font.plus_jakarta_bold
            TaskFontStyle.SPACE_GROTESK -> R.font.space_grotesk_bold
            TaskFontStyle.AUDIOWIDE -> R.font.audiowide
            TaskFontStyle.ELECTROLIZE -> R.font.electrolize
            TaskFontStyle.ORBITRON -> R.font.orbitron_bold
            TaskFontStyle.MICHROMA -> R.font.michroma
            TaskFontStyle.CHAKRA_PETCH -> R.font.chakra_petch_bold
            TaskFontStyle.OXANIUM -> R.font.oxanium_bold
            TaskFontStyle.SYNCOPATE -> R.font.syncopate_bold
            TaskFontStyle.RAJDHANI -> R.font.rajdhani_bold
            TaskFontStyle.RUSSO_ONE -> R.font.russo_one
            TaskFontStyle.GOLDMAN -> R.font.goldman_bold
            TaskFontStyle.SYNE -> R.font.syne_bold
            TaskFontStyle.BLACK_OPS_ONE -> R.font.black_ops_one
            TaskFontStyle.SARPANCH -> R.font.sarpanch_bold
            TaskFontStyle.BUNGEE -> R.font.bungee
            TaskFontStyle.SYSTEM_DEFAULT -> 0
        }
        val activeTypeface: Typeface = if (fontResId != 0) {
            runCatching { ResourcesCompat.getFont(context, fontResId) }.getOrNull() ?: Typeface.DEFAULT_BOLD
        } else {
            Typeface.DEFAULT_BOLD
        }
        val regularTypeface: Typeface = if (fontResId != 0) {
            activeTypeface
        } else {
            Typeface.DEFAULT
        }

        // 3. Eyebrow + Title + Hero Value + Subtitle
        val eyebrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 26f
            typeface = activeTypeface
            letterSpacing = 0.12f
        }
        canvas.drawText("ANALYTICS SNAPSHOT", 124f, 224f, eyebrowPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimaryInt
            textSize = 50f
            typeface = activeTypeface
        }
        canvas.drawText(title, 124f, 298f, titlePaint)

        val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 104f
            typeface = activeTypeface
        }
        canvas.drawText(heroValue, 124f, 434f, heroPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondaryInt
            textSize = 30f
            typeface = regularTypeface
        }
        canvas.drawText(subtitle, 124f, 492f, subPaint)

        // 4. Crisp Zigzag Graph area
        val chartLeft = 128f
        val chartRight = w - 128f
        val chartTop = 580f
        val chartBottom = 1040f
        val chartH = chartBottom - chartTop
        val chartW = chartRight - chartLeft

        // Hairline horizontal guide lines
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColorInt
            strokeWidth = 2f
        }
        for (i in 0..3) {
            val gy = chartTop + (chartH / 3f) * i
            canvas.drawLine(chartLeft, gy, chartRight, gy, gridPaint)
        }

        val safeVals = if (values.isEmpty()) listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f) else values
        val n = safeVals.size
        val pts = safeVals.mapIndexed { i, v ->
            val x = if (n <= 1) chartLeft + chartW / 2f else chartLeft + (chartW * i / (n - 1))
            val y = chartBottom - chartH * v.coerceIn(0f, 1f) * 0.90f
            x to y
        }

        val linePath = Path().apply {
            moveTo(pts.first().first, pts.first().second)
            for (i in 1 until pts.size) {
                lineTo(pts[i].first, pts[i].second)
            }
        }
        val fillPath = Path(linePath).apply {
            lineTo(pts.last().first, chartBottom)
            lineTo(pts.first().first, chartBottom)
            close()
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, chartTop, 0f, chartBottom,
                intArrayOf((accentArgb and 0x00FFFFFF) or 0x55000000, 0x00111218),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(fillPath, fillPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            style = Paint.Style.STROKE
            strokeWidth = 8f
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawPath(linePath, linePaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentArgb }
        val peakDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textPrimaryInt }
        pts.forEachIndexed { idx, (x, y) ->
            val isLast = idx == pts.lastIndex
            canvas.drawCircle(x, y, if (isLast) 13f else 8f, if (isLast) peakDotPaint else dotPaint)
        }

        // X-axis labels
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMutedInt
            textSize = 24f
            typeface = regularTypeface
            textAlign = Paint.Align.CENTER
        }
        labels.take(pts.size).forEachIndexed { idx, lbl ->
            canvas.drawText(lbl, pts[idx].first, chartBottom + 54f, lblPaint)
        }

        // 5. Bottom Watermark Bar
        // Left: Quad Pulse (91) metaball emblem + "TaskPulse"
        val logoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentArgb }
        val lx = 136f
        val ly = h - 92f
        val u = 0.62f
        canvas.drawCircle(lx - 21f * u, ly, 14f * u, logoPaint)
        canvas.drawCircle(lx + 21f * u, ly, 14f * u, logoPaint)
        canvas.drawRect(lx - 18f * u, ly - 8f * u, lx + 18f * u, ly + 8f * u, logoPaint)
        canvas.drawCircle(lx, ly - 28f * u, 10.5f * u, logoPaint)
        canvas.drawCircle(lx, ly + 28f * u, 10.5f * u, logoPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimaryInt
            textSize = 34f
            typeface = activeTypeface
        }
        canvas.drawText("TaskPulse", lx + 44f, ly + 12f, brandPaint)

        // Center: "Designed & Created by" above bold "Vivek Sharma"
        val centerLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMutedInt
            textSize = 19f
            typeface = regularTypeface
            textAlign = Paint.Align.CENTER
        }
        val centerCreatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimaryInt
            textSize = 26f
            typeface = activeTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Designed & Created by", w / 2f, ly - 4f, centerLabelPaint)
        canvas.drawText("Vivek Sharma", w / 2f, ly + 28f, centerCreatorPaint)

        // Right: Flex Name (bold) + Actual User Name (small underneath)
        val realName = settings.userName.trim()
        val flexName = settings.flexName.trim()

        if (flexName.isNotBlank()) {
            val flexPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimaryInt
                textSize = 28f
                typeface = activeTypeface
                textAlign = Paint.Align.RIGHT
            }
            val subNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondaryInt
                textSize = 20f
                typeface = regularTypeface
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(flexName, w - 92f, ly - 2f, flexPaint)
            if (realName.isNotBlank()) {
                canvas.drawText(realName, w - 92f, ly + 28f, subNamePaint)
            }
        } else if (realName.isNotBlank()) {
            val creditPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondaryInt
                textSize = 24f
                typeface = regularTypeface
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(realName, w - 92f, ly + 10f, creditPaint)
        }

        // 6. Save PNG & launch Android Share Sheet (Insta Stories, WhatsApp, etc.)
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val outFile = File(dir, "taskpulse_share.png")
        FileOutputStream(outFile).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bmp.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$title — $heroValue • TaskPulse")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Analytics Card"))
    }

    /**
     * Master 1080×1920 comprehensive Story Card combining Completion, Screen Time,
     * Work Log (with seconds), Library reading progress, and mini bar charts!
     */
    fun shareAllAnalyticsCard(
        context: Context,
        rangeLabel: String,
        avgPct: Int,
        bestPct: Int,
        screenTimeText: String,
        screenTimePeakText: String = "—",
        workLogTodayText: String,
        workLogSessions: Int,
        workLogTopTopic: String = "—",
        libraryBooks: Int,
        libraryPct: Int,
        libraryPagesText: String,
        miniBars: List<Float>,
        screenBars: List<Float> = emptyList(),
        workBars: List<Float> = emptyList(),
        accentArgb: Int
    ) {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val repo = TaskRepository.get(context)
        val settings = repo.getSettings()
        val preset = settings.layoutPreset
        val bgInt = preset.bgHex.toInt()
        val cardInt = preset.surfaceHex.toInt()
        val borderInt = preset.borderHex.toInt()
        val textPri = preset.textPrimaryHex.toInt()
        val textSec = preset.textSecondaryHex.toInt()
        val textMuted = preset.textMutedHex.toInt()

        val fontResId = when (repo.getFontStyle()) {
            TaskFontStyle.MODERN_SANS -> R.font.plus_jakarta_bold
            TaskFontStyle.SPACE_GROTESK -> R.font.space_grotesk_bold
            TaskFontStyle.AUDIOWIDE -> R.font.audiowide
            TaskFontStyle.ELECTROLIZE -> R.font.electrolize
            TaskFontStyle.ORBITRON -> R.font.orbitron_bold
            TaskFontStyle.MICHROMA -> R.font.michroma
            TaskFontStyle.CHAKRA_PETCH -> R.font.chakra_petch_bold
            TaskFontStyle.OXANIUM -> R.font.oxanium_bold
            TaskFontStyle.SYNCOPATE -> R.font.syncopate_bold
            TaskFontStyle.RAJDHANI -> R.font.rajdhani_bold
            TaskFontStyle.RUSSO_ONE -> R.font.russo_one
            TaskFontStyle.GOLDMAN -> R.font.goldman_bold
            TaskFontStyle.SYNE -> R.font.syne_bold
            TaskFontStyle.BLACK_OPS_ONE -> R.font.black_ops_one
            TaskFontStyle.SARPANCH -> R.font.sarpanch_bold
            TaskFontStyle.BUNGEE -> R.font.bungee
            TaskFontStyle.SYSTEM_DEFAULT -> 0
        }
        val tf = if (fontResId != 0) runCatching { ResourcesCompat.getFont(context, fontResId) }.getOrNull() ?: Typeface.DEFAULT_BOLD else Typeface.DEFAULT_BOLD

        canvas.drawColor(bgInt)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w.toFloat(), h * 0.35f, intArrayOf((accentArgb and 0x00FFFFFF) or 0x28000000, bgInt and 0x00FFFFFF), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), glowPaint)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardInt }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = borderInt }
        val eyebrow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentArgb; textSize = 24f; typeface = tf; letterSpacing = 0.14f }
        val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textPri; textSize = 58f; typeface = tf }
        val kpiVal = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentArgb; textSize = 56f; typeface = tf }
        val kpiLbl = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textSec; textSize = 24f; typeface = tf }

        canvas.drawText("COMPLETE ANALYTICS • $rangeLabel", 68f, 130f, eyebrow)
        canvas.drawText("Performance Hub", 68f, 200f, titleP)

        fun drawTile(rect: RectF, label: String, value: String, sub: String) {
            canvas.drawRoundRect(rect, 34f, 34f, cardPaint)
            canvas.drawRoundRect(rect, 34f, 34f, strokePaint)
            canvas.drawText(label, rect.left + 32f, rect.top + 54f, kpiLbl)
            canvas.drawText(value, rect.left + 32f, rect.top + 128f, kpiVal)
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textMuted; textSize = 21f; typeface = tf }
            canvas.drawText(sub, rect.left + 32f, rect.top + 170f, sp)
        }

        // 3×2 Comprehensive KPI Grid
        drawTile(RectF(64f, 250f, 522f, 456f), "Completion Avg", "$avgPct%", "Best Peak $bestPct%")
        drawTile(RectF(558f, 250f, 1016f, 456f), "Screen Time", screenTimeText, "Peak $screenTimePeakText")
        drawTile(RectF(64f, 482f, 522f, 688f), "Work Log Today", workLogTodayText, "$workLogSessions sessions")
        drawTile(RectF(558f, 482f, 1016f, 688f), "Library Reading", "$libraryPct%", "$libraryBooks books • $libraryPagesText")
        drawTile(RectF(64f, 714f, 522f, 920f), "Best Peak", "$bestPct%", "Highest period rate")
        drawTile(RectF(558f, 714f, 1016f, 920f), "Top Focus", workLogTopTopic.take(12), "Most logged activity")

        fun drawMiniBarCard(rect: RectF, heading: String, data: List<Float>) {
            canvas.drawRoundRect(rect, 36f, 36f, cardPaint)
            canvas.drawRoundRect(rect, 36f, 36f, strokePaint)
            canvas.drawText(heading, rect.left + 32f, rect.top + 54f, eyebrow)
            val safe = if (data.isEmpty()) listOf(0.15f, 0.4f, 0.3f, 0.7f, 0.5f, 0.85f, 0.6f) else data.takeLast(7)
            val areaL = rect.left + 36f
            val areaR = rect.right - 36f
            val barW = ((areaR - areaL) / safe.size) * 0.56f
            val step = (areaR - areaL) / safe.size.coerceAtLeast(1)
            val base = rect.bottom - 38f
            val maxH = (rect.height() - 126f).coerceAtLeast(60f)
            val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentArgb }
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = borderInt }
            safe.forEachIndexed { i, v ->
                val cx = areaL + step * i + (step - barW) / 2f
                canvas.drawRoundRect(RectF(cx, base - maxH, cx + barW, base), 14f, 14f, tp)
                val bh = maxH * v.coerceIn(0.06f, 1f)
                canvas.drawRoundRect(RectF(cx, base - bh, cx + barW, base), 14f, 14f, bp)
            }
        }

        // Side-by-side Completion & Screen Time mini graphs
        drawMiniBarCard(RectF(64f, 956f, 522f, 1300f), "COMPLETION 7D", miniBars)
        drawMiniBarCard(RectF(558f, 956f, 1016f, 1300f), "SCREEN TIME 7D", screenBars)
        // Full-width Work Log mini graph
        drawMiniBarCard(RectF(64f, 1330f, 1016f, 1640f), "WORK LOG MOMENTUM • 7 DAYS", workBars)

        // Unified bottom watermark
        val ly = h - 130f
        val lx = 110f
        val u = 0.62f
        val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentArgb }
        canvas.drawCircle(lx - 21f * u, ly, 14f * u, lp)
        canvas.drawCircle(lx + 21f * u, ly, 14f * u, lp)
        canvas.drawRect(lx - 18f * u, ly - 8f * u, lx + 18f * u, ly + 8f * u, lp)
        canvas.drawCircle(lx, ly - 28f * u, 10.5f * u, lp)
        canvas.drawCircle(lx, ly + 28f * u, 10.5f * u, lp)
        canvas.drawText("TaskPulse", lx + 44f, ly + 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textPri; textSize = 34f; typeface = tf })

        canvas.drawText("Designed & Created by", w / 2f, ly - 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textMuted; textSize = 20f; typeface = tf; textAlign = Paint.Align.CENTER })
        canvas.drawText("Vivek Sharma", w / 2f, ly + 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textPri; textSize = 28f; typeface = tf; textAlign = Paint.Align.CENTER })

        val flexName = settings.flexName.trim()
        val realName = settings.userName.trim()
        if (flexName.isNotBlank()) {
            canvas.drawText(flexName, w - 80f, ly - 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textPri; textSize = 28f; typeface = tf; textAlign = Paint.Align.RIGHT })
            if (realName.isNotBlank()) canvas.drawText(realName, w - 80f, ly + 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textSec; textSize = 20f; typeface = tf; textAlign = Paint.Align.RIGHT })
        } else if (realName.isNotBlank()) {
            canvas.drawText(realName, w - 80f, ly + 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textSec; textSize = 24f; typeface = tf; textAlign = Paint.Align.RIGHT })
        }

        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val outFile = File(dir, "taskpulse_all_analytics.png")
        FileOutputStream(outFile).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "My TaskPulse Analytics — $avgPct% avg • $workLogTodayText logged • $libraryPct% reading")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share All Analytics"))
    }
}
