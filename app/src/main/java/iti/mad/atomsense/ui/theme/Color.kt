package iti.mad.atomsense.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * AtomSense Color System
 *
 * Three tiers of color:
 *   1. Raw palette tokens (private) — Hex values, never used directly in composables.
 *   2. WeatherColorPalette — Semantic weather-driven gradients and content colors.
 *   3. M3 ColorScheme light/dark — Standard Material surfaces, mapped in Theme.kt.
 *
 * The WeatherColorPalette is the primary color source for all weather-driven UI.
 * M3 ColorScheme handles structural elements (surfaces, outlines, system bars).
 */

// ═══════════════════════════════════════════════════════════════════════
// TIER 1: Raw Palette Tokens
// These are the source-of-truth hex values. NEVER import these in feature code.
// ═══════════════════════════════════════════════════════════════════════

// ── Day / Light Surface ────────────────────────────────────────────────
internal val DaySurface = Color(0xFFF8F9FA)
internal val DaySurfaceVariant = Color(0xFFE8EAED)
internal val DayOnSurface = Color(0xFF1A1C1E)
internal val DayOnSurfaceVariant = Color(0xFF44474E)
internal val DayOutline = Color(0xFF74777F)
internal val DayOutlineVariant = Color(0xFFC4C6CF)

// ── Night / Dark Surface ───────────────────────────────────────────────
internal val NightSurface = Color(0xFF0F1115)
internal val NightSurfaceVariant = Color(0xFF1E2128)
internal val NightOnSurface = Color(0xFFE3E2E6)
internal val NightOnSurfaceVariant = Color(0xFFC4C6CF)
internal val NightOutline = Color(0xFF8E9099)
internal val NightOutlineVariant = Color(0xFF44474E)

// ── Sunny / Clear Sky ──────────────────────────────────────────────────
internal val SunnyGradientStart = Color(0xFFFFB75E)
internal val SunnyGradientMid = Color(0xFFFFA733)
internal val SunnyGradientEnd = Color(0xFFED8F03)
internal val SunnyAccent = Color(0xFFFFC107)
internal val SunnyOnContent = Color(0xFF1A1200)

// ── Sunny Night (Clear Night) ──────────────────────────────────────────
internal val ClearNightGradientStart = Color(0xFF0D1B2A)
internal val ClearNightGradientMid = Color(0xFF1B2838)
internal val ClearNightGradientEnd = Color(0xFF1A1A2E)
internal val ClearNightAccent = Color(0xFF7EC8E3)
internal val ClearNightOnContent = Color(0xFFE0E0E0)

// ── Rainy ──────────────────────────────────────────────────────────────
internal val RainyGradientStart = Color(0xFF4A75A2)
internal val RainyGradientMid = Color(0xFF3A5F8A)
internal val RainyGradientEnd = Color(0xFF2B4162)
internal val RainyAccent = Color(0xFF64B5F6)
internal val RainyOnContent = Color(0xFFFFFFFF)

// ── Rainy Night ────────────────────────────────────────────────────────
internal val RainyNightGradientStart = Color(0xFF1A2F45)
internal val RainyNightGradientMid = Color(0xFF152538)
internal val RainyNightGradientEnd = Color(0xFF0E1A2B)
internal val RainyNightAccent = Color(0xFF5C9FD4)
internal val RainyNightOnContent = Color(0xFFD0D0D0)

// ── Snowy ──────────────────────────────────────────────────────────────
internal val SnowGradientStart = Color(0xFFE0EAFC)
internal val SnowGradientMid = Color(0xFFD5E1F5)
internal val SnowGradientEnd = Color(0xFFCFDEF3)
internal val SnowAccent = Color(0xFF90CAF9)
internal val SnowOnContent = Color(0xFF1A2633)

// ── Snowy Night ────────────────────────────────────────────────────────
internal val SnowNightGradientStart = Color(0xFF2C3E5A)
internal val SnowNightGradientMid = Color(0xFF243348)
internal val SnowNightGradientEnd = Color(0xFF1C2838)
internal val SnowNightAccent = Color(0xFF7BAFD4)
internal val SnowNightOnContent = Color(0xFFD8E8F5)

