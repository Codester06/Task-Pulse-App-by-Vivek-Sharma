package com.example.taskpulse.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.taskpulse.data.AppLogoStyle

/**
 * Crisp geometric organic metaball logo marks inspired by the user's PXDX sketch grid.
 * Renders cleanly at any size with zero rasterization or lag.
 */
@Composable
fun MetaballLogo(
    style: AppLogoStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val u = minOf(w, h) / 100f

        fun drawBridge(a: Offset, b: Offset, r: Float, neck: Float = 0.56f) {
            drawCircle(color, r, a)
            drawCircle(color, r, b)
            val dx = b.x - a.x
            val dy = b.y - a.y
            val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
            val nx = -dy / len
            val ny = dx / len
            val mx = (a.x + b.x) / 2f
            val my = (a.y + b.y) / 2f
            val p = Path().apply {
                moveTo(a.x + nx * r * 0.85f, a.y + ny * r * 0.85f)
                quadraticTo(mx + nx * r * neck, my + ny * r * neck, b.x + nx * r * 0.85f, b.y + ny * r * 0.85f)
                lineTo(b.x - nx * r * 0.85f, b.y - ny * r * 0.85f)
                quadraticTo(mx - nx * r * neck, my - ny * r * neck, a.x - nx * r * 0.85f, a.y - ny * r * 0.85f)
                close()
            }
            drawPath(p, color)
        }

        when (style) {
            // (91) Quad Pulse: horizontal metaball bar + top & bottom satellite dots
            AppLogoStyle.QUAD_91 -> {
                drawBridge(Offset(cx - 21f * u, cy), Offset(cx + 21f * u, cy), 14f * u, 0.42f)
                drawCircle(color, 10.5f * u, Offset(cx, cy - 28f * u))
                drawCircle(color, 10.5f * u, Offset(cx, cy + 28f * u))
            }

            // (12) Dual Bridge: two stacked peanut bridges
            AppLogoStyle.DUAL_12 -> {
                drawBridge(Offset(cx - 20f * u, cy - 17f * u), Offset(cx + 20f * u, cy - 17f * u), 13.5f * u, 0.40f)
                drawBridge(Offset(cx - 20f * u, cy + 17f * u), Offset(cx + 20f * u, cy + 17f * u), 13.5f * u, 0.40f)
            }

            // (2) Y-Triad: organic three-node triangle hub
            AppLogoStyle.TRIAD_2 -> {
                val topL = Offset(cx - 24f * u, cy - 20f * u)
                val topR = Offset(cx + 24f * u, cy - 20f * u)
                val bot = Offset(cx, cy + 22f * u)
                drawBridge(topL, bot, 13f * u, 0.35f)
                drawBridge(topR, bot, 13f * u, 0.35f)
                drawCircle(color, 14f * u, topL)
                drawCircle(color, 14f * u, topR)
            }

            // (78) Link Dot: horizontal bridge + floating dot right
            AppLogoStyle.CHAIN_78 -> {
                drawBridge(Offset(cx - 28f * u, cy), Offset(cx + 4f * u, cy), 13.5f * u, 0.36f)
                drawCircle(color, 14f * u, Offset(cx + 30f * u, cy))
            }

            // (142) Infinity Link: single bold peanut mark
            AppLogoStyle.INFINITY_142 -> {
                drawBridge(Offset(cx - 22f * u, cy), Offset(cx + 22f * u, cy), 18f * u, 0.40f)
            }

            // (76) Curve Node: L-shaped organic connected trio
            AppLogoStyle.CORNER_76 -> {
                val top = Offset(cx + 18f * u, cy - 24f * u)
                val mid = Offset(cx + 18f * u, cy + 18f * u)
                val left = Offset(cx - 22f * u, cy + 18f * u)
                drawBridge(top, mid, 14f * u, 0.36f)
                drawBridge(left, mid, 14f * u, 0.36f)
            }
        }
    }
}
