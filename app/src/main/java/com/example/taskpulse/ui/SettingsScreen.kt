package com.example.taskpulse.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.taskpulse.data.AppLogoStyle
import com.example.taskpulse.data.AppSettings
import com.example.taskpulse.data.GraphStyle
import com.example.taskpulse.data.HomeLayoutStyle
import com.example.taskpulse.data.LayoutDensity
import com.example.taskpulse.data.LayoutPreset
import com.example.taskpulse.data.NavBarStyle
import com.example.taskpulse.data.NavIconPack
import com.example.taskpulse.data.NavLabelMode
import com.example.taskpulse.data.WidgetStyle
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.widget.Toast
import com.example.taskpulse.reminder.ReminderReceiver
import com.example.taskpulse.reminder.ReminderScheduler
import androidx.compose.ui.platform.LocalContext
import com.example.taskpulse.widget.TaskWidgetReceiver
import com.example.taskpulse.ui.theme.AccentPresets
import com.example.taskpulse.ui.theme.LocalAccentColor
import com.example.taskpulse.ui.theme.Palette
import com.example.taskpulse.ui.theme.TaskFontStyle
import com.example.taskpulse.ui.theme.accentSoftBg
import com.example.taskpulse.ui.theme.onAccentColor

private enum class SettingsPage(val title: String, val subtitle: String) {
    MENU("Settings", "Customize every part of TaskPulse"),
    PROFILE("Profile", "Your name & flex handle for sharing"),
    APP_LAYOUT("App Layout", "5 completely different screen structures"),
    APP_LOGO("App Logo", "6 minimalist metaball emblems"),
    THEMES("Theme Colors", "8 color palettes extracted from your layouts"),
    COLORS("Accent Color", "Swatches & custom Hue slider"),
    FONTS("Font Style", "17 offline bundled fonts applied app-wide"),
    NAVIGATION("Navigation", "Choose which tabs appear in the bar"),
    LAYOUT("Density & Graphs", "Card detail level & 8 modern chart styles"),
    WIDGETS("Widget Styles", "8 modern home screen widget layouts"),
    REMINDERS("Daily Reminders", "Periodic alerts & custom alarm ringtone"),
    BACKUP("Backup & Restore", "Save or restore a local JSON file"),
    ABOUT("About", "Creator & app information")
}

