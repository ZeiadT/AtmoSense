package iti.mad.atomsense.data.mapper

import iti.mad.atomsense.data.model.dto.OpenWeatherResponseDto
import iti.mad.atomsense.domain.entity.LocationInfo
import iti.mad.atomsense.domain.entity.TemperatureInfo
import iti.mad.atomsense.domain.entity.TimeContext
import iti.mad.atomsense.domain.entity.WeatherCondition
import iti.mad.atomsense.domain.entity.WeatherSnapshot
import iti.mad.atomsense.domain.entity.WindInfo

/**
 * Maps [OpenWeatherResponseDto] to domain model [WeatherSnapshot].
 *
 * DESIGN DECISIONS:
 *
 * 1. This mapper is a PURE FUNCTION — no side effects, no state, no injected
 *    dependencies. It is trivially unit-testable with hand-crafted DTOs.
 *
 * 2. Every nullable DTO field has a SAFE DEFAULT. The mapper NEVER throws on
 *    missing data. Instead, it degrades gracefully:
 *      - Missing temperature → 0 Kelvin (will display as -273°C, immediately obvious)
 *      - Missing wind        → WindInfo.CALM
 *      - Missing weather ID  → WeatherCondition.Clear (safest visual default)
 *
 * 3. The DOMINANCE HIERARCHY for selecting the primary WeatherCondition:
 *      Thunderstorm > Snow > Rain/Drizzle > Haze > Wind > Cloudy > Clear
 *    This ensures the most "dramatic" condition always wins for theming.
 *
 * 4. Unit conversions:
 *      - Temperature: Kelvin → Celsius (via TemperatureInfo.fromKelvin)
 *      - Wind speed:  m/s → km/h (× 3.6)
 *      - All other units are used as-is from the API.
 *
 * @see iti.mad.atomsense.domain.entity.WeatherCondition for condition semantics
 * @see iti.mad.atomsense.domain.mapper.WeatherThemeResolver for domain → visual mapping
 */
object WeatherMapper {

    /**
     * Converts a raw API response DTO into a fully-formed domain [WeatherSnapshot].
     *
     * @param dto The deserialized OpenWeatherMap API response.
     * @return A complete [WeatherSnapshot] ready for ViewModel consumption.
     */
    fun mapToDomain(dto: OpenWeatherResponseDto): WeatherSnapshot {
        val weatherId = dto.weather?.firstOrNull()?.id ?: 800
        val description = dto.weather?.firstOrNull()?.description ?: "unknown"
        val iconCode = dto.weather?.firstOrNull()?.icon ?: "01d"

        val windSpeedMs = dto.wind?.speed ?: 0f
        val windSpeedKmh = windSpeedMs * WindInfo.MS_TO_KMH
        val windGustMs = dto.wind?.gust
        val windGustKmh = windGustMs?.let { it * WindInfo.MS_TO_KMH }

        val rainIntensity = dto.rain?.oneHour ?: dto.rain?.threeHour?.let { it / 3f } ?: 0f
        val snowIntensity = dto.snow?.oneHour ?: dto.snow?.threeHour?.let { it / 3f } ?: 0f
        val cloudCoverage = dto.clouds?.all ?: 0
        val visibility = dto.visibility ?: 10000

        // ── Build domain sub-models ────────────────────────────────────

        val wind = WindInfo(
            speedKmh = windSpeedKmh,
            directionDegrees = (dto.wind?.deg ?: 0).coerceIn(0, 360),
            gustSpeedKmh = windGustKmh
        )

        val temperature = TemperatureInfo.fromKelvin(
            current = dto.main?.temp ?: 0f,
            feelsLike = dto.main?.feelsLike ?: 0f,
            min = dto.main?.tempMin ?: 0f,
            max = dto.main?.tempMax ?: 0f
        )

        val timeContext = TimeContext(
            currentEpochSeconds = dto.dt ?: 0L,
            sunriseEpochSeconds = dto.sys?.sunrise ?: 0L,
            sunsetEpochSeconds = dto.sys?.sunset ?: 1L,
            timezoneOffsetSeconds = dto.timezone ?: 0
        )

        val location = LocationInfo(
            id = dto.id ?: 0L,
            name = dto.name ?: "Unknown",
            countryCode = dto.sys?.country ?: "--",
            latitude = dto.coordinates?.latitude ?: 0.0,
            longitude = dto.coordinates?.longitude ?: 0.0
        )

        // ── Resolve primary condition via dominance hierarchy ──────────

        val condition = resolveCondition(
            weatherId = weatherId,
            rainIntensityMmPerHour = rainIntensity,
            snowIntensityMmPerHour = snowIntensity,
            windSpeedKmh = windSpeedKmh,
            cloudCoveragePercent = cloudCoverage,
            visibilityMeters = visibility
        )

        // ── Assemble aggregate root ────────────────────────────────────

        return WeatherSnapshot(
            condition = condition,
            temperature = temperature,
            wind = wind,
            timeContext = timeContext,
            location = location,
            humidityPercent = (dto.main?.humidity ?: 0).coerceIn(0, 100),
            pressureHpa = dto.main?.pressure ?: 1013,
            visibilityMeters = visibility.coerceIn(0, 100_000),
            cloudCoveragePercent = cloudCoverage.coerceIn(0, 100),
            seaLevelPressureHpa = dto.main?.seaLevel,
            groundLevelPressureHpa = dto.main?.groundLevel,
            description = description,
            iconCode = iconCode
        )
    }

