package com.example.taskpulse.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import com.example.taskpulse.data.LayoutPreset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.taskpulse.R

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_extrabold, FontWeight.ExtraBold)
)

val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk_regular, FontWeight.Normal),
    Font(R.font.space_grotesk_regular, FontWeight.Medium),
    Font(R.font.space_grotesk_semibold, FontWeight.SemiBold),
    Font(R.font.space_grotesk_bold, FontWeight.Bold),
    Font(R.font.space_grotesk_bold, FontWeight.ExtraBold)
)

val Audiowide = FontFamily(Font(R.font.audiowide, FontWeight.Normal))
val Electrolize = FontFamily(Font(R.font.electrolize, FontWeight.Normal))
val Michroma = FontFamily(Font(R.font.michroma, FontWeight.Normal))
val Orbitron = FontFamily(
    Font(R.font.orbitron_medium, FontWeight.Normal),
    Font(R.font.orbitron_medium, FontWeight.Medium),
    Font(R.font.orbitron_bold, FontWeight.SemiBold),
    Font(R.font.orbitron_bold, FontWeight.Bold),
    Font(R.font.orbitron_extrabold, FontWeight.ExtraBold)
)
val Oxanium = FontFamily(
    Font(R.font.oxanium_regular, FontWeight.Normal),
    Font(R.font.oxanium_regular, FontWeight.Medium),
    Font(R.font.oxanium_semibold, FontWeight.SemiBold),
    Font(R.font.oxanium_bold, FontWeight.Bold),
    Font(R.font.oxanium_bold, FontWeight.ExtraBold)
)
val ChakraPetch = FontFamily(
    Font(R.font.chakra_petch_semibold, FontWeight.Normal),
    Font(R.font.chakra_petch_semibold, FontWeight.SemiBold),
    Font(R.font.chakra_petch_bold, FontWeight.Bold),
    Font(R.font.chakra_petch_bold, FontWeight.ExtraBold)
)
val Syncopate = FontFamily(Font(R.font.syncopate_bold, FontWeight.Bold))
val Rajdhani = FontFamily(
    Font(R.font.rajdhani_semibold, FontWeight.Normal),
    Font(R.font.rajdhani_semibold, FontWeight.SemiBold),
    Font(R.font.rajdhani_bold, FontWeight.Bold),
    Font(R.font.rajdhani_bold, FontWeight.ExtraBold)
)
val RussoOne = FontFamily(Font(R.font.russo_one, FontWeight.Normal))
val Goldman = FontFamily(Font(R.font.goldman_bold, FontWeight.Bold))
val BlackOpsOne = FontFamily(Font(R.font.black_ops_one, FontWeight.Normal))
val Sarpanch = FontFamily(Font(R.font.sarpanch_bold, FontWeight.Bold))
val Bungee = FontFamily(Font(R.font.bungee, FontWeight.Normal))
val Syne = FontFamily(Font(R.font.syne_bold, FontWeight.Bold))

