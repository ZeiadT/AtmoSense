package iti.mad.atomsense.domain.entity

/**
 * Encapsulates time-of-day context for a specific location.
 *
 * This model drives the SECOND axis of the AtomSense dual-axis theme system:
 *   Axis 1: WeatherCondition → determines palette mood (sunny, rainy, etc.)
 *   Axis 2: TimeContext       → determines day/night variant of that palette
 *
 * DESIGN DECISIONS:
 *
 * 1. Uses raw Unix epoch seconds and timezone offset — NO java.time, NO kotlinx-datetime.
 *    This ensures the domain model has ZERO platform dependencies and compiles as
 *    a pure Kotlin module without Android desugaring.
 *
 * 2. [isDaylight] compares epoch seconds directly (not hours) for precise accuracy.
 *    Hour-based comparison would incorrectly classify 6:30 AM as "daylight" if
 *    sunrise is at 6:50 AM because both share hour 6.
 *
 * 3. This class is the INPUT to [WeatherThemeResolver.resolve()].
 *    It must NEVER import any Compose, Android, or presentation-layer class.
 *
 * Example from the OpenWeatherMap API response:
 * ```json
 * {
 *   "dt": 1726660758,
 *   "sys": { "sunrise": 1726636384, "sunset": 1726680975 },
 *   "timezone": 7200
 * }
 * ```
 * Mapped as:
 * ```kotlin
 * TimeContext(
 *     currentEpochSeconds = 1726660758,
 *     sunriseEpochSeconds = 1726636384,
 *     sunsetEpochSeconds  = 1726680975,
 *     timezoneOffsetSeconds = 7200
 * )
 * ```
 */
data class TimeContext(

    /**
     * Unix epoch timestamp (seconds) of the weather observation.
     * Source: `dt` field in the API response.
     */
    val currentEpochSeconds: Long,

    /**
     * Unix epoch timestamp (seconds) of today's sunrise at the location.
     * Source: `sys.sunrise` field in the API response.
     */
    val sunriseEpochSeconds: Long,

    /**
     * Unix epoch timestamp (seconds) of today's sunset at the location.
     * Source: `sys.sunset` field in the API response.
     */
    val sunsetEpochSeconds: Long,

    /**
     * UTC offset in seconds for the location's timezone.
     * Source: `timezone` field in the API response.
     * Example: UTC+2 = 7200, UTC-5 = -18000
     */
    val timezoneOffsetSeconds: Int
) {
    init {
        require(sunriseEpochSeconds < sunsetEpochSeconds) {
            "Sunrise ($sunriseEpochSeconds) must precede sunset ($sunsetEpochSeconds)"
        }
    }

    // ── Computed Properties ────────────────────────────────────────────

    /**
     * Whether the current time falls between sunrise and sunset.
     * Uses direct epoch comparison for precise accuracy (not hour-based).
     *
     * This is the PRIMARY input for selecting Day vs. Night color palettes
     * in [iti.mad.atomsense.domain.mapper.WeatherThemeResolver].
     */
    val isDaylight: Boolean
        get() = currentEpochSeconds in sunriseEpochSeconds..sunsetEpochSeconds

    /**
     * Whether it is currently nighttime (inverse of [isDaylight]).
     * Provided for readability at call sites.
     */
    val isNight: Boolean
        get() = !isDaylight

    /**
     * Current local hour (0–23) at the observed location.
     *
     * Calculation: Convert epoch to local time by adding timezone offset,
     * then extract the hour component via modular arithmetic.
     *
     * Note: Handles negative timezone offsets correctly because Kotlin's
     * `mod` operator always returns a non-negative result for positive divisors
     * when using `floorMod` pattern.
     */
    val localHour: Int
        get() {
            val localEpoch = currentEpochSeconds + timezoneOffsetSeconds
            return ((localEpoch % SECONDS_PER_DAY + SECONDS_PER_DAY) % SECONDS_PER_DAY / SECONDS_PER_HOUR).toInt()
        }

    /**
     * Current local minute (0–59) at the observed location.
     */
    val localMinute: Int
        get() {
            val localEpoch = currentEpochSeconds + timezoneOffsetSeconds
            val secondsIntoDay = (localEpoch % SECONDS_PER_DAY + SECONDS_PER_DAY) % SECONDS_PER_DAY
            return ((secondsIntoDay % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE).toInt()
        }

    /**
     * Local hour of sunrise (0–23) at the observed location.
     */
    val sunriseLocalHour: Int
        get() {
            val localEpoch = sunriseEpochSeconds + timezoneOffsetSeconds
            return ((localEpoch % SECONDS_PER_DAY + SECONDS_PER_DAY) % SECONDS_PER_DAY / SECONDS_PER_HOUR).toInt()
        }

    /**
     * Local hour of sunset (0–23) at the observed location.
     */
    val sunsetLocalHour: Int
        get() {
            val localEpoch = sunsetEpochSeconds + timezoneOffsetSeconds
            return ((localEpoch % SECONDS_PER_DAY + SECONDS_PER_DAY) % SECONDS_PER_DAY / SECONDS_PER_HOUR).toInt()
        }

    /**
     * Fractional progress through the daylight period [0.0, 1.0].
     * 0.0 = sunrise, 0.5 = solar noon, 1.0 = sunset.
     *
     * Returns -1.0 if currently nighttime (no meaningful daylight progress).
     *
     * Useful for:
     *   - Gradually shifting background gradient warmth through the day
     *   - Adjusting ambient animation intensity (lazier at dusk)
     */
    val daylightProgress: Float
        get() {
            if (isNight) return -1f
            val totalDaylight = (sunsetEpochSeconds - sunriseEpochSeconds).toFloat()
            if (totalDaylight <= 0f) return -1f
            return ((currentEpochSeconds - sunriseEpochSeconds).toFloat() / totalDaylight)
                .coerceIn(0f, 1f)
        }

    /**
     * Whether we are in the "golden hour" — roughly 30 minutes after sunrise
     * or 30 minutes before sunset. Useful for warm-tint overlays.
     */
    val isGoldenHour: Boolean
        get() {
            val afterSunrise = currentEpochSeconds - sunriseEpochSeconds
            val beforeSunset = sunsetEpochSeconds - currentEpochSeconds
            return (afterSunrise in 0..GOLDEN_HOUR_DURATION_SECONDS) ||
                    (beforeSunset in 0..GOLDEN_HOUR_DURATION_SECONDS)
        }

    /**
     * Whether we are in the "blue hour" — roughly 20 minutes before sunrise
     * or 20 minutes after sunset. Useful for cool-tint overlays.
     */
    val isBlueHour: Boolean
        get() {
            val beforeSunrise = sunriseEpochSeconds - currentEpochSeconds
            val afterSunset = currentEpochSeconds - sunsetEpochSeconds
            return (beforeSunrise in 0..BLUE_HOUR_DURATION_SECONDS) ||
                    (afterSunset in 0..BLUE_HOUR_DURATION_SECONDS)
        }

    /**
     * Human-readable local time string "HH:MM" (24-hour format).
     * Pure string formatting — no java.time dependency.
     */
    val formattedLocalTime: String
        get() = "${localHour.toString().padStart(2, '0')}:${localMinute.toString().padStart(2, '0')}"

    companion object {
        private const val SECONDS_PER_MINUTE = 60L
        private const val SECONDS_PER_HOUR = 3600L
        private const val SECONDS_PER_DAY = 86400L
        private const val GOLDEN_HOUR_DURATION_SECONDS = 1800L  // 30 minutes
        private const val BLUE_HOUR_DURATION_SECONDS = 1200L    // 20 minutes
    }
}