// ── Windy ──────────────────────────────────────────────────────────────
internal val WindyGradientStart = Color(0xFF87A9B0)
internal val WindyGradientMid = Color(0xFF6E9399)
internal val WindyGradientEnd = Color(0xFF567D83)
internal val WindyAccent = Color(0xFF80CBC4)
internal val WindyOnContent = Color(0xFFFFFFFF)

// ── Windy Night ────────────────────────────────────────────────────────
internal val WindyNightGradientStart = Color(0xFF2A3F42)
internal val WindyNightGradientMid = Color(0xFF1F3033)
internal val WindyNightGradientEnd = Color(0xFF152325)
internal val WindyNightAccent = Color(0xFF5FA8A0)
internal val WindyNightOnContent = Color(0xFFCCDDDA)

// ── Cloudy ─────────────────────────────────────────────────────────────
internal val CloudyGradientStart = Color(0xFFB0BEC5)
internal val CloudyGradientMid = Color(0xFF90A4AE)
internal val CloudyGradientEnd = Color(0xFF78909C)
internal val CloudyAccent = Color(0xFF546E7A)
internal val CloudyOnContent = Color(0xFFFFFFFF)

// ── Cloudy Night ───────────────────────────────────────────────────────
internal val CloudyNightGradientStart = Color(0xFF37474F)
internal val CloudyNightGradientMid = Color(0xFF2C3A42)
internal val CloudyNightGradientEnd = Color(0xFF212D35)
internal val CloudyNightAccent = Color(0xFF607D8B)
internal val CloudyNightOnContent = Color(0xFFCFD8DC)

// ── Thunderstorm ───────────────────────────────────────────────────────
internal val ThunderGradientStart = Color(0xFF37474F)
internal val ThunderGradientMid = Color(0xFF263238)
internal val ThunderGradientEnd = Color(0xFF1A2327)
internal val ThunderAccent = Color(0xFFFFEB3B)
internal val ThunderOnContent = Color(0xFFFFFFFF)

// ── Thunderstorm Night ─────────────────────────────────────────────────
internal val ThunderNightGradientStart = Color(0xFF1A1A2E)
internal val ThunderNightGradientMid = Color(0xFF121220)
internal val ThunderNightGradientEnd = Color(0xFF0A0A15)
internal val ThunderNightAccent = Color(0xFFFFD600)
internal val ThunderNightOnContent = Color(0xFFE0E0E0)

// ── Haze / Fog ─────────────────────────────────────────────────────────
internal val HazeGradientStart = Color(0xFFCFD8DC)
internal val HazeGradientMid = Color(0xFFBCC5CA)
internal val HazeGradientEnd = Color(0xFFAAB4B8)
internal val HazeAccent = Color(0xFF78909C)
internal val HazeOnContent = Color(0xFF263238)

// ── Haze Night ─────────────────────────────────────────────────────────
internal val HazeNightGradientStart = Color(0xFF3A4045)
internal val HazeNightGradientMid = Color(0xFF2E3438)
internal val HazeNightGradientEnd = Color(0xFF23282C)
internal val HazeNightAccent = Color(0xFF607D8B)
internal val HazeNightOnContent = Color(0xFFB0BEC5)

// ── Semantic Utility Colors ────────────────────────────────────────────
internal val AlertCritical = Color(0xFFEF5350)
internal val AlertWarning = Color(0xFFFF9800)
internal val AlertInfo = Color(0xFF42A5F5)
internal val AlertSuccess = Color(0xFF66BB6A)

internal val ToggleActiveDefault = Color(0xFF4CAF50)
internal val ToggleInactive = Color(0xFF9E9E9E)

// ── M3 Seed Colors ─────────────────────────────────────────────────────
internal val PrimarySeed = Color(0xFF2196F3)
internal val SecondarySeed = Color(0xFF03A9F4)
internal val TertiarySeed = Color(0xFFFF9800)
internal val ErrorSeed = Color(0xFFBA1A1A)


// ═══════════════════════════════════════════════════════════════════════
// TIER 2: Semantic Weather Color Palette
// This is the DATA MODEL consumed by the theme layer and composables.
// ═══════════════════════════════════════════════════════════════════════

