package iti.mad.atomsense.domain.entity

/**
 * Aggregate domain model for the 5-day weather forecast.
 *
 * The OpenWeatherMap free tier returns 40 data points at 3-hour intervals.
 * This model provides BOTH raw intervals AND pre-aggregated daily summaries
 * for the "Parallax 5-Day Forecast Scroll" UI component.
 *
 * DESIGN DECISIONS:
 *
 * 1. [hourlyIntervals] contains the raw 3-hour data points. Used for
 *    detailed hourly views and charts.
 *
 * 2. [dailySummaries] is pre-computed by the mapper. Each day is represented
 *    by its most "representative" condition and min/max temperatures.
 *    This avoids redundant aggregation logic in the ViewModel.
 *
 * 3. [location] is extracted from the `city` object in the API response.
 *    It's shared across all intervals — NOT duplicated per item.
 *
 * 4. This is the domain model returned by [WeatherRepository.getForecast()].
 */
data class ForecastInfo(

    /** Geographic location for this forecast. Shared across all intervals. */
    val location: LocationInfo,

    /** Timezone offset in seconds (from API `city.timezone`). */
    val timezoneOffsetSeconds: Int,

    /** All 3-hour forecast intervals (typically 40 items = 5 days × 8 per day). */
    val hourlyIntervals: List<ForecastInterval>,

    /** Pre-aggregated daily summaries for the 5-day forecast scroll. */
    val dailySummaries: List<DailySummary>
)

/**
 * A single 3-hour forecast interval.
 *
 * Structurally similar to [WeatherSnapshot] but carries additional forecast-specific
 * fields like [precipitationProbability] and lacks real-time sensor data.
 */
data class ForecastInterval(

    /** Unix epoch timestamp (seconds) for this forecast interval. */
    val epochSeconds: Long,

    /** Primary weather condition for this interval. */
    val condition: WeatherCondition,

    /** Temperature data for this interval. */
    val temperature: TemperatureInfo,

    /** Wind data for this interval. */
    val wind: WindInfo,

    /** Relative humidity percentage [0–100]. */
    val humidityPercent: Int,

    /** Atmospheric pressure in hPa. */
    val pressureHpa: Int,

    /** Cloud coverage percentage [0–100]. */
    val cloudCoveragePercent: Int,

    /** Horizontal visibility in meters. */
    val visibilityMeters: Int,

    /** Probability of precipitation [0.0–1.0]. OWM field: `pop`. */
    val precipitationProbability: Float,

    /** Part of day: true = day, false = night. OWM field: `sys.pod`. */
    val isDaytime: Boolean,

    /** Human-readable weather description. */
    val description: String,

    /** OWM icon code (e.g., "10d"). */
    val iconCode: String,

    /**
     * Human-readable date-time string from API: "2024-09-18 12:00:00"
     * Kept as raw string because we parse it in the presentation layer
     * using the device locale for display formatting.
     */
    val dateTimeText: String
) {
    /**
     * Local hour (0–23) computed from epoch + timezone offset.
     * Used for grouping intervals into daily buckets.
     */
    fun localHour(timezoneOffsetSeconds: Int): Int {
        val localEpoch = epochSeconds + timezoneOffsetSeconds
        return ((localEpoch % 86400 + 86400) % 86400 / 3600).toInt()
    }

    /**
     * Local day-of-year identifier for grouping.
     * Returns the number of days since Unix epoch, adjusted for timezone.
     */
    fun localDayIndex(timezoneOffsetSeconds: Int): Long {
        return (epochSeconds + timezoneOffsetSeconds) / 86400
    }
}

/**
 * Aggregated daily weather summary for the 5-day forecast scroll.
 *
 * Each summary represents one calendar day and is displayed as a single
 * card in the parallax horizontal scroll component.
 */
data class DailySummary(

    /** Representative epoch for this day (typically noon local time). */
    val epochSeconds: Long,

    /** Day-of-week index (1=Monday, 7=Sunday) for display labels. */
    val dayOfWeek: Int,

    /**
     * Human-readable date label (e.g., "2024-09-18").
     * Extracted from the first interval's [dateTimeText] for this day.
     */
    val dateLabel: String,

    /** Minimum temperature across all intervals in this day. */
    val minTempCelsius: Float,

    /** Maximum temperature across all intervals in this day. */
    val maxTempCelsius: Float,

    /** Rounded display values for the Odometer animation. */
    val displayMinCelsius: Int,
    val displayMaxCelsius: Int,
    val displayMinFahrenheit: Int,
    val displayMaxFahrenheit: Int,

    /**
     * The DOMINANT weather condition for this day.
     * Selected by severity hierarchy from all intervals:
     *   Thunderstorm > Snow > Rain > Haze > Wind > Cloudy > Clear
     */
    val dominantCondition: WeatherCondition,

    /** Average humidity across all intervals. */
    val avgHumidityPercent: Int,

    /** Maximum wind speed across all intervals. */
    val maxWindSpeedKmh: Float,

    /** Maximum precipitation probability across all intervals. */
    val maxPrecipitationProbability: Float,

    /** Representative icon code for this day (from the dominant condition interval). */
    val iconCode: String,

    /** Representative description (from the dominant condition interval). */
    val description: String
)