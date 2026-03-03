package iti.mad.atomsense.domain.entity

/**
 * Represents the PRIMARY atmospheric weather condition at a given location.
 *
 * DESIGN DECISIONS:
 *
 * 1. This is a SEALED INTERFACE, not an enum, because several variants carry
 *    continuous intensity/speed parameters that influence both the theme resolver
 *    (color palette selection) and animation parameters (particle density, fan RPM).
 *
 * 2. Each variant maps to a family of OpenWeatherMap condition IDs (2xx, 3xx, 5xx, etc.).
 *    The mapping logic lives in [com.atomsense.data.mapper.WeatherMapper] — NOT here.
 *    This class has ZERO knowledge of any API schema.
 *
 * 3. Only ONE condition is "active" at a time for theming purposes. When multiple
 *    conditions co-exist (e.g., rain + wind), the [WeatherMapper] applies a
 *    DOMINANCE HIERARCHY to select the primary:
 *      Thunderstorm > Snow > Rain > Haze > Wind > Cloudy > Clear
 *
 * 4. Wind data is ALWAYS available separately via [WindInfo] in [WeatherSnapshot],
 *    regardless of the primary condition. The [Wind] variant here is used ONLY when
 *    wind is the DOMINANT weather feature (no precipitation, high speed).
 *
 * 5. This class lives in the domain layer. It must NEVER import:
 *    - androidx.compose.*
 *    - android.*
 *    - Any Retrofit/Gson/Moshi annotation
 *    - Any color, shape, or animation reference
 *
 * @see iti.mad.atomsense.domain.mapper.WeatherThemeResolver for domain → visual mapping
 * @see iti.mad.atomsense.data.mapper.WeatherMapper for API → domain mapping
 */

sealed interface WeatherCondition {

    // ── Clear Sky ──────────────────────────────────────────────────────
    /**
     * Clear sky with no significant cloud cover.
     * OpenWeatherMap ID: 800
     *
     * Carries no intensity parameter — clear is binary.
     */
    data object Clear : WeatherCondition

    // ── Cloudy / Overcast ──────────────────────────────────────────────
    /**
     * Significant cloud cover without precipitation.
     * OpenWeatherMap IDs: 801–804
     *
     * @param coveragePercent Cloud coverage percentage [0–100].
     *   Used to modulate background opacity/gradient density in the theme.
     *   - 801 "few clouds":        11–25%
     *   - 802 "scattered clouds":  25–50%
     *   - 803 "broken clouds":     51–84%
     *   - 804 "overcast clouds":   85–100%
     */
    data class Cloudy(
        val coveragePercent: Int
    ) : WeatherCondition {
        init {
            require(coveragePercent in 0..100) {
                "Cloud coverage must be 0–100, got $coveragePercent"
            }
        }
    }

    // ── Rain ───────────────────────────────────────────────────────────
    /**
     * Rainfall including drizzle (light rain).
     * OpenWeatherMap IDs: 300–321 (drizzle), 500–531 (rain)
     *
     * Drizzle is normalized into this variant with appropriately low intensity.
     *
     * @param intensityMmPerHour Precipitation rate in mm/hour.
     *   Source: `rain.1h` field in the API response.
     *   - Light:    0.0 – 2.5 mm/h
     *   - Moderate: 2.5 – 7.5 mm/h
     *   - Heavy:    7.5 – 50  mm/h  (Note: >7.5 triggers thunderstorm palette
     *                                  in WeatherThemeResolver even without lightning)
     *   - Violent:  > 50 mm/h
     */
    data class Rain(
        val intensityMmPerHour: Float
    ) : WeatherCondition {
        init {
            require(intensityMmPerHour >= 0f) {
                "Rain intensity cannot be negative, got $intensityMmPerHour"
            }
        }

        val isLight: Boolean get() = intensityMmPerHour < 2.5f
        val isModerate: Boolean get() = intensityMmPerHour in 2.5f..7.5f
        val isHeavy: Boolean get() = intensityMmPerHour > 7.5f
    }

