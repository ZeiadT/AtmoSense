package iti.mad.atomsense.domain.entity

/**
 * Wind measurement data, ALWAYS available in [WeatherSnapshot] regardless
 * of the primary [WeatherCondition].
 *
 * This separation is critical because the wind fan animation needs wind speed
 * data even when the primary condition is Rain, Snow, etc.
 *
 * All values are stored in metric units (km/h, degrees).
 * Conversion from API's m/s happens in [iti.mad.atomsense.data.mapper.WeatherMapper].
 *
 * @see iti.mad.atomsense.domain.mapper.WeatherThemeResolver.resolveWindFanRpm
 */

data class WindInfo(

    /**
     * Wind speed in kilometers per hour.
     * Source: Converted from `wind.speed` (m/s) × 3.6
     */
    val speedKmh: Float,

    /**
     * Wind direction in meteorological degrees (0° = North, 90° = East).
     * Source: `wind.deg` field in the API response.
     */
    val directionDegrees: Int,

    /**
     * Wind gust speed in kilometers per hour.
     * Source: Converted from `wind.gust` (m/s) × 3.6
     * Null if gust data is not available.
     */
    val gustSpeedKmh: Float? = null
) {
    init {
        require(speedKmh >= 0f) { "Wind speed cannot be negative, got $speedKmh" }
        require(directionDegrees in 0..360) { "Direction must be 0–360, got $directionDegrees" }
        gustSpeedKmh?.let {
            require(it >= 0f) { "Gust speed cannot be negative, got $it" }
        }
    }

    /**
     * Cardinal direction label derived from degrees.
     * Used for display: "NW", "SE", etc.
     */
    val cardinalDirection: String
        get() = when {
            directionDegrees < 23   -> "N"
            directionDegrees < 68   -> "NE"
            directionDegrees < 113  -> "E"
            directionDegrees < 158  -> "SE"
            directionDegrees < 203  -> "S"
            directionDegrees < 248  -> "SW"
            directionDegrees < 293  -> "W"
            directionDegrees < 338  -> "NW"
            else                    -> "N"
        }

    /**
     * Beaufort scale number (0–12) for general wind strength categorization.
     */
    val beaufortScale: Int
        get() = when {
            speedKmh < 2f    -> 0   // Calm
            speedKmh < 6f    -> 1   // Light air
            speedKmh < 12f   -> 2   // Light breeze
            speedKmh < 20f   -> 3   // Gentle breeze
            speedKmh < 29f   -> 4   // Moderate breeze
            speedKmh < 39f   -> 5   // Fresh breeze
            speedKmh < 50f   -> 6   // Strong breeze
            speedKmh < 62f   -> 7   // Near gale
            speedKmh < 75f   -> 8   // Gale
            speedKmh < 89f   -> 9   // Strong gale
            speedKmh < 103f  -> 10  // Storm
            speedKmh < 118f  -> 11  // Violent storm
            else             -> 12  // Hurricane
        }

    companion object {
        /** Conversion factor: multiply m/s by this to get km/h */
        const val MS_TO_KMH = 3.6f

        val CALM = WindInfo(speedKmh = 0f, directionDegrees = 0)
    }
}