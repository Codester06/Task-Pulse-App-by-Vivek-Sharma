package com.example.taskpulse.data

enum class NavBarStyle(val label: String, val subtitle: String) {
    FLOATING_PILL("Floating Pill", "Clean capsule with gliding active pill (Default)"),
    CENTER_FAB_NOTCH("Split Action +", "Floating bar with raised center quick-add button"),
    ORBIT_BUBBLES("Orbit Bubbles", "Separate floating circles; active expands into pill"),
    NEON_UNDERGLOW("Neon Beam", "Borderless strip with glowing upward light beam"),
    MAGNETIC_CARD("Pop Badge", "Active icon lifts upward as an elevated circle");

    companion object {
        fun fromName(name: String?): NavBarStyle =
            entries.firstOrNull { it.name == name } ?: FLOATING_PILL
    }
}

enum class HomeLayoutStyle(val label: String, val subtitle: String) {
    CLASSIC_HERO("Classic Hero · E-Rank", "Default donut card & clean stacked tasks"),
    BENTO_GRID("Neon Pulse · C-Rank", "2×2 KPI dashboard tiles, dual-column grid & Glow matrix"),
    COMPACT_CHECKLIST("Cyber Grid · B-Rank", "Telemetry progress deck, priority tiles & Tide matrix"),
    SPOTLIGHT_FOCUS("Quantum Flow · A-Rank", "Spotlight command deck, live cues & Drift flow"),
    TIMELINE_BOARD("Flashy Flare · S-Rank", "S-Rank Command Center, 3-KPI HUD & focus telemetry");

    companion object {
        fun fromName(name: String?): HomeLayoutStyle =
            entries.firstOrNull { it.name == name } ?: CLASSIC_HERO
    }
}

enum class NavIconPack(val label: String) {
    CLASSIC("Classic"),
    MINIMAL("Minimal"),
    CYBER("Geo Cyber"),
    STUDIO("Studio");

    companion object {
        fun fromName(name: String?): NavIconPack =
            entries.firstOrNull { it.name == name } ?: CLASSIC
    }
}

enum class NavLabelMode(val label: String) {
    ICONS_AND_LABELS("All Labels"),
    ACTIVE_LABEL_ONLY("Active Only"),
    ICONS_ONLY("Icons Only");

    companion object {
        fun fromName(name: String?): NavLabelMode =
            entries.firstOrNull { it.name == name } ?: ACTIVE_LABEL_ONLY
    }
}

enum class AppLogoStyle(val label: String, val code: String) {
    QUAD_91("Quad Pulse", "91"),
    DUAL_12("Dual Bridge", "12"),
    TRIAD_2("Y-Triad", "02"),
    CHAIN_78("Link Dot", "78"),
    INFINITY_142("Infinity Link", "142"),
    CORNER_76("Curve Node", "76");

    companion object {
        fun fromName(name: String?): AppLogoStyle =
            entries.firstOrNull { it.name == name } ?: QUAD_91
    }
}

enum class LayoutDensity(val label: String, val subtitle: String) {
    MINIMAL("Minimal", "Ultra-clean distraction-free cards"),
    BALANCED("Balanced", "Essential info & quick toggles"),
    ADVANCED("Advanced", "Full details, timers, bars & badges");

    companion object {
        fun fromName(name: String?): LayoutDensity =
            entries.firstOrNull { it.name == name } ?: ADVANCED
    }
}

enum class WidgetStyle(val label: String, val subtitle: String) {
    FROSTED_DARK("Smoked Glass Dark", "Pure black with sleek frosted KPI card & tasks"),
    NORFOLK_WEEK("Norfolk Week Strip", "Bold header, week strip, highlighted today & next task"),
    PAPER_DOTS("Minimal Paper Dots", "Warm white hairline frame with day/month & dot tracker"),
    MINIMAL_LIST("Minimal Checklist", "Ultra-clean tasks & checkboxes only"),
    COMPACT_COUNTER("Compact Stats", "Big % done, Left, Daily & timer pill"),
    TIMELINE("Time Slots", "Scheduled windows & live lock status"),
    FOCUS_TIMER("Focus Timer", "Spotlight active task with live timer"),
    GLASS_OUTLINE("Midnight Framed", "High-contrast bordered dark layout");

    companion object {
        fun fromName(name: String?): WidgetStyle =
            entries.firstOrNull { it.name == name } ?: FROSTED_DARK
    }
}

