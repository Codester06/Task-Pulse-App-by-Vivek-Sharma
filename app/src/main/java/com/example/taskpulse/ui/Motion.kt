package com.example.taskpulse.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lightweight 60fps tactile ripple + subtle haptic tap.
 * Avoids allocating spring animation state on every row inside LazyColumn.
 */
fun Modifier.bounceClick(
    enabled: Boolean = true,
    scaleDown: Float = 0.96f,
    haptic: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val hapticFeedback = LocalHapticFeedback.current

    this.clickable(
        enabled = enabled,
        interactionSource = interactionSource,
        indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.14f))
    ) {
        if (haptic) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onClick()
    }
}

/**
 * GPU-only page-section entrance animation triggered every time a tab becomes active.
 * Uses graphicsLayer (alpha + translationY + subtle scale) for smooth 60fps without relayout.
 */
@Composable
fun PageEnterMotion(
    isActive: Boolean,
    visitKey: Int = 0,
    delayMs: Int = 0,
    offsetY: Float = 44f,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(if (isActive) 1f else 0f) }
    val translateY = remember { Animatable(if (isActive) 0f else offsetY) }
    val scale = remember { Animatable(if (isActive) 1f else 0.965f) }

    LaunchedEffect(isActive, visitKey) {
        if (isActive) {
            alpha.snapTo(0f)
            translateY.snapTo(offsetY)
            scale.snapTo(0.965f)
            if (delayMs > 0) delay(delayMs.toLong())
            launch {
                alpha.animateTo(1f, animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing))
            }
            launch {
                translateY.animateTo(0f, animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing))
            }
            launch {
                scale.animateTo(1f, animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing))
            }
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = translateY.value
            this.scaleX = scale.value
            this.scaleY = scale.value
        }
    ) {
        content()
    }
}

/**
 * Welcome light-up glow at the top of the screen that pulses smoothly whenever
 * the user switches to any page (Home, Daily, Library, Schedule, or Stats).
 */
@Composable
fun PageWelcomeGlow(
    triggerKey: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val pulse = remember { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        pulse.snapTo(0f)
        pulse.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
        )
    }

    val intensity = sin(pulse.value * PI).toFloat().coerceIn(0f, 1f)
    if (intensity > 0.01f) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(180.dp)
                .graphicsLayer { alpha = intensity * 0.42f }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.65f),
                            accent.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/**
 * Speedometer gauge needle check: sweeps smoothly 0 -> 100% -> actualFraction
 * on first open, tab switch, or manual card tap.
 */
@Composable
fun rememberSpeedometerFraction(
    actualFraction: Float,
    triggerKey: Any?,
    isActive: Boolean = true,
    sweepUpMs: Int = 400,
    settleMs: Int = 520
): Float {
    val safeTarget = actualFraction.coerceIn(0f, 1f)
    val gauge = remember { Animatable(0f) }

    LaunchedEffect(isActive, triggerKey) {
        if (!isActive) return@LaunchedEffect
        gauge.snapTo(0f)
        gauge.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = sweepUpMs, easing = FastOutSlowInEasing)
        )
        delay(45L)
        gauge.animateTo(
            targetValue = safeTarget,
            animationSpec = tween(durationMillis = settleMs, easing = FastOutSlowInEasing)
        )
    }

    // If only the underlying real value changes (e.g. checking off a task), settle smoothly
    LaunchedEffect(safeTarget) {
        if (!isActive) return@LaunchedEffect
        if (gauge.isRunning) return@LaunchedEffect
        gauge.animateTo(
            targetValue = safeTarget,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
        )
    }

    return gauge.value
}