/**
 * Represents the full color payload for a given weather state + time of day.
 * This is a pure data class — it carries NO animation logic.
 * Animation is handled in Theme.kt via animateColorAsState.
 */
@Immutable
data class WeatherColorPalette(
    /** Primary vertical gradient: top of screen */
    val gradientStart: Color,

    /** Primary vertical gradient: midpoint for richer depth */
    val gradientMid: Color,

    /** Primary vertical gradient: bottom of screen */
    val gradientEnd: Color,

    /** Accent color for interactive elements, icons, highlights */
    val accent: Color,

    /** Content color (text/icons) rendered ON TOP of the gradient */
    val onWeatherContent: Color,

    /** Slightly transparent overlay for cards sitting on the gradient */
    val cardSurface: Color,

    /** Text/icon color on cards */
    val onCardSurface: Color,

    /** Active toggle track color — shifts to match weather mood */
    val toggleActiveTrack: Color,

    /** Alert severity colors — consistent across all weather states */
    val alertCritical: Color = AlertCritical,
    val alertWarning: Color = AlertWarning,
    val alertInfo: Color = AlertInfo,
    val alertSuccess: Color = AlertSuccess
)

/**
 * Default / fallback palette — used if no weather data is available yet.
 * Visually neutral, won't look broken on first frame before data loads.
 */
val DefaultWeatherColorPalette = WeatherColorPalette(
    gradientStart = DaySurface,
    gradientMid = DaySurfaceVariant,
    gradientEnd = DaySurface,
    accent = PrimarySeed,
    onWeatherContent = DayOnSurface,
    cardSurface = Color.White.copy(alpha = 0.85f),
    onCardSurface = DayOnSurface,
    toggleActiveTrack = ToggleActiveDefault
)

val LocalWeatherColors = staticCompositionLocalOf { DefaultWeatherColorPalette }


// ═══════════════════════════════════════════════════════════════════════
// TIER 3: Palette Factory
// Pure functions mapping domain weather + time to color palettes.
// These live here (Color.kt) but are called from WeatherThemeResolver.kt.
// ═══════════════════════════════════════════════════════════════════════

/**
 * All day palettes, keyed by weather condition name.
 * The keys here MUST match the domain WeatherCondition sealed variants.
 */
object DayPalettes {

    val clear = WeatherColorPalette(
        gradientStart = SunnyGradientStart,
        gradientMid = SunnyGradientMid,
        gradientEnd = SunnyGradientEnd,
        accent = SunnyAccent,
        onWeatherContent = SunnyOnContent,
        cardSurface = Color.White.copy(alpha = 0.80f),
        onCardSurface = SunnyOnContent,
        toggleActiveTrack = SunnyAccent
    )

    val rainy = WeatherColorPalette(
        gradientStart = RainyGradientStart,
        gradientMid = RainyGradientMid,
        gradientEnd = RainyGradientEnd,
        accent = RainyAccent,
        onWeatherContent = RainyOnContent,
        cardSurface = Color.White.copy(alpha = 0.15f),
        onCardSurface = RainyOnContent,
        toggleActiveTrack = RainyAccent
    )

    val snowy = WeatherColorPalette(
        gradientStart = SnowGradientStart,
        gradientMid = SnowGradientMid,
        gradientEnd = SnowGradientEnd,
        accent = SnowAccent,
        onWeatherContent = SnowOnContent,
        cardSurface = Color.White.copy(alpha = 0.70f),
        onCardSurface = SnowOnContent,
        toggleActiveTrack = SnowAccent
    )

    val windy = WeatherColorPalette(
        gradientStart = WindyGradientStart,
        gradientMid = WindyGradientMid,
        gradientEnd = WindyGradientEnd,
        accent = WindyAccent,
        onWeatherContent = WindyOnContent,
        cardSurface = Color.White.copy(alpha = 0.20f),
        onCardSurface = WindyOnContent,
        toggleActiveTrack = WindyAccent
    )

    val cloudy = WeatherColorPalette(
        gradientStart = CloudyGradientStart,
        gradientMid = CloudyGradientMid,
        gradientEnd = CloudyGradientEnd,
        accent = CloudyAccent,
        onWeatherContent = CloudyOnContent,
        cardSurface = Color.White.copy(alpha = 0.25f),
        onCardSurface = CloudyOnContent,
        toggleActiveTrack = CloudyAccent
    )

