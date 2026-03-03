package iti.mad.atomsense.domain.entity

/**
 * The complete weather observation for a single location at a single point in time.
 *
 * This is the AGGREGATE ROOT entity that the ViewModel exposes to the UI layer.
 * It bundles ALL data needed for rendering the entire main weather screen.
 *
 * INVARIANT: [condition] is the PRIMARY weather condition for theme selection.
 * [wind] is ALWAYS available regardless of [condition] for the fan animation.
 *
 * This class is what flows through the architecture:
 *   Repository → UseCase → ViewModel (as StateFlow<WeatherSnapshot>) → Composable
 */
data class WeatherSnapshot(

    /** Primary atmospheric condition driving theme palette selection. */
    val condition: WeatherCondition,

    /** Temperature data in Celsius (with Fahrenheit conversions available). */
    val temperature: TemperatureInfo,

    /** Wind data — always present, independent of [condition]. */
    val wind: WindInfo,

    /** Time-of-day context driving day/night palette axis. */
    val timeContext: TimeContext,

    /** Geographic location metadata. */
    val location: LocationInfo,

    /** Relative humidity percentage [0–100]. */
    val humidityPercent: Int,

    /** Atmospheric pressure in hPa (hectopascals). */
    val pressureHpa: Int,

    /** Horizontal visibility in meters. Max 10,000. */
    val visibilityMeters: Int,

    /** Cloud coverage percentage [0–100]. */
    val cloudCoveragePercent: Int,

    /** Atmospheric pressure at sea level in hPa. Null if unavailable. */
    val seaLevelPressureHpa: Int? = null,

    /** Atmospheric pressure at ground level in hPa. Null if unavailable. */
    val groundLevelPressureHpa: Int? = null,

    /** Short human-readable weather description (e.g., "moderate rain"). */
    val description: String,

    /** OpenWeatherMap icon code (e.g., "10d"). Last char: 'd'=day, 'n'=night. */
    val iconCode: String
) {
    init {
        require(humidityPercent in 0..100) { "Humidity must be 0–100, got $humidityPercent" }
        require(visibilityMeters in 0..100_000) { "Visibility out of range: $visibilityMeters" }
        require(cloudCoveragePercent in 0..100) { "Cloud coverage must be 0–100, got $cloudCoveragePercent" }
    }
}