    // ════════════════════════════════════════════════════════════════════
    // CONDITION RESOLUTION ENGINE
    // ════════════════════════════════════════════════════════════════════

    /**
     * Resolves the PRIMARY [WeatherCondition] from the OpenWeatherMap weather ID
     * and supplementary intensity data.
     *
     * The weather ID is the AUTHORITATIVE signal from the API. It determines the
     * condition FAMILY (thunderstorm, rain, snow, etc.). The intensity parameters
     * provide continuous granularity WITHIN that family.
     *
     * DOMINANCE HIERARCHY (highest priority first):
     *   1. Thunderstorm (2xx) — Always dominates. Lightning is the most dangerous.
     *   2. Snow (6xx)         — Significant impact on travel and visibility.
     *   3. Rain (5xx, 3xx)    — Drizzle (3xx) is normalized into Rain with low intensity.
     *   4. Haze/Fog (7xx)     — Visibility-reducing atmospheric conditions.
     *   5. Wind               — Selected ONLY when no precipitation/haze AND speed exceeds threshold.
     *   6. Cloudy (80x)       — Cloud coverage exceeds threshold, no other condition.
     *   7. Clear (800)        — Default fallback.
     *
     * @param weatherId OpenWeatherMap condition ID (first entry in the weather array).
     * @param rainIntensityMmPerHour Precipitation rate from `rain.1h` or derived from `rain.3h`.
     * @param snowIntensityMmPerHour Snow water equivalent from `snow.1h` or derived from `snow.3h`.
     * @param windSpeedKmh Wind speed in km/h (already converted from m/s).
     * @param cloudCoveragePercent Cloud coverage percentage [0–100].
     * @param visibilityMeters Horizontal visibility in meters.
     * @return The resolved primary [WeatherCondition].
     */
    fun resolveCondition(
        weatherId: Int,
        rainIntensityMmPerHour: Float,
        snowIntensityMmPerHour: Float,
        windSpeedKmh: Float,
        cloudCoveragePercent: Int,
        visibilityMeters: Int
    ): WeatherCondition {

        // ── Step 1: Classify by weather ID family ──────────────────────
        // The hundreds digit of the weather ID determines the family.
        // See: https://openweathermap.org/weather-conditions

        return when (weatherId) {

            // ── 2xx: Thunderstorm Group ────────────────────────────────
            // Always the highest priority condition.
            // Sub-codes carry associated rain info:
            //   200–202: Thunderstorm with rain (light/rain/heavy)
            //   210–212: Thunderstorm (light/thunderstorm/heavy)
            //   221:     Ragged thunderstorm
            //   230–232: Thunderstorm with drizzle (light/drizzle/heavy)
            in 200..232 -> {
                WeatherCondition.Thunderstorm(
                    rainIntensityMmPerHour = rainIntensityMmPerHour
                )
            }

            // ── 3xx: Drizzle Group ─────────────────────────────────────
            // Normalized into Rain with low intensity.
            // If the API provides rain.1h, use that. Otherwise, estimate
            // based on drizzle sub-code.
            //   300: Light intensity drizzle
            //   301: Drizzle
            //   302: Heavy intensity drizzle
            //   310: Light intensity drizzle rain
            //   311: Drizzle rain
            //   312: Heavy intensity drizzle rain
            //   313: Shower rain and drizzle
            //   314: Heavy shower rain and drizzle
            //   321: Shower drizzle
            in 300..321 -> {
                val effectiveIntensity = if (rainIntensityMmPerHour > 0f) {
                    rainIntensityMmPerHour
                } else {
                    estimateDrizzleIntensity(weatherId)
                }
                WeatherCondition.Rain(
                    intensityMmPerHour = effectiveIntensity
                )
            }

            // ── 5xx: Rain Group ────────────────────────────────────────
            //   500: Light rain
            //   501: Moderate rain
            //   502: Heavy intensity rain
            //   503: Very heavy rain
            //   504: Extreme rain
            //   511: Freezing rain
            //   520: Light intensity shower rain
            //   521: Shower rain
            //   522: Heavy intensity shower rain
            //   531: Ragged shower rain
            in 500..531 -> {
                val effectiveIntensity = if (rainIntensityMmPerHour > 0f) {
                    rainIntensityMmPerHour
                } else {
                    estimateRainIntensity(weatherId)
                }
                WeatherCondition.Rain(
                    intensityMmPerHour = effectiveIntensity
                )
            }

            // ── 6xx: Snow Group ────────────────────────────────────────
            //   600: Light snow
            //   601: Snow
            //   602: Heavy snow
            //   611: Sleet
            //   612: Light shower sleet
            //   613: Shower sleet
            //   615: Light rain and snow
            //   616: Rain and snow
            //   620: Light shower snow
            //   621: Shower snow
            //   622: Heavy shower snow
            in 600..622 -> {
                val effectiveIntensity = if (snowIntensityMmPerHour > 0f) {
                    snowIntensityMmPerHour
                } else {
                    estimateSnowIntensity(weatherId)
                }
                WeatherCondition.Snow(
                    intensityMmPerHour = effectiveIntensity
                )
            }

            // ── 7xx: Atmosphere Group ──────────────────────────────────
            //   701: Mist
            //   711: Smoke
            //   721: Haze
            //   731: Sand/Dust whirls
            //   741: Fog
            //   751: Sand
            //   761: Dust
            //   762: Volcanic ash
            //   771: Squall
            //   781: Tornado
            in 700..781 -> {
                // Special case: Squall (771) and Tornado (781) are better
                // represented as extreme wind conditions.
                when (weatherId) {
                    771 -> WeatherCondition.Wind(
                        speedKmh = windSpeedKmh.coerceAtLeast(80f)
                    )

                    781 -> WeatherCondition.Wind(
                        speedKmh = windSpeedKmh.coerceAtLeast(120f)
                    )

                    else -> WeatherCondition.Haze(
                        visibilityMeters = visibilityMeters
                    )
                }
            }

            // ── 800: Clear Sky ─────────────────────────────────────────
            800 -> {
                // Even though the API says "clear," if wind is dominant,
                // promote it to Wind condition.
                if (windSpeedKmh >= WeatherCondition.WIND_DOMINANCE_THRESHOLD_KMH) {
                    WeatherCondition.Wind(speedKmh = windSpeedKmh)
                } else {
                    WeatherCondition.Clear
                }
            }

            // ── 80x: Clouds Group ──────────────────────────────────────
            //   801: Few clouds (11–25%)
            //   802: Scattered clouds (25–50%)
            //   803: Broken clouds (51–84%)
            //   804: Overcast clouds (85–100%)
            in 801..804 -> {
                // Wind can dominate over clouds
                if (windSpeedKmh >= WeatherCondition.WIND_DOMINANCE_THRESHOLD_KMH) {
                    WeatherCondition.Wind(speedKmh = windSpeedKmh)
                } else if (cloudCoveragePercent >= WeatherCondition.CLOUDY_THRESHOLD_PERCENT) {
                    WeatherCondition.Cloudy(coveragePercent = cloudCoveragePercent)
                } else {
                    // Thin cloud cover doesn't visually register as "cloudy"
                    WeatherCondition.Clear
                }
            }

            // ── Unknown / Fallback ─────────────────────────────────────
            else -> {
                // Safety net: unknown weather IDs default to Clear.
                // This is a LOG-worthy event in production (via Timber/analytics).
                WeatherCondition.Clear
            }
        }
    }

