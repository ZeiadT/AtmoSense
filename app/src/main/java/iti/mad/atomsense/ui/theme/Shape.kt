package iti.mad.atomsense.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * AtomSense Shape System
 *
 * Philosophy: Organic, rounded, tactile surfaces. No sharp 0dp corners
 * anywhere in the UI unless it's a full-bleed edge-to-edge container.
 *
 * The M3 Shapes object covers standard component shapes.
 * AtomSenseCustomShapes provides additional app-specific shapes
 * for elements not covered by the M3 spec (map pins, radar canvas, etc.)
 */

// ── Material 3 Standard Shapes ─────────────────────────────────────────

val AtomSenseShapes = Shapes(
    // Toggles, small tags, compact chips
    extraSmall = RoundedCornerShape(4.dp),

    // Switches, small buttons, text fields
    small = RoundedCornerShape(8.dp),

    // List items, standard cards, map pin containers
    medium = RoundedCornerShape(16.dp),

    // Forecast cards, bottom sheets, dialogs
    large = RoundedCornerShape(24.dp),

    // Hero weather card, main widget container, full-width panels
    extraLarge = RoundedCornerShape(32.dp)
)

// ── Custom App-Specific Shapes ─────────────────────────────────────────

@Immutable
data class AtomSenseCustomShapes(
    /** Fully circular. Used for: FABs, avatar containers, map pin markers. */
    val circle: Shape = CircleShape,

    /** Pill shape. Used for: Search bars, elongated chips, alert banners. */
    val pill: Shape = RoundedCornerShape(percent = 50),

    /** Top-rounded only. Used for: Bottom sheets, modal panels rising from bottom. */
    val bottomSheetTop: Shape = RoundedCornerShape(
        topStart = 28.dp,
        topEnd = 28.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    ),

    /** Bottom-rounded only. Used for: Top app bar with scroll shadow. */
    val topBarBottom: Shape = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = 16.dp,
        bottomEnd = 16.dp
    ),

    /** Asymmetric organic blob. Used for: Weather condition card accent. */
    val organicAccent: Shape = RoundedCornerShape(
        topStart = 32.dp,
        topEnd = 16.dp,
        bottomStart = 16.dp,
        bottomEnd = 32.dp
    ),

    /** Large squircle for the settings card 3D flip. */
    val settingsCard: Shape = RoundedCornerShape(24.dp),

    /** Widget shape matching system widget corner standards. */
    val widgetContainer: Shape = RoundedCornerShape(24.dp)
)

val LocalCustomShapes = staticCompositionLocalOf { AtomSenseCustomShapes() }