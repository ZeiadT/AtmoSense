package iti.mad.atomsense.data.mapper

import iti.mad.atomsense.data.model.dto.ForecastItemDto
import iti.mad.atomsense.data.model.dto.ForecastResponseDto
import iti.mad.atomsense.domain.entity.DailySummary
import iti.mad.atomsense.domain.entity.ForecastInfo
import iti.mad.atomsense.domain.entity.ForecastInterval
import iti.mad.atomsense.domain.entity.LocationInfo
import iti.mad.atomsense.domain.entity.TemperatureInfo
import iti.mad.atomsense.domain.entity.WeatherCondition
import iti.mad.atomsense.domain.entity.WindInfo

/**
 * Maps [ForecastResponseDto] to domain model [ForecastInfo].
 *
 * RESPONSIBILITIES:
 *   1. Convert each 3-hour interval DTO to a [ForecastInterval].
 *   2. Aggregate intervals into [DailySummary] objects for the 5-day scroll.
 *   3. Apply the same DOMINANCE HIERARCHY used in [WeatherMapper] for
 *      selecting the representative condition per day.
 *
 * Reuses [WeatherMapper]'s internal condition resolution logic where possible.
 * All functions are PURE — no state, no side effects, fully testable.
 */
object ForecastMapper {

    /**
     * Converts the full forecast API response into a domain [ForecastInfo].
     */
    fun mapToDomain(dto: ForecastResponseDto): ForecastInfo {
        val timezoneOffset = dto.city?.timezone ?: 0

        val location = LocationInfo(
            id = dto.city?.id ?: 0L,
            name = dto.city?.name ?: "Unknown",
            countryCode = dto.city?.country ?: "--",
            latitude = dto.city?.coord?.latitude ?: 0.0,
            longitude = dto.city?.coord?.longitude ?: 0.0
        )

        val intervals = dto.list?.map { item ->
            mapInterval(item, timezoneOffset)
        } ?: emptyList()

        val dailySummaries = aggregateDailySummaries(intervals, timezoneOffset)

        return ForecastInfo(
            location = location,
            timezoneOffsetSeconds = timezoneOffset,
            hourlyIntervals = intervals,
            dailySummaries = dailySummaries
        )
    }

    // ════════════════════════════════════════════════════════════════════
    // INTERVAL MAPPING
    // ════════════════════════════════════════════════════════════════════

    /**
     * Maps a single 3-hour forecast item DTO to a domain [ForecastInterval].
     */
    private fun mapInterval(
        item: ForecastItemDto,
        timezoneOffset: Int
    ): ForecastInterval {
        val weatherId = item.weather?.firstOrNull()?.id ?: 800
        val windSpeedMs = item.wind?.speed ?: 0f
        val windSpeedKmh = windSpeedMs * WindInfo.MS_TO_KMH
        val gustMs = item.wind?.gust
        val gustKmh = gustMs?.let { it * WindInfo.MS_TO_KMH }

        // Forecast uses 3h precipitation buckets — normalize to per-hour
        val rainIntensityPerHour = item.rain?.threeHour?.let { it / 3f }
            ?: item.rain?.oneHour
            ?: 0f
        val snowIntensityPerHour = item.snow?.threeHour?.let { it / 3f }
            ?: item.snow?.oneHour
            ?: 0f
        val cloudCoverage = item.clouds?.all ?: 0
        val visibility = item.visibility ?: 10000

        val condition = WeatherMapper.resolveCondition(
            weatherId = weatherId,
            rainIntensityMmPerHour = rainIntensityPerHour,
            snowIntensityMmPerHour = snowIntensityPerHour,
            windSpeedKmh = windSpeedKmh,
            cloudCoveragePercent = cloudCoverage,
            visibilityMeters = visibility
        )

        val temperature = TemperatureInfo.fromKelvin(
            current = item.main?.temp ?: 0f,
            feelsLike = item.main?.feelsLike ?: 0f,
            min = item.main?.tempMin ?: 0f,
            max = item.main?.tempMax ?: 0f
        )

        val wind = WindInfo(
            speedKmh = windSpeedKmh,
            directionDegrees = (item.wind?.deg ?: 0).coerceIn(0, 360),
            gustSpeedKmh = gustKmh
        )

        return ForecastInterval(
            epochSeconds = item.dt ?: 0L,
            condition = condition,
            temperature = temperature,
            wind = wind,
            humidityPercent = (item.main?.humidity ?: 0).coerceIn(0, 100),
            pressureHpa = item.main?.pressure ?: 1013,
            cloudCoveragePercent = cloudCoverage.coerceIn(0, 100),
            visibilityMeters = visibility.coerceIn(0, 100_000),
            precipitationProbability = (item.pop ?: 0f).coerceIn(0f, 1f),
            isDaytime = item.sys?.pod == "d",
            description = item.weather?.firstOrNull()?.description ?: "unknown",
            iconCode = item.weather?.firstOrNull()?.icon ?: "01d",
            dateTimeText = item.dtTxt ?: ""
        )
    }