enum class TaskFontStyle(
    val displayName: String,
    val subtitle: String,
    val sample: String,
    val composeFamily: FontFamily
) {
    MODERN_SANS(
        displayName = "Plus Jakarta Sans",
        subtitle = "Clean geometric sans",
        sample = "Let's Make Today Productive",
        composeFamily = PlusJakartaSans
    ),
    SPACE_GROTESK(
        displayName = "Space Grotesk",
        subtitle = "Sharp modern display",
        sample = "Let's Make Today Productive",
        composeFamily = SpaceGrotesk
    ),
    AUDIOWIDE(
        displayName = "Audiowide",
        subtitle = "Equilibrium sci-fi rounded",
        sample = "EQUILIBRIUM",
        composeFamily = Audiowide
    ),
    ELECTROLIZE(
        displayName = "Electrolize",
        subtitle = "Divergent futuristic clean",
        sample = "divergent",
        composeFamily = Electrolize
    ),
    ORBITRON(
        displayName = "Orbitron",
        subtitle = "Nebula / T-012 cyber display",
        sample = "NEBULA 012",
        composeFamily = Orbitron
    ),
    MICHROMA(
        displayName = "Michroma",
        subtitle = "Wide minimal sci-fi",
        sample = "HORIZON",
        composeFamily = Michroma
    ),
    CHAKRA_PETCH(
        displayName = "Chakra Petch",
        subtitle = "Angular blocky tech (Netron)",
        sample = "NETRON",
        composeFamily = ChakraPetch
    ),
    OXANIUM(
        displayName = "Oxanium",
        subtitle = "Modular square cyber",
        sample = "OXANIUM",
        composeFamily = Oxanium
    ),
    SYNCOPATE(
        displayName = "Syncopate",
        subtitle = "Ultra-wide futuristic caps",
        sample = "SPACE",
        composeFamily = Syncopate
    ),
    RAJDHANI(
        displayName = "Rajdhani",
        subtitle = "Crisp condensed HUD tech",
        sample = "TASKPULSE",
        composeFamily = Rajdhani
    ),
    RUSSO_ONE(
        displayName = "Russo One",
        subtitle = "Chunky geometric display (Mano Santo)",
        sample = "MANO SANTO",
        composeFamily = RussoOne
    ),
    GOLDMAN(
        displayName = "Goldman",
        subtitle = "Sharp futuristic angular (Twenty Twelve)",
        sample = "TWENTY TWELVE",
        composeFamily = Goldman
    ),
    SYNE(
        displayName = "Syne",
        subtitle = "Wide bold editorial (Philip Mullen)",
        sample = "PHILIP MULLEN",
        composeFamily = Syne
    ),
    BLACK_OPS_ONE(
        displayName = "Black Ops One",
        subtitle = "Bold stencil street (Blackest Heart)",
        sample = "BLACK MAGIC",
        composeFamily = BlackOpsOne
    ),
    SARPANCH(
        displayName = "Sarpanch",
        subtitle = "Angular cyber sharp (Fresh Stitches)",
        sample = "SPLIT WORLD",
        composeFamily = Sarpanch
    ),
    BUNGEE(
        displayName = "Bungee",
        subtitle = "Heavy block urban display",
        sample = "NEVA CARED",
        composeFamily = Bungee
    ),
    SYSTEM_DEFAULT(
        displayName = "System Default",
        subtitle = "Phone native typeface",
        sample = "Let's Make Today Productive",
        composeFamily = FontFamily.Default
    );

    companion object {
        fun fromName(name: String?): TaskFontStyle =
            entries.firstOrNull { it.name == name } ?: MODERN_SANS
    }
}

/**
 * Curated accent presets shown in the Appearance Color Picker.
 * Background stays pure matte black (#0A0A0C); only the accent color changes.
 */
object AccentPresets {
    const val DEFAULT_EMERALD: Long = 0xFF10B981L

    val swatches: List<Pair<String, Long>> = listOf(
        "Emerald" to 0xFF10B981L,
        "Blue" to 0xFF3B82F6L,
        "Indigo" to 0xFF6366F1L,
        "Violet" to 0xFFA855F7L,
        "Rose" to 0xFFF43F5EL,
        "Amber" to 0xFFF59E0BL,
        "Cyan" to 0xFF06B6D4L,
        "White" to 0xFFF4F4F5L
    )
}

/** Reactive app-wide accent color provided at theme root (replaces fixed green everywhere). */
val LocalAccentColor = compositionLocalOf { Color(AccentPresets.DEFAULT_EMERALD) }

/** High-contrast text color (dark ink on bright accents, white on deep accents). */
fun Color.onAccentColor(): Color = if (luminance() > 0.45f) Color(0xFF0A0A0C) else Color(0xFFFFFFFF)

/** Subtle dark-tinted chip background derived from any custom accent color. */
fun Color.accentSoftBg(): Color = copy(alpha = 0.16f)

/**
 * Reactive palette updated instantaneously when the user picks any of the
 * 8 Layout Presets extracted from their uploaded design images.
 * Keeping mutableStateOf properties lets every existing screen recolor live!
 */
object Palette {
    var isDark: Boolean = true
    var BgBlack: Color = Color(0xFF08080A)
    var SurfaceDark: Color = Color(0xFF141418)
    var SurfaceElevated: Color = Color(0xFF1E1E24)
    var BorderHairline: Color = Color(0xFF282830)

    var BackdropBrush: Brush = Brush.verticalGradient(
        colors = listOf(Color(0xFF0C0C10), Color(0xFF08080A))
    )
    var HeroBrush: Brush = Brush.linearGradient(
        colors = listOf(Color(0xFF18181E), Color(0xFF111115))
    )

    var SurfaceWhite: Color = SurfaceDark
    var SurfaceSoft: Color = SurfaceElevated
    var CardBorder: Color = BorderHairline

    var Ink: Color = Color(0xFFF4F4F5)
    var InkElevated: Color = SurfaceElevated