    val thunderstorm = WeatherColorPalette(
        gradientStart = ThunderGradientStart,
        gradientMid = ThunderGradientMid,
        gradientEnd = ThunderGradientEnd,
        accent = ThunderAccent,
        onWeatherContent = ThunderOnContent,
        cardSurface = Color.White.copy(alpha = 0.10f),
        onCardSurface = ThunderOnContent,
        toggleActiveTrack = ThunderAccent
    )

    val haze = WeatherColorPalette(
        gradientStart = HazeGradientStart,
        gradientMid = HazeGradientMid,
        gradientEnd = HazeGradientEnd,
        accent = HazeAccent,
        onWeatherContent = HazeOnContent,
        cardSurface = Color.White.copy(alpha = 0.40f),
        onCardSurface = HazeOnContent,
        toggleActiveTrack = HazeAccent
    )
}

object NightPalettes {

    val clear = WeatherColorPalette(
        gradientStart = ClearNightGradientStart,
        gradientMid = ClearNightGradientMid,
        gradientEnd = ClearNightGradientEnd,
        accent = ClearNightAccent,
        onWeatherContent = ClearNightOnContent,
        cardSurface = Color.White.copy(alpha = 0.08f),
        onCardSurface = ClearNightOnContent,
        toggleActiveTrack = ClearNightAccent
    )

    val rainy = WeatherColorPalette(
        gradientStart = RainyNightGradientStart,
        gradientMid = RainyNightGradientMid,
        gradientEnd = RainyNightGradientEnd,
        accent = RainyNightAccent,
        onWeatherContent = RainyNightOnContent,
        cardSurface = Color.White.copy(alpha = 0.07f),
        onCardSurface = RainyNightOnContent,
        toggleActiveTrack = RainyNightAccent
    )

    val snowy = WeatherColorPalette(
        gradientStart = SnowNightGradientStart,
        gradientMid = SnowNightGradientMid,
        gradientEnd = SnowNightGradientEnd,
        accent = SnowNightAccent,
        onWeatherContent = SnowNightOnContent,
        cardSurface = Color.White.copy(alpha = 0.10f),
        onCardSurface = SnowNightOnContent,
        toggleActiveTrack = SnowNightAccent
    )

    val windy = WeatherColorPalette(
        gradientStart = WindyNightGradientStart,
        gradientMid = WindyNightGradientMid,
        gradientEnd = WindyNightGradientEnd,
        accent = WindyNightAccent,
        onWeatherContent = WindyNightOnContent,
        cardSurface = Color.White.copy(alpha = 0.08f),
        onCardSurface = WindyNightOnContent,
        toggleActiveTrack = WindyNightAccent
    )

    val cloudy = WeatherColorPalette(
        gradientStart = CloudyNightGradientStart,
        gradientMid = CloudyNightGradientMid,
        gradientEnd = CloudyNightGradientEnd,
        accent = CloudyNightAccent,
        onWeatherContent = CloudyNightOnContent,
        cardSurface = Color.White.copy(alpha = 0.08f),
        onCardSurface = CloudyNightOnContent,
        toggleActiveTrack = CloudyNightAccent
    )

    val thunderstorm = WeatherColorPalette(
        gradientStart = ThunderNightGradientStart,
        gradientMid = ThunderNightGradientMid,
        gradientEnd = ThunderNightGradientEnd,
        accent = ThunderNightAccent,
        onWeatherContent = ThunderNightOnContent,
        cardSurface = Color.White.copy(alpha = 0.06f),
        onCardSurface = ThunderNightOnContent,
        toggleActiveTrack = ThunderNightAccent
    )

    val haze = WeatherColorPalette(
        gradientStart = HazeNightGradientStart,
        gradientMid = HazeNightGradientMid,
        gradientEnd = HazeNightGradientEnd,
        accent = HazeNightAccent,
        onWeatherContent = HazeNightOnContent,
        cardSurface = Color.White.copy(alpha = 0.08f),
        onCardSurface = HazeNightOnContent,
        toggleActiveTrack = HazeNightAccent
    )
}