    // ════════════════════════════════════════════════════════════════════
    // DAILY AGGREGATION
    // ════════════════════════════════════════════════════════════════════

    /**
     * Groups [ForecastInterval] items by local calendar day and computes
     * aggregated [DailySummary] for each day.
     *
     * Aggregation rules:
     *   - Temperature: min of all mins, max of all maxes
     *   - Condition: DOMINANT condition across all intervals (severity hierarchy)
     *   - Humidity: average across all intervals
     *   - Wind: maximum speed across all intervals
     *   - Precipitation: maximum probability across all intervals
     *   - Icon/Description: from the interval with the dominant condition
     */
    private fun aggregateDailySummaries(
        intervals: List<ForecastInterval>,
        timezoneOffset: Int
    ): List<DailySummary> {
        if (intervals.isEmpty()) return emptyList()

        // Group intervals by local day index
        val dailyGroups = intervals.groupBy { it.localDayIndex(timezoneOffset) }

        return dailyGroups.map { (_, dayIntervals) ->
            aggregateDay(dayIntervals, timezoneOffset)
        }.sortedBy { it.epochSeconds }
    }

    /**
     * Aggregates a list of intervals belonging to the same calendar day.
     */
    private fun aggregateDay(
        intervals: List<ForecastInterval>,
        timezoneOffset: Int
    ): DailySummary {
        require(intervals.isNotEmpty()) { "Cannot aggregate empty interval list" }

        // Temperature extremes
        val minTemp = intervals.minOf { it.temperature.minCelsius }
        val maxTemp = intervals.maxOf { it.temperature.maxCelsius }

        // Select dominant condition via severity ranking
        val dominantInterval = intervals.maxByOrNull { conditionSeverity(it.condition) }
            ?: intervals.first()

        // Use the middle interval as the representative timestamp
        val representativeInterval = intervals[intervals.size / 2]
        val representativeEpoch = representativeInterval.epochSeconds

        // Compute day of week (0=Thursday for epoch, 1=Mon..7=Sun ISO)
        val localEpoch = representativeEpoch + timezoneOffset
        // Days since epoch (Jan 1 1970 = Thursday = day 4)
        val daysSinceEpoch = localEpoch / 86400
        // ISO day of week: 1=Mon, 7=Sun
        val dayOfWeek = ((daysSinceEpoch + 3) % 7 + 1).toInt()

        // Date label extracted from dtTxt: "2024-09-18 12:00:00" → "2024-09-18"
        val dateLabel = intervals.first().dateTimeText.split(" ").firstOrNull() ?: ""

        val minFahrenheit = minTemp * 9f / 5f + 32f
        val maxFahrenheit = maxTemp * 9f / 5f + 32f

        return DailySummary(
            epochSeconds = representativeEpoch,
            dayOfWeek = dayOfWeek.coerceIn(1, 7),
            dateLabel = dateLabel,
            minTempCelsius = minTemp,
            maxTempCelsius = maxTemp,
            displayMinCelsius = kotlin.math.round(minTemp).toInt(),
            displayMaxCelsius = kotlin.math.round(maxTemp).toInt(),
            displayMinFahrenheit = kotlin.math.round(minFahrenheit).toInt(),
            displayMaxFahrenheit = kotlin.math.round(maxFahrenheit).toInt(),
            dominantCondition = dominantInterval.condition,
            avgHumidityPercent = intervals.map { it.humidityPercent }.average().toInt(),
            maxWindSpeedKmh = intervals.maxOf { it.wind.speedKmh },
            maxPrecipitationProbability = intervals.maxOf { it.precipitationProbability },
            iconCode = dominantInterval.iconCode,
            description = dominantInterval.description
        )
    }

    /**
     * Returns a numeric severity score for the DOMINANCE HIERARCHY.
     * Higher score = more "dramatic" = wins as the day's representative condition.
     *
     * Thunderstorm > Snow > Rain > Haze > Wind > Cloudy > Clear
     */
    private fun conditionSeverity(condition: WeatherCondition): Int {
        return when (condition) {
            is WeatherCondition.Thunderstorm -> 700
            is WeatherCondition.Snow -> {
                600 + (condition.intensityMmPerHour * 10).toInt()
            }
            is WeatherCondition.Rain -> {
                500 + (condition.intensityMmPerHour * 10).toInt()
            }
            is WeatherCondition.Haze -> {
                400 + ((10000 - condition.visibilityMeters) / 100)
            }
            is WeatherCondition.Wind -> {
                300 + condition.speedKmh.toInt()
            }
            is WeatherCondition.Cloudy -> {
                200 + condition.coveragePercent
            }
            is WeatherCondition.Clear -> 100
        }
    }
}