    var TextPrimary: Color = Color(0xFFF4F4F5)
    var TextSecondary: Color = Color(0xFFA1A1AA)
    var TextMuted: Color = Color(0xFF71717A)
    var TextOnDark: Color = Color(0xFFF4F4F5)
    var TextMutedOnDark: Color = Color(0xFFA1A1AA)
    var OnWhitePill: Color = Color(0xFF0A0A0C)
    var NavBg: Color = Color(0xFF141418)
    var HeroText: Color = Color(0xFFF4F4F5)

    var LimeTrack: Color = Color(0xFF282830)

    // Unique card geometry & visual signature per theme preset!
    var cardRadiusDp: Float = 16f
    var cardBorderDp: Float = 1f
    var heroRadiusDp: Float = 24f
    var chipRadiusDp: Float = 14f
    var squareCheckboxes: Boolean = false
    var accentLeftStripe: Boolean = false
    var useAccentCardBorder: Boolean = false

    // Priority pills (auto-adapted for light & dark themes for crisp readability)
    var LowBg = Color(0xFF0F2922)
    var LowStroke = Color(0xFF10B981)
    var LowText = Color(0xFF6EE7B7)

    var MediumBg = Color(0xFF2A2010)
    var MediumStroke = Color(0xFFF59E0B)
    var MediumText = Color(0xFFFCD34D)

    var HighBg = Color(0xFF2D1419)
    var HighStroke = Color(0xFFF43F5E)
    var HighText = Color(0xFFFDA4AF)

    fun applyPreset(preset: LayoutPreset) {
        isDark = preset.isDark
        BgBlack = Color(preset.bgHex)
        SurfaceDark = Color(preset.surfaceHex)
        SurfaceElevated = Color(preset.elevatedHex)
        BorderHairline = Color(preset.borderHex)
        SurfaceWhite = SurfaceDark
        SurfaceSoft = SurfaceElevated
        CardBorder = BorderHairline
        TextPrimary = Color(preset.textPrimaryHex)
        TextSecondary = Color(preset.textSecondaryHex)
        TextMuted = Color(preset.textMutedHex)
        TextOnDark = TextPrimary
        TextMutedOnDark = TextSecondary
        Ink = if (preset.isDark) Color(0xFFF4F4F5) else Color(0xFF111215)
        OnWhitePill = if (preset.isDark) Color(0xFF0A0A0C) else Color(0xFFFFFFFF)
        InkElevated = SurfaceElevated
        NavBg = Color(preset.navBgHex)
        HeroText = Color(preset.heroTextHex)
        LimeTrack = if (preset.isDark) Color(0xFF2C2C34) else Color(0xFFE0E3E9)
        BackdropBrush = Brush.verticalGradient(colors = listOf(BgBlack, BgBlack))
        HeroBrush = Brush.linearGradient(
            colors = listOf(Color(preset.heroStartHex), Color(preset.heroEndHex))
        )

        if (preset.isDark) {
            LowBg = Color(0xFF0F2922); LowStroke = Color(0xFF10B981); LowText = Color(0xFF6EE7B7)
            MediumBg = Color(0xFF2A2010); MediumStroke = Color(0xFFF59E0B); MediumText = Color(0xFFFCD34D)
            HighBg = Color(0xFF2D1419); HighStroke = Color(0xFFF43F5E); HighText = Color(0xFFFDA4AF)
        } else {
            LowBg = Color(0xFFDCFCE7); LowStroke = Color(0xFF059669); LowText = Color(0xFF065F46)
            MediumBg = Color(0xFFFEF3C7); MediumStroke = Color(0xFFD97706); MediumText = Color(0xFF92400E)
            HighBg = Color(0xFFFFE4E6); HighStroke = Color(0xFFE11D48); HighText = Color(0xFF9F1239)
        }

        // Bind genuinely unique card geometry & signature look to each theme!
        when (preset) {
            LayoutPreset.OBSIDIAN_MINIMAL -> {
                cardRadiusDp = 14f; cardBorderDp = 1f; heroRadiusDp = 22f; chipRadiusDp = 10f
                squareCheckboxes = true; accentLeftStripe = false; useAccentCardBorder = false
            }
            LayoutPreset.STREAK_ORANGE -> {
                cardRadiusDp = 18f; cardBorderDp = 1f; heroRadiusDp = 24f; chipRadiusDp = 16f
                squareCheckboxes = false; accentLeftStripe = true; useAccentCardBorder = false
            }
            LayoutPreset.PEACH_DARK -> {
                cardRadiusDp = 28f; cardBorderDp = 0f; heroRadiusDp = 32f; chipRadiusDp = 20f
                squareCheckboxes = false; accentLeftStripe = false; useAccentCardBorder = false
            }
            LayoutPreset.SOLAR_GOLD -> {
                cardRadiusDp = 8f; cardBorderDp = 1.5f; heroRadiusDp = 12f; chipRadiusDp = 6f
                squareCheckboxes = true; accentLeftStripe = true; useAccentCardBorder = true
            }
            LayoutPreset.ESPRESSO_BENTO -> {
                cardRadiusDp = 24f; cardBorderDp = 1.5f; heroRadiusDp = 28f; chipRadiusDp = 18f
                squareCheckboxes = false; accentLeftStripe = false; useAccentCardBorder = false
            }
            LayoutPreset.TRANTOR_MINT -> {
                cardRadiusDp = 16f; cardBorderDp = 1f; heroRadiusDp = 20f; chipRadiusDp = 12f
                squareCheckboxes = false; accentLeftStripe = false; useAccentCardBorder = false
            }
            LayoutPreset.PURE_LIGHT -> {
                cardRadiusDp = 12f; cardBorderDp = 1f; heroRadiusDp = 18f; chipRadiusDp = 8f
                squareCheckboxes = true; accentLeftStripe = false; useAccentCardBorder = false
            }
            LayoutPreset.NOJA_STUDIO -> {
                cardRadiusDp = 20f; cardBorderDp = 2f; heroRadiusDp = 26f; chipRadiusDp = 14f
                squareCheckboxes = false; accentLeftStripe = false; useAccentCardBorder = true
            }
        }
    }
}

