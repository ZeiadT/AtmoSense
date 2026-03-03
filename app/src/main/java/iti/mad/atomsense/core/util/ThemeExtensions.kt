package iti.mad.atomsense.core.util

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import iti.mad.atomsense.ui.theme.AnimatedWeatherState
import iti.mad.atomsense.ui.theme.AtomSenseCustomShapes
import iti.mad.atomsense.ui.theme.ComponentDimens
import iti.mad.atomsense.ui.theme.Elevation
import iti.mad.atomsense.ui.theme.IconSize
import iti.mad.atomsense.ui.theme.LocalAnimatedWeatherState
import iti.mad.atomsense.ui.theme.LocalComponentDimens
import iti.mad.atomsense.ui.theme.LocalCustomShapes
import iti.mad.atomsense.ui.theme.LocalElevation
import iti.mad.atomsense.ui.theme.LocalIconSize
import iti.mad.atomsense.ui.theme.LocalSpacing
import iti.mad.atomsense.ui.theme.LocalWeatherColors
import iti.mad.atomsense.ui.theme.Spacing
import iti.mad.atomsense.ui.theme.WeatherColorPalette

/**
 * Extension properties on [MaterialTheme] for ergonomic access to
 * AtomSense custom design tokens throughout the entire codebase.
 *
 * Usage in any composable:
 *   MaterialTheme.spacing.medium
 *   MaterialTheme.weatherColors.gradientStart
 *   MaterialTheme.weatherState.windFanRpm
 *   MaterialTheme.iconSize.standard
 *   MaterialTheme.elevation.level2
 *   MaterialTheme.customShapes.pill
 *   MaterialTheme.componentDimens.forecastCardHeight
 *
 * This pattern is officially recommended by the Android team for
 * extending MaterialTheme with custom design system tokens.
 * See: https://developer.android.com/jetpack/compose/designsystems/custom
 */

// ── Weather Colors ─────────────────────────────────────────────────────

/**
 * Access the currently animated [WeatherColorPalette].
 * All color values are pre-animated via animateColorAsState in Theme.kt.
 * Composables reading these values will automatically recompose ONLY when
 * the interpolated color changes — not on every frame.
 */
val MaterialTheme.weatherColors: WeatherColorPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalWeatherColors.current

// ── Full Animated Weather State ────────────────────────────────────────

/**
 * Access the full [AnimatedWeatherState] including colors, animation speed,
 * wind fan RPM, and particle type. Useful for composables that need more
 * than just colors (e.g., the wind fan, particle overlay).
 */
val MaterialTheme.weatherState: AnimatedWeatherState
    @Composable
    @ReadOnlyComposable
    get() = LocalAnimatedWeatherState.current

// ── Spacing ────────────────────────────────────────────────────────────

/**
 * Access the [Spacing] grid system.
 *
 * Example:
 *   Modifier.padding(MaterialTheme.spacing.medium)
 *   Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))
 */
val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current

// ── Icon Sizes ─────────────────────────────────────────────────────────

/**
 * Access standardized [IconSize] dimensions.
 *
 * Example:
 *   Icon(modifier = Modifier.size(MaterialTheme.iconSize.standard))
 */
val MaterialTheme.iconSize: IconSize
    @Composable
    @ReadOnlyComposable
    get() = LocalIconSize.current

// ── Elevation ──────────────────────────────────────────────────────────

/**
 * Access the [Elevation] hierarchy.
 *
 * Example:
 *   Card(elevation = CardDefaults.cardElevation(defaultElevation = MaterialTheme.elevation.level2))
 */
val MaterialTheme.elevation: Elevation
    @Composable
    @ReadOnlyComposable
    get() = LocalElevation.current

// ── Custom Shapes ──────────────────────────────────────────────────────

/**
 * Access [AtomSenseCustomShapes] beyond the standard M3 shape scale.
 *
 * Example:
 *   Surface(shape = MaterialTheme.customShapes.pill)
 *   BottomSheet(shape = MaterialTheme.customShapes.bottomSheetTop)
 */
val MaterialTheme.customShapes: AtomSenseCustomShapes
    @Composable
    @ReadOnlyComposable
    get() = LocalCustomShapes.current

// ── Component Dimensions ───────────────────────────────────────────────

/**
 * Access [ComponentDimens] for app-specific sizing constants.
 *
 * Example:
 *   Box(modifier = Modifier.size(MaterialTheme.componentDimens.radarCanvasSize))
 */
val MaterialTheme.componentDimens: ComponentDimens
    @Composable
    @ReadOnlyComposable
    get() = LocalComponentDimens.current