@Composable
fun SettingsDialog(
    settings: AppSettings,
    currentStyle: TaskFontStyle,
    currentAccentArgb: Long,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onSelectFont: (TaskFontStyle) -> Unit,
    onSelectAccent: (Long) -> Unit,
    onExportBackup: () -> String,
    onImportBackup: (String) -> Boolean,
    onClearAllData: () -> Unit,
    onDismiss: () -> Unit
) {
    // Hold uncommitted draft state locally — nothing applies to the real app until you tap "Save & Back"!
    val initialSavedSettings = settings
    val initialSavedStyle = currentStyle
    val initialSavedAccent = currentAccentArgb
    var draftSettings by remember(settings) { mutableStateOf(settings) }
    var draftStyle by remember(currentStyle) { mutableStateOf(currentStyle) }
    var draftAccentArgb by remember(currentAccentArgb) { mutableStateOf(currentAccentArgb) }
    val commitSettings = onUpdateSettings
    val commitFont = onSelectFont
    val commitAccent = onSelectAccent
    run {
        val settings = draftSettings
        val currentStyle = draftStyle
        val currentAccentArgb = draftAccentArgb
        val onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit = { transform ->
            draftSettings = transform(draftSettings)
        }
        val onSelectFont: (TaskFontStyle) -> Unit = { draftStyle = it }
        val onSelectAccent: (Long) -> Unit = { draftAccentArgb = it }

    val accent = Color(draftAccentArgb.toInt())
    var currentPage by remember { mutableStateOf(SettingsPage.MENU) }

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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Palette.BgBlack)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
            ) {
                // Top Bar with smart Back action (sub-page -> MENU -> dismiss)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Palette.SurfaceDark,
                        border = BorderStroke(1.dp, Palette.BorderHairline),
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .bounceClick {
                                if (currentPage == SettingsPage.MENU) {
                                    onDismiss()
                                } else {
                                    // Top-left Back arrow discards uncommitted draft changes
                                    draftSettings = initialSavedSettings
                                    draftStyle = initialSavedStyle
                                    draftAccentArgb = initialSavedAccent
                                    currentPage = SettingsPage.MENU
                                }
                            }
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentPage.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Palette.TextPrimary
                        )
                        Text(
                            text = currentPage.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextSecondary
                        )
                    }
                }

                // Animated sub-page transitions
                AnimatedContent(
                    targetState = currentPage,
                    transitionSpec = {
                        val forward = targetState != SettingsPage.MENU
                        (fadeIn(tween(180)) + slideInHorizontally(tween(220)) { if (forward) it / 5 else -it / 5 }) togetherWith
                            (fadeOut(tween(140)) + slideOutHorizontally(tween(180)) { if (forward) -it / 5 else it / 5 })
                    },
                    modifier = Modifier.weight(1f),
                    label = "settings_subpage"
                ) { page ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (page) {
                            SettingsPage.MENU -> {
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.Person,
                                    title = "Profile",
                                    value = listOfNotNull(
                                        settings.userName.takeIf { it.isNotBlank() },
                                        settings.flexName.takeIf { it.isNotBlank() }
                                    ).joinToString(" • ").ifBlank { "Set your name & flex handle" },
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.PROFILE }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.ViewAgenda,
                                    title = "App Layout",
                                    value = "${settings.homeLayoutStyle.label} • 5 real layouts",
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.APP_LAYOUT }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.AutoAwesome,
                                    title = "App Logo",
                                    value = "${settings.appLogoStyle.label} (${settings.appLogoStyle.code}) • 6 emblems",
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.APP_LOGO }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.DashboardCustomize,
                                    title = "Theme Colors",
                                    value = "${settings.layoutPreset.label} • 8 color themes",
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.THEMES }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.Palette,
                                    title = "Accent Color",
                                    value = String.format("#%06X • presets & slider", 0xFFFFFF and accent.toArgb()),
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.COLORS }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.TextFields,
                                    title = "Font Style",
                                    value = "${currentStyle.displayName} • ${TaskFontStyle.entries.size} fonts",
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.FONTS }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.Navigation,
                                    title = "Navigation",
                                    value = "Visible tabs",
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.NAVIGATION }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.ViewAgenda,
                                    title = "Layout & Graphs",
                                    value = "${settings.layoutDensity.label} • ${settings.graphStyle.label}",
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.LAYOUT }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.Widgets,
                                    title = "Home Screen Widget",
                                    value = "${settings.widgetStyle.label} • ${WidgetStyle.entries.size} styles",
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.WIDGETS }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.NotificationsActive,
                                    title = "Daily Reminders",
                                    value = if (settings.dailyReminderEnabled) {
                                        "Every ${if (settings.dailyReminderIntervalMinutes % 60 == 0) "${settings.dailyReminderIntervalMinutes / 60}h" else "${settings.dailyReminderIntervalMinutes}m"} • custom sound"
                                    } else {
                                        "Paused"
                                    },
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.REMINDERS }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.Backup,
                                    title = "Backup & Restore",
                                    value = "Local JSON export & import",
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.BACKUP }
                                )
                                SettingsCategoryCard(
                                    icon = Icons.Rounded.Person,
                                    title = "About",
                                    value = "Created by Vivek Sharma",
                                    accent = accent,
                                    onClick = { currentPage = SettingsPage.ABOUT }
                                )
                            }

                            SettingsPage.PROFILE -> {
                                var nameDraft by remember(settings.userName) { mutableStateOf(settings.userName) }
                                var flexDraft by remember(settings.flexName) { mutableStateOf(settings.flexName) }

                                Surface(
                                    shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                                    color = Palette.SurfaceDark,
                                    border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "Display & Share Identity",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Palette.TextPrimary
                                        )
                                        Text(
                                            text = "Your name appears beneath the Home greeting. Your flex name appears bold in the bottom-right corner of shared analytics cards with your real name underneath.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Palette.TextSecondary
                                        )
                                        OutlinedTextField(
                                            value = nameDraft,
                                            onValueChange = {
                                                nameDraft = it
                                                onUpdateSettings { s -> s.copy(userName = it) }
                                            },
                                            label = { Text("Your Name") },
                                            placeholder = { Text("e.g. Vivek Sharma") },
                                            singleLine = true,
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
                                        OutlinedTextField(
                                            value = flexDraft,
                                            onValueChange = {
                                                flexDraft = it
                                                onUpdateSettings { s -> s.copy(flexName = it) }
                                            },
                                            label = { Text("Flex Name (for sharing)") },
                                            placeholder = { Text("e.g. @codester06") },
                                            singleLine = true,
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
                                    }
                                }
                            }

                            SettingsPage.APP_LAYOUT -> {
                                Text(
                                    text = "Choose how your Home screen is structured — independent of theme colors.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Palette.TextSecondary
                                )
                                HomeLayoutStyle.entries.forEach { layout ->
                                    SelectableRowCard(
                                        title = layout.label,
                                        subtitle = layout.subtitle,
                                        selected = settings.homeLayoutStyle == layout,
                                        accent = accent,
                                        onClick = { onUpdateSettings { it.copy(homeLayoutStyle = layout) } }
                                    )
                                }
                            }

                            SettingsPage.APP_LOGO -> {
                                Text(
                                    text = "Pick your minimal emblem shown cleanly inside the app header — logo only, no text.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Palette.TextSecondary
                                )
                                AppLogoStyle.entries.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        pair.forEach { logo ->
                                            val selected = settings.appLogoStyle == logo
                                            Surface(
                                                shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                                                color = if (selected) accent.accentSoftBg() else Palette.SurfaceDark,
                                                border = when {
                                                    selected -> BorderStroke(2.dp, accent)
                                                    Palette.cardBorderDp > 0f -> BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline)
                                                    else -> null
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(Palette.cardRadiusDp.dp))
                                                    .bounceClick {
                                                        onUpdateSettings { it.copy(appLogoStyle = logo) }
                                                    }
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 22.dp, horizontal = 12.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    MetaballLogo(
                                                        style = logo,
                                                        color = if (selected) accent else Palette.TextPrimary,
                                                        modifier = Modifier.size(52.dp)
                                                    )
                                                    Text(
                                                        text = logo.label,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = if (selected) accent else Palette.TextPrimary
                                                    )
                                                    Text(
                                                        text = "(${logo.code})",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Palette.TextMuted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsPage.THEMES -> {
                                LayoutPreset.entries.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { preset ->
                                            val selected = settings.layoutPreset == preset
                                            Surface(
                                                shape = RoundedCornerShape(18.dp),
                                                color = Color(preset.bgHex),
                                                border = BorderStroke(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) accent else Color(preset.borderHex)
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .bounceClick {
                                                        onUpdateSettings { it.copy(layoutPreset = preset) }
                                                        onSelectAccent(preset.defaultAccentHex)
                                                    }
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
                                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                            Box(Modifier.size(14.dp).clip(CircleShape).background(Color(preset.heroStartHex)))
                                                            Box(Modifier.size(14.dp).clip(CircleShape).background(Color(preset.defaultAccentHex)))
                                                            Box(Modifier.size(14.dp).clip(CircleShape).background(Color(preset.surfaceHex)))
                                                        }
                                                        if (selected) {
                                                            Icon(
                                                                Icons.Rounded.CheckCircle,
                                                                contentDescription = null,
                                                                tint = Color(preset.defaultAccentHex),
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = preset.label,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = Color(preset.textPrimaryHex)
                                                    )
                                                    Text(
                                                        text = preset.subtitle,
                                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                                        color = Color(preset.textSecondaryHex),
                                                        maxLines = 2
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsPage.COLORS -> {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = Palette.SurfaceDark,
                                    border = BorderStroke(1.dp, Palette.BorderHairline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Current Accent", style = MaterialTheme.typography.labelLarge, color = Palette.TextPrimary)
                                            Surface(shape = RoundedCornerShape(10.dp), color = accent.accentSoftBg()) {
                                                Text(
                                                    text = String.format("#%06X", 0xFFFFFF and accent.toArgb()),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = accent,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        AccentPresets.swatches.chunked(4).forEach { rowItems ->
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
                                                            .height(48.dp)
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(swatchColor)
                                                            .border(
                                                                width = if (selected) 2.dp else 1.dp,
                                                                color = if (selected) Color.White else Color.Transparent,
                                                                shape = RoundedCornerShape(14.dp)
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
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Text("Custom Hue Slider", style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(40.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(12.dp)
                                                    .clip(RoundedCornerShape(6.dp))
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

                            SettingsPage.FONTS -> {
                                // Animated live preview card — switches smoothly in-place with zero restart
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Palette.SurfaceElevated,
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    AnimatedContent(
                                        targetState = currentStyle,
                                        transitionSpec = {
                                            (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.96f)) togetherWith
                                                (fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 1.02f))
                                        },
                                        label = "font_preview_swap"
                                    ) { previewStyle ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "LIVE PREVIEW  •  ${previewStyle.displayName.uppercase()}",
                                                fontFamily = previewStyle.composeFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = accent
                                            )
                                            Text(
                                                text = "Make Today Productive",
                                                fontFamily = previewStyle.composeFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp,
                                                color = Palette.TextPrimary
                                            )
                                            Text(
                                                text = "4 of 5 daily habits completed  •  78%",
                                                fontFamily = previewStyle.composeFamily,
                                                fontSize = 12.sp,
                                                color = Palette.TextSecondary
                                            )
                                        }
                                    }
                                }

                                TaskFontStyle.entries.forEach { option ->
                                    val selected = option == currentStyle
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) accent else Palette.SurfaceDark,
                                        border = BorderStroke(1.dp, if (selected) accent else Palette.BorderHairline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .bounceClick { onSelectFont(option) }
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
                                                    color = if (selected) accent.onAccentColor() else Palette.TextPrimary
                                                )
                                                Text(
                                                    text = "${option.subtitle}  •  ${option.sample}",
                                                    fontFamily = option.composeFamily,
                                                    fontSize = 12.sp,
                                                    color = if (selected) accent.onAccentColor().copy(alpha = 0.78f) else Palette.TextSecondary,
                                                    maxLines = 1
                                                )
                                            }
                                            if (selected) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accent.onAccentColor())
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsPage.NAVIGATION -> {
                                Text("Visible Tabs (Home always pinned)", style = MaterialTheme.typography.labelLarge, color = Palette.TextSecondary)
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Palette.SurfaceDark,
                                    border = BorderStroke(1.dp, Palette.BorderHairline)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TabToggleRow("Daily Compulsory", settings.showDailyTab, accent) { v ->
                                            onUpdateSettings { it.copy(showDailyTab = v) }
                                        }
                                        TabToggleRow("Work Log (Log On / Off)", settings.showWorkLogTab, accent) { v ->
                                            onUpdateSettings { it.copy(showWorkLogTab = v) }
                                        }
                                        TabToggleRow("Library & Notes", settings.showLibraryTab, accent) { v ->
                                            onUpdateSettings { it.copy(showLibraryTab = v) }
                                        }
                                        TabToggleRow("Schedule (Past & Future)", settings.showScheduleTab, accent) { v ->
                                            onUpdateSettings { it.copy(showScheduleTab = v) }
                                        }
                                        TabToggleRow("Stats & Screen Time", settings.showStatsTab, accent) { v ->
                                            onUpdateSettings { it.copy(showStatsTab = v) }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Dashboard Shortcut Grid (choose your tiles)", style = MaterialTheme.typography.labelLarge, color = Palette.TextSecondary)
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Palette.SurfaceDark,
                                    border = BorderStroke(1.dp, Palette.BorderHairline)
                                ) {
                                    val activeKeys = settings.dashboardShortcuts.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
                                    val options = listOf(
                                        "DAILY" to "Daily Compulsory",
                                        "BOOKS" to "Library",
                                        "NOTES" to "Notes",
                                        "SCHEDULE" to "Task Schedule",
                                        "STATS" to "Performance Stats",
                                        "COMPLETION" to "Completion Graph"
                                    )
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        options.forEach { (key, label) ->
                                            TabToggleRow(label, key in activeKeys, accent) { checked ->
                                                val next = activeKeys.toMutableSet().apply {
                                                    if (checked) add(key) else remove(key)
                                                }.joinToString(",")
                                                onUpdateSettings { it.copy(dashboardShortcuts = next) }
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsPage.LAYOUT -> {
                                Text("Card & Info Density", style = MaterialTheme.typography.labelLarge, color = Palette.TextSecondary)
                                LayoutDensity.entries.forEach { density ->
                                    SelectableRowCard(
                                        title = density.label,
                                        subtitle = density.subtitle,
                                        selected = settings.layoutDensity == density,
                                        accent = accent,
                                        onClick = { onUpdateSettings { it.copy(layoutDensity = density) } }
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Default Graph Style", style = MaterialTheme.typography.labelLarge, color = Palette.TextSecondary)
                                GraphStyle.entries.forEach { gStyle ->
                                    SelectableRowCard(
                                        title = gStyle.label,
                                        subtitle = "Preview & switch anytime in Stats tab",
                                        selected = settings.graphStyle == gStyle,
                                        accent = accent,
                                        onClick = { onUpdateSettings { it.copy(graphStyle = gStyle) } }
                                    )
                                }
                            }

                            SettingsPage.WIDGETS -> {
                                val ctx = LocalContext.current
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = accent.accentSoftBg(),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Place on Home Screen",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = Palette.TextPrimary
                                            )
                                            Text(
                                                text = "Tap Add, or long-press Home → Widgets → TaskPulse",
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                                color = Palette.TextSecondary
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                val mgr = AppWidgetManager.getInstance(ctx)
                                                val provider = ComponentName(ctx, TaskWidgetReceiver::class.java)
                                                val requested = runCatching {
                                                    mgr.isRequestPinAppWidgetSupported &&
                                                        mgr.requestPinAppWidget(provider, null, null)
                                                }.getOrDefault(false)
                                                if (!requested) {
                                                    Toast.makeText(
                                                        ctx,
                                                        "Long-press your home screen → Widgets → TaskPulse",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = accent,
                                                contentColor = accent.onAccentColor()
                                            )
                                        ) {
                                            Text("Add", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }

                                WidgetStyle.entries.forEach { wStyle ->
                                    SelectableRowCard(
                                        title = wStyle.label,
                                        subtitle = wStyle.subtitle,
                                        selected = settings.widgetStyle == wStyle,
                                        accent = accent,
                                        onClick = { onUpdateSettings { it.copy(widgetStyle = wStyle) } }
                                    )
                                }
                            }

                            SettingsPage.REMINDERS -> {
                                val ctx = LocalContext.current
                                val currentRingtoneTitle = remember(settings.reminderRingtoneUri) {
                                    if (settings.reminderRingtoneUri.isBlank()) {
                                        "Default notification sound"
                                    } else {
                                        runCatching {
                                            RingtoneManager.getRingtone(ctx, Uri.parse(settings.reminderRingtoneUri))
                                                ?.getTitle(ctx) ?: "Custom sound"
                                        }.getOrDefault("Custom sound")
                                    }
                                }
                                val ringtonePicker = rememberLauncherForActivityResult(
                                    ActivityResultContracts.StartActivityForResult()
                                ) { result ->
                                    @Suppress("DEPRECATION")
                                    val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                                    val uriStr = uri?.toString() ?: ""
                                    onUpdateSettings { it.copy(reminderRingtoneUri = uriStr) }
                                }

                                Surface(
                                    shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                                    color = Palette.SurfaceDark,
                                    border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        TabToggleRow(
                                            label = "Remind incomplete daily tasks",
                                            checked = settings.dailyReminderEnabled,
                                            accent = accent
                                        ) { enabled ->
                                            onUpdateSettings { it.copy(dailyReminderEnabled = enabled) }
                                        }

                                        Text(
                                            text = "Repeat Interval (daily tasks only)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Palette.TextSecondary
                                        )
                                        val intervals = listOf(30 to "30m", 60 to "1h", 120 to "2h", 180 to "3h", 240 to "4h", 360 to "6h")
                                        intervals.chunked(3).forEach { row ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                row.forEach { (mins, lbl) ->
                                                    val selected = settings.dailyReminderIntervalMinutes == mins
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = if (selected) accent else Palette.SurfaceElevated,
                                                        border = BorderStroke(1.dp, if (selected) accent else Palette.BorderHairline),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .bounceClick {
                                                                onUpdateSettings { it.copy(dailyReminderIntervalMinutes = mins) }
                                                            }
                                                    ) {
                                                        Box(modifier = Modifier.padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = lbl,
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = if (selected) accent.onAccentColor() else Palette.TextPrimary
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Text(
                                            text = "Alarm / Notification Ringtone",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Palette.TextSecondary
                                        )
                                        SelectableRowCard(
                                            title = currentRingtoneTitle,
                                            subtitle = "Tap to pick any alarm, chime, or custom sound",
                                            selected = true,
                                            accent = accent,
                                            onClick = {
                                                val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Choose Reminder Sound")
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                                    if (settings.reminderRingtoneUri.isNotBlank()) {
                                                        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(settings.reminderRingtoneUri))
                                                    }
                                                }
                                                ringtonePicker.launch(intent)
                                            }
                                        )

                                        Button(
                                            onClick = {
                                                val testIntent = Intent(ctx, ReminderReceiver::class.java).apply {
                                                    action = ReminderScheduler.ACTION_DAILY_CHECK
                                                }
                                                ctx.sendBroadcast(testIntent)
                                                Toast.makeText(ctx, "Sending test daily alert…", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = accent,
                                                contentColor = accent.onAccentColor()
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                        ) {
                                            Text("Preview Notification & Sound", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }

                            SettingsPage.BACKUP -> {
                                val ctx = LocalContext.current
                                val exportLauncher = rememberLauncherForActivityResult(
                                    ActivityResultContracts.CreateDocument("application/json")
                                ) { uri ->
                                    if (uri == null) return@rememberLauncherForActivityResult
                                    val ok = runCatching {
                                        ctx.contentResolver.openOutputStream(uri)?.use { out ->
                                            out.write(onExportBackup().toByteArray(Charsets.UTF_8))
                                        }
                                        true
                                    }.getOrDefault(false)
                                    Toast.makeText(
                                        ctx,
                                        if (ok) "Backup saved!" else "Could not save backup file",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                val importLauncher = rememberLauncherForActivityResult(
                                    ActivityResultContracts.OpenDocument()
                                ) { uri ->
                                    if (uri == null) return@rememberLauncherForActivityResult
                                    val json = runCatching {
                                        ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                                    }.getOrNull()
                                    val ok = json != null && onImportBackup(json)
                                    Toast.makeText(
                                        ctx,
                                        if (ok) "Data restored successfully!" else "Invalid backup JSON file",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                Surface(
                                    shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                                    color = Palette.SurfaceDark,
                                    border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Keep Your Data Safe",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Palette.TextPrimary
                                        )
                                        Text(
                                            text = "Export all your tasks, daily habits, books, reading logs, performance history, and settings into a single JSON file on your phone. Restore it anytime—even after uninstalling and reinstalling the app.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Palette.TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Button(
                                            onClick = {
                                                val dateStr = java.time.LocalDate.now().toString()
                                                exportLauncher.launch("TaskPulse_Backup_$dateStr.json")
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = accent,
                                                contentColor = accent.onAccentColor()
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.size(8.dp))
                                            Text("Export Backup (.json)", style = MaterialTheme.typography.labelLarge)
                                        }
                                        Button(
                                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Palette.SurfaceElevated,
                                                contentColor = Palette.TextPrimary
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.size(8.dp))
                                            Text("Restore Backup (.json)", style = MaterialTheme.typography.labelLarge)
                                        }
                                        Button(
                                            onClick = {
                                                onClearAllData()
                                                Toast.makeText(ctx, "All old data cleared", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Palette.HighBg,
                                                contentColor = Palette.HighText
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(46.dp)
                                        ) {
                                            Text("Clear Old Data", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }

                            SettingsPage.ABOUT -> {
                                // 1. About This App first
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = Palette.SurfaceDark,
                                    border = BorderStroke(1.dp, Palette.BorderHairline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "About This App",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Palette.TextPrimary
                                        )
                                        Text(
                                            text = "TaskPulse is a native Android productivity app designed to keep your day focused and consistent. It combines auto-resetting daily compulsory tasks, flexible duration and fixed time-slot timers with overtime support, a reading library with online cover search, multi-timeframe performance charts, live screen time tracking, customizable themes, fonts, navigation styles, and 8 interactive home screen widget layouts.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Palette.TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Version 1.0  •  Built with Kotlin, Jetpack Compose & Glance",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent
                                        )
                                    }
                                }

                                // 2. Made by Vivek Sharma + intro right below
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = Palette.SurfaceDark,
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .background(accent.accentSoftBg())
                                                .border(2.dp, accent, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            MetaballLogo(
                                                style = settings.appLogoStyle,
                                                color = accent,
                                                modifier = Modifier.size(40.dp)
                                            )
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Made by Vivek Sharma",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = Palette.TextPrimary
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = accent.accentSoftBg()
                                            ) {
                                                Text(
                                                    text = "Creator & Designer",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = accent,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Hi, I'm Vivek Sharma — the creator of this app. I built it to turn everyday routines, reading goals, and deep focus sessions into a clean, motivating, and fully customizable experience right from your home screen.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Palette.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Save & Back button on sub-pages
                if (currentPage != SettingsPage.MENU) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Palette.BgBlack)
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = {
                                if (currentPage != SettingsPage.ABOUT) {
                                    commitSettings { draftSettings }
                                    commitFont(draftStyle)
                                    commitAccent(draftAccentArgb)
                                }
                                currentPage = SettingsPage.MENU
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = accent.onAccentColor()
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = if (currentPage == SettingsPage.ABOUT) "Back" else "Save & Back",
                                style = MaterialTheme.typography.titleMedium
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
private fun SettingsCategoryCard(
    icon: ImageVector,
    title: String,
    value: String,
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
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(accent.accentSoftBg(), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Palette.TextPrimary
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextSecondary,
                    maxLines = 1
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Palette.TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun SelectableRowCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
        color = if (selected) accent.accentSoftBg() else Palette.SurfaceDark,
        border = when {
            selected -> BorderStroke(1.5.dp, accent)
            Palette.cardBorderDp > 0f -> BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline)
            else -> null
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Palette.cardRadiusDp.dp))
            .bounceClick { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) accent else Palette.TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextSecondary
                )
            }
            if (selected) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accent)
            }
        }
    }
}

@Composable
private fun TabToggleRow(
    label: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Palette.TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = accent.onAccentColor(),
                checkedTrackColor = accent,
                uncheckedThumbColor = Palette.TextSecondary,
                uncheckedTrackColor = Palette.SurfaceElevated
            )
        )
    }
}