enum class GraphStyle(val label: String) {
    SMOOTH_LINE("Curve"),
    CAPSULE_BARS("Bars"),
    GRADIENT_COLUMNS("Glow"),
    WAVE_PULSE("Wave"),
    STEP_AREA("Step"),
    DOT_STEMS("Dots"),
    HORIZONTAL_METERS("Meters"),
    RADIAL_RINGS("Rings");

    companion object {
        fun fromName(name: String?): GraphStyle =
            entries.firstOrNull { it.name == name } ?: SMOOTH_LINE
    }
}

enum class LayoutPreset(
    val label: String,
    val subtitle: String,
    val isDark: Boolean,
    val bgHex: Long,
    val surfaceHex: Long,
    val elevatedHex: Long,
    val borderHex: Long,
    val textPrimaryHex: Long,
    val textSecondaryHex: Long,
    val textMutedHex: Long,
    val heroStartHex: Long,
    val heroEndHex: Long,
    val heroTextHex: Long,
    val defaultAccentHex: Long,
    val navBgHex: Long
) {
    OBSIDIAN_MINIMAL(
        label = "Obsidian Minimal",
        subtitle = "Pure OLED black • monochrome hairline cards",
        isDark = true,
        bgHex = 0xFF08080AL,
        surfaceHex = 0xFF141418L,
        elevatedHex = 0xFF1E1E24L,
        borderHex = 0xFF282830L,
        textPrimaryHex = 0xFFF4F4F5L,
        textSecondaryHex = 0xFFA1A1AAL,
        textMutedHex = 0xFF71717AL,
        heroStartHex = 0xFF18181EL,
        heroEndHex = 0xFF111115L,
        heroTextHex = 0xFFF4F4F5L,
        defaultAccentHex = 0xFFF4F4F5L,
        navBgHex = 0xFF141418L
    ),
    STREAK_ORANGE(
        label = "Streak Flame",
        subtitle = "Matte black • vivid vermilion habit bars",
        isDark = true,
        bgHex = 0xFF0B0B0DL,
        surfaceHex = 0xFF16161AL,
        elevatedHex = 0xFF222228L,
        borderHex = 0xFF2D2D35L,
        textPrimaryHex = 0xFFFFFFFFL,
        textSecondaryHex = 0xFFA8A8B3L,
        textMutedHex = 0xFF6E6E78L,
        heroStartHex = 0xFF1A1614L,
        heroEndHex = 0xFF131317L,
        heroTextHex = 0xFFFFFFFFL,
        defaultAccentHex = 0xFFFF571AL,
        navBgHex = 0xFF151519L
    ),
    PEACH_DARK(
        label = "Peach Charcoal",
        subtitle = "Deep charcoal • warm peach accents",
        isDark = true,
        bgHex = 0xFF141417L,
        surfaceHex = 0xFF1F1F24L,
        elevatedHex = 0xFF2A2A31L,
        borderHex = 0xFF36363FL,
        textPrimaryHex = 0xFFFAF6F2L,
        textSecondaryHex = 0xFFB8AEA6L,
        textMutedHex = 0xFF837B74L,
        heroStartHex = 0xFFF5AF78L,
        heroEndHex = 0xFFE5985FL,
        heroTextHex = 0xFF141417L,
        defaultAccentHex = 0xFFF5AF78L,
        navBgHex = 0xFF1B1B20L
    ),
    SOLAR_GOLD(
        label = "Solar Amber",
        subtitle = "Espresso dark • bold golden amber hero",
        isDark = true,
        bgHex = 0xFF161511L,
        surfaceHex = 0xFF24221CL,
        elevatedHex = 0xFF322F27L,
        borderHex = 0xFF3F3B31L,
        textPrimaryHex = 0xFFFAF7EFL,
        textSecondaryHex = 0xFFB9B2A2L,
        textMutedHex = 0xFF857F70L,
        heroStartHex = 0xFFF5B301L,
        heroEndHex = 0xFFDFA000L,
        heroTextHex = 0xFF161511L,
        defaultAccentHex = 0xFFF5B301L,
        navBgHex = 0xFF22201BL
    ),
    ESPRESSO_BENTO(
        label = "Espresso Bento",
        subtitle = "Mocha canvas • warm cream & amber feel",
        isDark = true,
        bgHex = 0xFF1D1613L,
        surfaceHex = 0xFF2A201CL,
        elevatedHex = 0xFF382B26L,
        borderHex = 0xFF473731L,
        textPrimaryHex = 0xFFF4E8E0L,
        textSecondaryHex = 0xFFC5B1A6L,
        textMutedHex = 0xFF937E73L,
        heroStartHex = 0xFFF3E6DEL,
        heroEndHex = 0xFFE4CFC3L,
        heroTextHex = 0xFF1D1613L,
        defaultAccentHex = 0xFFF7B500L,
        navBgHex = 0xFF261D19L
    ),
    TRANTOR_MINT(
        label = "Trantor Crisp",
        subtitle = "Airy off-white • mint ice & jet-black hero",
        isDark = false,
        bgHex = 0xFFF1F4F6L,
        surfaceHex = 0xFFFFFFFFL,
        elevatedHex = 0xFFD5EBEAL,
        borderHex = 0xFFDCE4E6L,
        textPrimaryHex = 0xFF0E1013L,
        textSecondaryHex = 0xFF566066L,
        textMutedHex = 0xFF88949BL,
        heroStartHex = 0xFF111317L,
        heroEndHex = 0xFF1B1E24L,
        heroTextHex = 0xFFFFFFFFL,
        defaultAccentHex = 0xFF0F766EL,
        navBgHex = 0xFFFFFFFFL
    ),
    PURE_LIGHT(
        label = "Pure Minimal",
        subtitle = "Clean light canvas • crisp emerald & black",
        isDark = false,
        bgHex = 0xFFF6F7F9L,
        surfaceHex = 0xFFFFFFFFL,
        elevatedHex = 0xFFECEDF1L,
        borderHex = 0xFFE1E3E8L,
        textPrimaryHex = 0xFF111215L,
        textSecondaryHex = 0xFF5E626EL,
        textMutedHex = 0xFF8E93A0L,
        heroStartHex = 0xFF141519L,
        heroEndHex = 0xFF1F2127L,
        heroTextHex = 0xFFFFFFFFL,
        defaultAccentHex = 0xFF10B981L,
        navBgHex = 0xFFFFFFFFL
    ),
    NOJA_STUDIO(
        label = "Noja Studio",
        subtitle = "Soft ivory grey • bold black summary hero",
        isDark = false,
        bgHex = 0xFFF4F4F6L,
        surfaceHex = 0xFFFFFFFFL,
        elevatedHex = 0xFFEBEBF0L,
        borderHex = 0xFFE0E0E6L,
        textPrimaryHex = 0xFF0D0D10L,
        textSecondaryHex = 0xFF60606BL,
        textMutedHex = 0xFF90909BL,
        heroStartHex = 0xFF0B0B0CL,
        heroEndHex = 0xFF17171BL,
        heroTextHex = 0xFFFFFFFFL,
        defaultAccentHex = 0xFF2563EBL,
        navBgHex = 0xFFFFFFFFL
    );

    companion object {
        fun fromName(name: String?): LayoutPreset =
            entries.firstOrNull { it.name == name } ?: OBSIDIAN_MINIMAL
    }
}

