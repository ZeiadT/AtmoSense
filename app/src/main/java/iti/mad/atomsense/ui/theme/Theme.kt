package iti.mad.atomsense.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import iti.mad.atomsense.domain.entity.ParticleType

/**
 * AtomSense Dynamic Theme
 *
 * This composable is the ROOT of the entire visual system. It:
 *   1. Receives a resolved [WeatherColorPalette] from the ViewModel.
 *   2. Animates ALL color transitions using animateColorAsState (satisfying the
 *      "Dynamic Weather Background Crossfade" micro-interaction requirement).
 *   3. Provides the animated palette via [LocalWeatherColors] CompositionLocal.
 *   4. Provides custom Spacing, IconSize, Elevation, Shapes, ComponentDimens.
 *   5. Wraps standard MaterialTheme with M3 light/dark color schemes.
 *
 * CRITICAL PERFORMANCE NOTE:
 *   animateColorAsState operates at the DRAW phase when consumed inside
 *   graphicsLayer or drawBehind lambdas. When consumed as a Modifier.background()
 *   parameter, it triggers recomposition of only the composable reading the value
 *   — NOT the entire tree — because Compose's snapshot system tracks reads granularly.
 *   This is acceptable and expected.
 */

// ── Animation Configuration ────────────────────────────────────────────

private const val COLOR_CROSSFADE_DURATION_MS = 1500
private const val CONTENT_COLOR_CROSSFADE_DURATION_MS = 800
private const val ACCENT_CROSSFADE_DURATION_MS = 1000

// ── M3 Light Color Scheme ──────────────────────────────────────────────

private val LightColorScheme = lightColorScheme(
    primary = PrimarySeed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF001B3D),
    secondary = SecondarySeed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCE5FF),
    onSecondaryContainer = Color(0xFF001D32),
    tertiary = TertiarySeed,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDDB3),
    onTertiaryContainer = Color(0xFF2A1800),
    error = ErrorSeed,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = DaySurface,
    onBackground = DayOnSurface,
    surface = DaySurface,
    onSurface = DayOnSurface,
    surfaceVariant = DaySurfaceVariant,
    onSurfaceVariant = DayOnSurfaceVariant,
    outline = DayOutline,
    outlineVariant = DayOutlineVariant,
    inverseSurface = NightSurface,
    inverseOnSurface = NightOnSurface,
    inversePrimary = Color(0xFFA8C8FF),
    surfaceTint = PrimarySeed,
    scrim = Color.Black
)

// ── M3 Dark Color Scheme ───────────────────────────────────────────────

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA8C8FF),
    onPrimary = Color(0xFF003063),
    primaryContainer = Color(0xFF00468C),
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary = Color(0xFF8ECEFF),
    onSecondary = Color(0xFF003353),
    secondaryContainer = Color(0xFF004A75),
    onSecondaryContainer = Color(0xFFCCE5FF),
    tertiary = Color(0xFFFFB955),
    onTertiary = Color(0xFF462B00),
    tertiaryContainer = Color(0xFF643F00),
    onTertiaryContainer = Color(0xFFFFDDB3),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = NightSurface,
    onBackground = NightOnSurface,
    surface = NightSurface,
    onSurface = NightOnSurface,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnSurfaceVariant,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    inverseSurface = DaySurface,
    inverseOnSurface = DayOnSurface,
    inversePrimary = PrimarySeed,
    surfaceTint = Color(0xFFA8C8FF),
    scrim = Color.Black
)

// ── Animated Weather Visual State ──────────────────────────────────────

/**
 * Full animated visual state that combines animated weather colors with
 * resolved animation parameters. Provided via [LocalAnimatedWeatherState].
 */
@Stable
data class AnimatedWeatherState(
    val colors: WeatherColorPalette,
    val animationSpeedMultiplier: Float,
    val windFanRpm: Float,
    val particleType: ParticleType
)

val DefaultAnimatedWeatherState = AnimatedWeatherState(
    colors = DefaultWeatherColorPalette,
    animationSpeedMultiplier = 1.0f,
    windFanRpm = 0f,
    particleType = ParticleType.NONE
)

