package iti.mad.atomsense.domain.entity

/**
 * Defines the visual particle overlay effect rendered on the weather background.
 *
 * Each variant drives a different Canvas-based particle system composable:
 *   - NONE:       No particles. Static gradient background only.
 *   - RAIN_DROPS: Vertical line segments with slight angle. Density from rain intensity.
 *   - RAIN_HEAVY: Thicker, faster lines with splash circles at bottom edge.
 *   - SNOWFLAKES: Slowly drifting circles/polygons affected by gyroscope tilt.
 *   - FOG_WISPS:  Horizontal translucent gradient bands drifting slowly across screen.
 *
 * This enum lives in the DESIGN SYSTEM (presentation) layer because it describes
 * a VISUAL EFFECT, not a domain concept. The domain layer uses [WeatherCondition]
 * which is semantically pure. The [iti.mad.atomsense.domain.mapper.WeatherThemeResolver] maps domain → ParticleType.
 *
 * PERFORMANCE CONTRACT:
 *   - Each particle system composable MUST use Canvas (draw phase only).
 *   - Particle positions update via rememberInfiniteTransition or frame callbacks.
 *   - NO recomposition per frame — only draw-phase invalidation.
 *   - Particle count is capped per device tier (detected at startup).
 *
 * @see iti.mad.atomsense.domain.mapper.WeatherThemeResolver.resolveParticleType
 */
enum class ParticleType {

    /**
     * No particle overlay. Background gradient is rendered without any particle system.
     * Used for: Clear, Cloudy, Wind (without precipitation).
     */
    NONE,

    /**
     * Light to moderate rain particles.
     * Visual: Thin diagonal line segments falling from top to bottom.
     * Density: Proportional to [WeatherCondition.Rain.intensityMmPerHour].
     * Speed: Moderate — 800–1200dp/s vertical velocity.
     * Angle: 5–15° from vertical, derived from wind direction.
     * Gyroscope interaction: Slight parallax shift on tilt.
     *
     * Approximate particle count: 40–120 depending on intensity and screen size.
     */
    RAIN_DROPS,

    /**
     * Heavy rainfall / thunderstorm particles.
     * Visual: Thicker, longer line segments with splash circles on impact.
     * Density: High — minimum 80 particles regardless of screen size.
     * Speed: Fast — 1200–2000dp/s vertical velocity.
     * Angle: 10–25° from vertical.
     * Additional effect: Occasional screen-flash (alpha pulse) for lightning.
     *
     * Approximate particle count: 80–200.
     */
    RAIN_HEAVY,

    /**
     * Snowflake particles.
     * Visual: Small filled circles with varying opacity and size (1–4dp radius).
     * Density: Proportional to [WeatherCondition.Snow.intensityMmPerHour].
     * Speed: Slow — 40–120dp/s vertical velocity with sinusoidal horizontal drift.
     * Gyroscope interaction: FULL — device tilt directly influences drift direction.
     *   This is the PRIMARY use case for the gyroscope sensor integration.
     *
     * Approximate particle count: 30–100.
     */
    SNOWFLAKES,

    /**
     * Atmospheric fog/haze wisps.
     * Visual: Wide, translucent horizontal gradient bands (200–400dp wide).
     * Density: 3–6 wisps on screen simultaneously.
     * Speed: Very slow — 10–30dp/s horizontal drift.
     * Opacity: Inversely proportional to visibility (dense fog = more opaque wisps).
     * Gyroscope interaction: Subtle parallax depth on tilt.
     *
     * Approximate particle count: 3–6 (each wisp is a large gradient, not a point).
     */
    FOG_WISPS;

    /**
     * Whether this particle type requires the gyroscope sensor to be active.
     * Used by the sensor lifecycle manager to decide whether to register
     * the gyroscope listener on the current screen.
     */
    val requiresGyroscope: Boolean
        get() = when (this) {
            SNOWFLAKES -> true
            FOG_WISPS -> true
            RAIN_DROPS -> true  // Slight parallax
            RAIN_HEAVY -> true  // Slight parallax
            NONE -> false
        }

    /**
     * Whether this particle type uses Canvas-based rendering.
     * All active types do. NONE does not spawn a Canvas composable.
     */
    val requiresCanvas: Boolean
        get() = this != NONE

    /**
     * Suggested maximum particle count for a standard-density screen (~400dp width).
     * Scale linearly with actual screen width for larger devices.
     */
    val baseParticleCount: Int
        get() = when (this) {
            NONE -> 0
            RAIN_DROPS -> 60
            RAIN_HEAVY -> 120
            SNOWFLAKES -> 50
            FOG_WISPS -> 4
        }
}