    // ════════════════════════════════════════════════════════════════════
    // INTENSITY ESTIMATION FALLBACKS
    // ════════════════════════════════════════════════════════════════════
    // These are used ONLY when the API does not provide rain.1h / snow.1h.
    // The estimates are based on the OpenWeatherMap documentation's typical
    // ranges for each sub-code.

    /**
     * Estimates drizzle intensity when `rain.1h` is missing.
     * Drizzle rates are typically 0.1–1.0 mm/h.
     */
    private fun estimateDrizzleIntensity(weatherId: Int): Float {
        return when (weatherId) {
            300 -> 0.2f     // Light intensity drizzle
            301 -> 0.5f     // Drizzle
            302 -> 1.0f     // Heavy intensity drizzle
            310 -> 0.3f     // Light intensity drizzle rain
            311 -> 0.6f     // Drizzle rain
            312 -> 1.2f     // Heavy intensity drizzle rain
            313 -> 0.8f     // Shower rain and drizzle
            314 -> 1.5f     // Heavy shower rain and drizzle
            321 -> 0.4f     // Shower drizzle
            else -> 0.5f    // Safe default
        }
    }

    /**
     * Estimates rain intensity when `rain.1h` is missing.
     * Based on standard meteorological classifications.
     */
    private fun estimateRainIntensity(weatherId: Int): Float {
        return when (weatherId) {
            500 -> 1.0f     // Light rain
            501 -> 4.0f     // Moderate rain
            502 -> 10.0f    // Heavy intensity rain
            503 -> 25.0f    // Very heavy rain
            504 -> 50.0f    // Extreme rain
            511 -> 3.0f     // Freezing rain
            520 -> 2.0f     // Light intensity shower rain
            521 -> 5.0f     // Shower rain
            522 -> 15.0f    // Heavy intensity shower rain
            531 -> 8.0f     // Ragged shower rain
            else -> 4.0f    // Safe moderate default
        }
    }

    /**
     * Estimates snow intensity when `snow.1h` is missing.
     * Snow water equivalent is typically lower than rain rates.
     */
    private fun estimateSnowIntensity(weatherId: Int): Float {
        return when (weatherId) {
            600 -> 0.5f     // Light snow
            601 -> 1.5f     // Snow
            602 -> 4.0f     // Heavy snow
            611 -> 1.0f     // Sleet
            612 -> 0.5f     // Light shower sleet
            613 -> 1.5f     // Shower sleet
            615 -> 0.3f     // Light rain and snow
            616 -> 1.0f     // Rain and snow
            620 -> 0.5f     // Light shower snow
            621 -> 2.0f     // Shower snow
            622 -> 4.5f     // Heavy shower snow
            else -> 1.5f    // Safe moderate default
        }
    }
}