fun buildBoldTypography(style: TaskFontStyle): Typography {
    val family = style.composeFamily
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = family, fontWeight = FontWeight.ExtraBold),
        displayMedium = base.displayMedium.copy(fontFamily = family, fontWeight = FontWeight.ExtraBold),
        displaySmall = base.displaySmall.copy(fontFamily = family, fontWeight = FontWeight.Bold),
        headlineLarge = base.headlineLarge.copy(fontFamily = family, fontWeight = FontWeight.ExtraBold),
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineSmall = base.headlineSmall.copy(fontFamily = family, fontWeight = FontWeight.Bold),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            letterSpacing = (-0.3).sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 21.sp
        ),
        titleSmall = base.titleSmall.copy(fontFamily = family, fontWeight = FontWeight.Bold),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 21.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 19.sp
        ),
        bodySmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 17.sp
        ),
        labelMedium = base.labelMedium.copy(fontFamily = family, fontWeight = FontWeight.Bold),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.2.sp
        )
    )
}

@Composable
fun TaskPulseTheme(
    fontStyle: TaskFontStyle = TaskFontStyle.MODERN_SANS,
    accentColor: Color = Color(AccentPresets.DEFAULT_EMERALD),
    layoutPreset: LayoutPreset = LayoutPreset.OBSIDIAN_MINIMAL,
    content: @Composable () -> Unit
) {
    Palette.applyPreset(layoutPreset)
    val typography = remember(fontStyle) { buildBoldTypography(fontStyle) }
    val colorScheme = remember(layoutPreset, accentColor) {
        if (layoutPreset.isDark) {
            androidx.compose.material3.darkColorScheme(
                primary = Palette.Ink,
                onPrimary = Palette.OnWhitePill,
                primaryContainer = accentColor.accentSoftBg(),
                onPrimaryContainer = accentColor,
                secondary = accentColor,
                onSecondary = accentColor.onAccentColor(),
                background = Palette.BgBlack,
                onBackground = Palette.TextPrimary,
                surface = Palette.SurfaceDark,
                onSurface = Palette.TextPrimary,
                surfaceVariant = Palette.SurfaceElevated,
                onSurfaceVariant = Palette.TextSecondary,
                outline = Palette.BorderHairline,
                error = Palette.HighText,
                errorContainer = Palette.HighBg
            )
        } else {
            lightColorScheme(
                primary = Palette.Ink,
                onPrimary = Palette.OnWhitePill,
                primaryContainer = accentColor.accentSoftBg(),
                onPrimaryContainer = accentColor,
                secondary = accentColor,
                onSecondary = accentColor.onAccentColor(),
                background = Palette.BgBlack,
                onBackground = Palette.TextPrimary,
                surface = Palette.SurfaceDark,
                onSurface = Palette.TextPrimary,
                surfaceVariant = Palette.SurfaceElevated,
                onSurfaceVariant = Palette.TextSecondary,
                outline = Palette.BorderHairline,
                error = Palette.HighText,
                errorContainer = Palette.HighBg
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides typography.bodyLarge.copy(fontFamily = fontStyle.composeFamily),
            LocalAccentColor provides accentColor,
            content = content
        )
    }
}