data class AppSettings(
    val userName: String = "",
    val flexName: String = "",
    val navStyle: NavBarStyle = NavBarStyle.FLOATING_PILL,
    val navLabelMode: NavLabelMode = NavLabelMode.ACTIVE_LABEL_ONLY,
    val navIconPack: NavIconPack = NavIconPack.CLASSIC,
    val appLogoStyle: AppLogoStyle = AppLogoStyle.QUAD_91,
    val layoutDensity: LayoutDensity = LayoutDensity.ADVANCED,
    val homeLayoutStyle: HomeLayoutStyle = HomeLayoutStyle.CLASSIC_HERO,
    val layoutPreset: LayoutPreset = LayoutPreset.OBSIDIAN_MINIMAL,
    val widgetStyle: WidgetStyle = WidgetStyle.FROSTED_DARK,
    val graphStyle: GraphStyle = GraphStyle.SMOOTH_LINE,
    val showDailyTab: Boolean = true,
    val showWorkLogTab: Boolean = false,
    val showLibraryTab: Boolean = true,
    val showNotesTab: Boolean = true,
    val showScheduleTab: Boolean = true,
    val showStatsTab: Boolean = true,
    val dashboardShortcuts: String = "DAILY,BOOKS,NOTES,SCHEDULE,STATS,COMPLETION",
    val dailyReminderEnabled: Boolean = true,
    val dailyReminderIntervalMinutes: Int = 120,
    val reminderRingtoneUri: String = ""
)