    // ── Snow ───────────────────────────────────────────────────────────
    /**
     * Snowfall of any intensity.
     * OpenWeatherMap IDs: 600–622
     *
     * @param intensityMmPerHour Snow water equivalent in mm/hour.
     *   Source: `snow.1h` field in the API response.
     *   - Light:    0.0 – 1.0 mm/h
     *   - Moderate: 1.0 – 3.0 mm/h
     *   - Heavy:    > 3.0 mm/h
     */
    data class Snow(
        val intensityMmPerHour: Float
    ) : WeatherCondition {
        init {
            require(intensityMmPerHour >= 0f) {
                "Snow intensity cannot be negative, got $intensityMmPerHour"
            }
        }

        val isLight: Boolean get() = intensityMmPerHour < 1.0f
        val isModerate: Boolean get() = intensityMmPerHour in 1.0f..3.0f
        val isHeavy: Boolean get() = intensityMmPerHour > 3.0f
    }

    // ── Wind ───────────────────────────────────────────────────────────
    /**
     * Dominant wind condition (used ONLY when wind is the primary feature).
     * This variant is selected by the mapper when:
     *   - No precipitation is occurring
     *   - Cloud coverage is below the "overcast" threshold
     *   - Wind speed exceeds [WIND_DOMINANCE_THRESHOLD_KMH]
     *
     * IMPORTANT: Wind data for the fan animation is ALWAYS available via
     * [WindInfo] in [WeatherSnapshot], regardless of whether this variant is active.
     *
     * @param speedKmh Wind speed in kilometers per hour.
     *   Source: Converted from `wind.speed` (m/s) in the API response.
     */
    data class Wind(
        val speedKmh: Float
    ) : WeatherCondition {
        init {
            require(speedKmh >= 0f) {
                "Wind speed cannot be negative, got $speedKmh"
            }
        }

        val isBreeze: Boolean get() = speedKmh < 20f
        val isStrong: Boolean get() = speedKmh in 20f..50f
        val isGale: Boolean get() = speedKmh > 50f
    }

    // ── Thunderstorm ───────────────────────────────────────────────────
    /**
     * Thunderstorm with lightning. May or may not include rain/snow.
     * OpenWeatherMap IDs: 200–232
     *
     * @param rainIntensityMmPerHour Associated rainfall rate.
     *   May be 0 if thunderstorm is dry (rare but possible in arid climates).
     */
    data class Thunderstorm(
        val rainIntensityMmPerHour: Float = 0f
    ) : WeatherCondition {
        init {
            require(rainIntensityMmPerHour >= 0f) {
                "Rain intensity cannot be negative, got $rainIntensityMmPerHour"
            }
        }
    }

    // ── Haze / Fog / Mist ──────────────────────────────────────────────
    /**
     * Reduced visibility atmospheric conditions.
     * OpenWeatherMap IDs: 701–781
     *   - 701: Mist
     *   - 711: Smoke
     *   - 721: Haze
     *   - 731: Sand/Dust whirls
     *   - 741: Fog
     *   - 751: Sand
     *   - 761: Dust
     *   - 762: Volcanic ash
     *   - 771: Squall
     *   - 781: Tornado
     *
     * @param visibilityMeters Horizontal visibility in meters.
     *   Source: `visibility` field in the API response.
     *   Lower values = denser fog = heavier FOG_WISPS particle effect.
     */
    data class Haze(
        val visibilityMeters: Int = 10000
    ) : WeatherCondition {
        init {
            require(visibilityMeters >= 0) {
                "Visibility cannot be negative, got $visibilityMeters"
            }
        }

        val isDense: Boolean get() = visibilityMeters < 1000
        val isModerate: Boolean get() = visibilityMeters in 1000..5000
        val isLight: Boolean get() = visibilityMeters > 5000
    }

    companion object {
        /**
         * Minimum wind speed (km/h) required for Wind to become the PRIMARY condition
         * when no precipitation or dramatic atmospheric condition is present.
         */
        const val WIND_DOMINANCE_THRESHOLD_KMH = 25f

        /**
         * Minimum cloud coverage (%) for Cloudy to be selected over Clear
         * when no other dominant condition exists.
         */
        const val CLOUDY_THRESHOLD_PERCENT = 30
    }
}