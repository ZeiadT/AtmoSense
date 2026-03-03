package iti.mad.atomsense.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * AtomSense Dimension System
 *
 * Enforces a strict 4dp/8dp spatial grid across the entire application.
 * No magic numbers (e.g., 16.dp) should appear in feature-level composables.
 * Instead, all spacing is accessed via MaterialTheme.spacing.medium, etc.
 *
 * Three separate dimension categories are provided:
 *   - Spacing: Padding, margins, gaps between elements.
 *   - IconSize: Standardized icon dimensions for visual consistency.
 *   - Elevation: Shadow/tonal elevation for depth hierarchy.
 */

// ── Spacing ────────────────────────────────────────────────────────────

@Immutable
data class Spacing(
    /** 0dp — No spacing. Used to explicitly declare zero-gap intent. */
    val none: Dp = 0.dp,

    /** 2dp — Hairline spacing. Icon-to-badge offset, divider clearance. */
    val hairline: Dp = 2.dp,

    /** 4dp — Extra small. Inner padding for dense chips, tag elements. */
    val extraSmall: Dp = 4.dp,

    /** 8dp — Small. Gap between icon and label, inner card padding. */
    val small: Dp = 8.dp,

    /** 12dp — Small-medium bridge. Useful for asymmetric inner padding. */
    val smallMedium: Dp = 12.dp,

    /** 16dp — Medium (M3 standard). Primary content padding, list item horizontal padding. */
    val medium: Dp = 16.dp,

    /** 20dp — Medium-large bridge. Section divider spacing. */
    val mediumLarge: Dp = 20.dp,

    /** 24dp — Large. Space between sections, card outer margins. */
    val large: Dp = 24.dp,

    /** 32dp — Extra large. Screen horizontal padding, major section gaps. */
    val extraLarge: Dp = 32.dp,

    /** 48dp — Huge. Top/bottom screen breathing room. */
    val huge: Dp = 48.dp,

    /** 64dp — Massive. Hero section vertical spacing, empty state padding. */
    val massive: Dp = 64.dp,

    /** 96dp — Colossal. Full-screen centered content offset. */
    val colossal: Dp = 96.dp
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }

// ── Icon Sizes ─────────────────────────────────────────────────────────

@Immutable
data class IconSize(
    /** 12dp — Micro. Status dots, inline indicators. */
    val micro: Dp = 12.dp,

    /** 16dp — Tiny. Badge icons, trailing metadata icons. */
    val tiny: Dp = 16.dp,

    /** 20dp — Small. Navigation bar icons, chip leading icons. */
    val small: Dp = 20.dp,

    /** 24dp — Standard M3 icon size. Most UI icons. */
    val standard: Dp = 24.dp,

    /** 32dp — Medium. List item leading icons, toggle icons. */
    val medium: Dp = 32.dp,

    /** 40dp — Large. Prominent action icons, empty state secondary icons. */
    val large: Dp = 40.dp,

    /** 48dp — Touch target. FAB inner icon, avatar containers. */
    val touchTarget: Dp = 48.dp,

    /** 64dp — XL. Weather condition icon on the main screen. */
    val extraLarge: Dp = 64.dp,

    /** 96dp — Hero. Primary weather illustration, empty state illustration. */
    val hero: Dp = 96.dp,

    /** 128dp — Splash. Onboarding illustrations, radar animation canvas. */
    val splash: Dp = 128.dp
)

val LocalIconSize = staticCompositionLocalOf { IconSize() }

// ── Elevation ──────────────────────────────────────────────────────────

@Immutable
data class Elevation(
    /** 0dp — Flat. Backgrounds, full-bleed surfaces. */
    val level0: Dp = 0.dp,

    /** 1dp — Subtle. Cards resting on surface, navigation bar. */
    val level1: Dp = 1.dp,

    /** 3dp — Raised. Floating action buttons at rest, menus. */
    val level2: Dp = 3.dp,

    /** 6dp — Prominent. Dialogs, modal bottom sheets. */
    val level3: Dp = 6.dp,

    /** 8dp — High. Dragged cards, active FAB pressed state. */
    val level4: Dp = 8.dp,

    /** 12dp — Overlay. Navigation drawers, full-screen dialogs. */
    val level5: Dp = 12.dp
)

val LocalElevation = staticCompositionLocalOf { Elevation() }

// ── Component-Specific Dimensions ──────────────────────────────────────

@Immutable
data class ComponentDimens(
    /** Height of the main temperature hero display area. */
    val heroTemperatureHeight: Dp = 200.dp,

    /** Height of individual horizontal forecast cards in the 5-day scroll. */
    val forecastCardHeight: Dp = 160.dp,

    /** Width of individual horizontal forecast cards. */
    val forecastCardWidth: Dp = 120.dp,

    /** Diameter of the map pin composable before morph animation. */
    val mapPinSize: Dp = 48.dp,

    /** Height of a standard location list item (morph target). */
    val locationListItemHeight: Dp = 72.dp,

    /** Size of the wind fan icon composable. */
    val windFanSize: Dp = 56.dp,

    /** Diameter of the radar sweep canvas in the empty state. */
    val radarCanvasSize: Dp = 200.dp,

    /** Size of the floating satellite in the disconnected state. */
    val satelliteSize: Dp = 80.dp,

    /** Maximum width for content on large screens (tablet constraint). */
    val maxContentWidth: Dp = 600.dp,

    /** Standard bottom sheet peek height. */
    val bottomSheetPeekHeight: Dp = 96.dp,

    /** Corner radius for the 3D card flip language switcher. */
    val settingsCardCorner: Dp = 24.dp,

    /** Minimum touch target per M3 accessibility guidelines. */
    val minTouchTarget: Dp = 48.dp
)

val LocalComponentDimens = staticCompositionLocalOf { ComponentDimens() }