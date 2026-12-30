package com.example.taskpulse.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskpulse.ui.theme.AccentPresets
import com.example.taskpulse.ui.theme.Palette
import com.example.taskpulse.ui.theme.TaskFontStyle
import com.example.taskpulse.ui.theme.onAccentColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StylePickerSheet(
    currentStyle: TaskFontStyle,
    currentAccentArgb: Long,
    onSelectFont: (TaskFontStyle) -> Unit,
    onSelectAccent: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentColor = Color(currentAccentArgb.toInt())

    val initialHue = remember(currentAccentArgb) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(currentAccentArgb.toInt(), hsv)
        hsv[0]
    }
    var hue by remember { mutableFloatStateOf(initialHue) }

    val rainbowBrush = remember {
        Brush.horizontalGradient(
            listOf(
                Color.hsv(0f, 0.85f, 0.95f),
                Color.hsv(60f, 0.85f, 0.95f),
                Color.hsv(120f, 0.85f, 0.95f),
                Color.hsv(180f, 0.85f, 0.95f),
                Color.hsv(240f, 0.85f, 0.95f),
                Color.hsv(300f, 0.85f, 0.95f),
                Color.hsv(360f, 0.85f, 0.95f)
            )
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Palette.SurfaceDark,
        contentColor = Palette.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Appearance & Font",
                style = MaterialTheme.typography.titleLarge,
                color = Palette.TextPrimary
            )
            Text(
                text = "Background stays matte black • Syncs with widget",
                style = MaterialTheme.typography.bodySmall,
                color = Palette.TextSecondary
            )

            // Accent Color Swatches + Live Rainbow Hue Picker
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Palette.SurfaceElevated,
                border = BorderStroke(1.dp, Palette.BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Accent Color (Graph & Progress)",
                            style = MaterialTheme.typography.labelLarge,
                            color = Palette.TextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = currentColor.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = String.format("#%06X", (0xFFFFFF and currentColor.toArgb())),
                                style = MaterialTheme.typography.labelSmall,
                                color = currentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // 2 rows of 4 crisp swatches
                    val rows = AccentPresets.swatches.chunked(4)
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { (name, argb) ->
                                val swatchColor = Color(argb.toInt())
                                val selected = currentAccentArgb == argb
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(swatchColor)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) Color.White else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            val hsv = FloatArray(3)
                                            android.graphics.Color.colorToHSV(argb.toInt(), hsv)
                                            hue = hsv[0]
                                            onSelectAccent(argb)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = name,
                                            tint = swatchColor.onAccentColor(),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Custom HSV Hue Rainbow Slider
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Custom Color Slider",
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextSecondary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(rainbowBrush)
                            )
                            Slider(
                                value = hue,
                                onValueChange = { newHue ->
                                    hue = newHue
                                    val customInt = android.graphics.Color.HSVToColor(floatArrayOf(newHue, 0.85f, 0.92f))
                                    onSelectAccent(customInt.toLong() and 0xFFFFFFFFL)
                                },
                                valueRange = 0f..360f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = Color.Transparent,
                                    inactiveTrackColor = Color.Transparent
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Font Style",
                style = MaterialTheme.typography.labelLarge,
                color = Palette.TextPrimary
            )

            TaskFontStyle.entries.forEach { option ->
                val selected = option == currentStyle
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) Palette.Ink else Palette.SurfaceElevated,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) Palette.Ink else Palette.BorderHairline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectFont(option) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.displayName,
                                fontFamily = option.composeFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = if (selected) Palette.OnWhitePill else Palette.TextPrimary
                            )
                            Text(
                                text = "${option.subtitle}  •  \"${option.sample}\"",
                                fontFamily = option.composeFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (selected) Palette.OnWhitePill.copy(alpha = 0.7f) else Palette.TextSecondary
                            )
                        }
                        if (selected) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = Palette.OnWhitePill
                            )
                        }
                    }
                }
            }
        }
    }
}