val LocalAnimatedWeatherState = staticCompositionLocalOf { DefaultAnimatedWeatherState }


// ── Theme Composable ───────────────────────────────────────────────────

@Composable
fun AtomSenseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    weatherPalette: WeatherColorPalette = DefaultWeatherColorPalette,
    animationSpeedMultiplier: Float = 1.0f,
    windFanRpm: Float = 0f,
    particleType: ParticleType = ParticleType.NONE,
    content: @Composable () -> Unit
) {
    // ── Step 1: Animate every color in the weather palette ─────────

    val animatedGradientStart by animateColorAsState(
        targetValue = weatherPalette.gradientStart,
        animationSpec = tween(durationMillis = COLOR_CROSSFADE_DURATION_MS),
        label = "gradientStart"
    )
    val animatedGradientMid by animateColorAsState(
        targetValue = weatherPalette.gradientMid,
        animationSpec = tween(durationMillis = COLOR_CROSSFADE_DURATION_MS),
        label = "gradientMid"
    )
    val animatedGradientEnd by animateColorAsState(
        targetValue = weatherPalette.gradientEnd,
        animationSpec = tween(durationMillis = COLOR_CROSSFADE_DURATION_MS),
        label = "gradientEnd"
    )
    val animatedAccent by animateColorAsState(
        targetValue = weatherPalette.accent,
        animationSpec = tween(durationMillis = ACCENT_CROSSFADE_DURATION_MS),
        label = "accent"
    )
    val animatedOnWeatherContent by animateColorAsState(
        targetValue = weatherPalette.onWeatherContent,
        animationSpec = tween(durationMillis = CONTENT_COLOR_CROSSFADE_DURATION_MS),
        label = "onWeatherContent"
    )
    val animatedCardSurface by animateColorAsState(
        targetValue = weatherPalette.cardSurface,
        animationSpec = tween(durationMillis = COLOR_CROSSFADE_DURATION_MS),
        label = "cardSurface"
    )
    val animatedOnCardSurface by animateColorAsState(
        targetValue = weatherPalette.onCardSurface,
        animationSpec = tween(durationMillis = CONTENT_COLOR_CROSSFADE_DURATION_MS),
        label = "onCardSurface"
    )
    val animatedToggleActiveTrack by animateColorAsState(
        targetValue = weatherPalette.toggleActiveTrack,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "toggleActiveTrack"
    )

    // ── Step 2: Reconstruct the animated palette ───────────────────

    val animatedPalette = WeatherColorPalette(
        gradientStart = animatedGradientStart,
        gradientMid = animatedGradientMid,
        gradientEnd = animatedGradientEnd,
        accent = animatedAccent,
        onWeatherContent = animatedOnWeatherContent,
        cardSurface = animatedCardSurface,
        onCardSurface = animatedOnCardSurface,
        toggleActiveTrack = animatedToggleActiveTrack,
        // Alert colors are static — no animation needed
        alertCritical = weatherPalette.alertCritical,
        alertWarning = weatherPalette.alertWarning,
        alertInfo = weatherPalette.alertInfo,
        alertSuccess = weatherPalette.alertSuccess
    )

    // ── Step 3: Compose the full animated weather state ────────────

    val animatedWeatherState = AnimatedWeatherState(
        colors = animatedPalette,
        animationSpeedMultiplier = animationSpeedMultiplier,
        windFanRpm = windFanRpm,
        particleType = particleType
    )

    // ── Step 4: Select M3 color scheme ─────────────────────────────

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // ── Step 5: Provide everything down the composition tree ───────

    CompositionLocalProvider(
        // Custom design system locals
        LocalWeatherColors provides animatedPalette,
        LocalAnimatedWeatherState provides animatedWeatherState,
        LocalSpacing provides Spacing(),
        LocalIconSize provides IconSize(),
        LocalElevation provides Elevation(),
        LocalCustomShapes provides AtomSenseCustomShapes(),
        LocalComponentDimens provides ComponentDimens()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AtomSenseTypography,
            shapes = AtomSenseShapes,
            content = content
        )
    }
}