package iti.mad.atomsense.domain.mapper

import iti.mad.atomsense.domain.entity.ParticleType
import iti.mad.atomsense.domain.entity.TimeContext
import iti.mad.atomsense.domain.entity.WeatherCondition
import iti.mad.atomsense.ui.theme.DayPalettes
import iti.mad.atomsense.ui.theme.NightPalettes
import iti.mad.atomsense.ui.theme.WeatherColorPalette

/**
 * WeatherThemeResolver — The BOUNDARY between domain and presentation.
 *
 * Input:  Pure domain models (WeatherCondition, TimeContext).
 * Output: Presentation-layer visual models (WeatherColorPalette, ParticleType, etc.).
 *
 * PURE FUNCTIONS ONLY. No side effects, no state, no injected dependencies.
 * Every function is deterministic and trivially unit-testable.
 *
 * Called by the ViewModel. NEVER called by domain layer code.
 */
object WeatherThemeResolver {

    /**
     * Resolves the complete [WeatherColorPalette] for the current weather + time.
     *
     * @param condition The primary domain weather condition.
     * @param timeContext The time-of-day context for day/night palette selection.
     * @return The fully-specified color palette for the composition tree.
     */
    fun resolve(
        condition: WeatherCondition,
        timeContext: TimeContext
    ): WeatherColorPalette {
        val isDay = timeContext.isDaylight

        return when (condition) {
            is WeatherCondition.Clear -> {
                if (isDay) DayPalettes.clear else NightPalettes.clear
            }

            is WeatherCondition.Cloudy -> {
                if (isDay) DayPalettes.cloudy else NightPalettes.cloudy
            }

            is WeatherCondition.Rain -> {
                // Heavy rain (>7.5mm/h) uses thunderstorm palette for visual drama
                if (condition.isHeavy) {
                    if (isDay) DayPalettes.thunderstorm else NightPalettes.thunderstorm
                } else {
                    if (isDay) DayPalettes.rainy else NightPalettes.rainy
                }
            }

            is WeatherCondition.Snow -> {
                if (isDay) DayPalettes.snowy else NightPalettes.snowy
            }

            is WeatherCondition.Wind -> {
                if (isDay) DayPalettes.windy else NightPalettes.windy
            }

            is WeatherCondition.Thunderstorm -> {
                if (isDay) DayPalettes.thunderstorm else NightPalettes.thunderstorm
            }

            is WeatherCondition.Haze -> {
                if (isDay) DayPalettes.haze else NightPalettes.haze
            }
        }
    }

    /**
     * Resolves the ambient animation speed multiplier.
     *
     * Controls global transition pacing:
     *   - Calm weather → slow, serene animations (0.5×)
     *   - Storms → rapid, urgent animations (up to 2.0×)
     *
     * @return A multiplier where 1.0f is normal speed. Range: [0.5f, 2.0f].
     */
    fun resolveAnimationSpeed(condition: WeatherCondition): Float {
        return when (condition) {
            is WeatherCondition.Clear -> 0.6f
            is WeatherCondition.Cloudy -> {
                // More cloud coverage = slightly slower, heavier feel
                0.7f + (condition.coveragePercent / 500f)
            }
            is WeatherCondition.Rain -> {
                // Scale with intensity: light rain is calm, heavy rain is urgent
                (0.8f + (condition.intensityMmPerHour / 10f)).coerceAtMost(2.0f)
            }
            is WeatherCondition.Snow -> {
                // Snow is always slow and peaceful
                (0.4f + (condition.intensityMmPerHour / 20f)).coerceAtMost(0.7f)
            }
            is WeatherCondition.Wind -> {
                // Scale with wind speed
                (0.9f + (condition.speedKmh / 50f)).coerceAtMost(1.8f)
            }
            is WeatherCondition.Thunderstorm -> {
                // Always intense
                (1.5f + (condition.rainIntensityMmPerHour / 30f)).coerceAtMost(2.0f)
            }
            is WeatherCondition.Haze -> {
                // Sluggish, murky
                if (condition.isDense) 0.3f else 0.5f
            }
        }
    }

    /**
     * Resolves the wind fan RPM from the current weather condition.
     *
     * The fan animation reads this value to set its rotation speed.
     * Below 2 km/h → 0 RPM (static icon, no infinite transition allocated).
     *
     * IMPORTANT: This uses wind speed from the [WeatherCondition.Wind] variant
     * when active. For all other conditions, the caller should pass the
     * [iti.mad.atomsense.domain.entity.WindInfo.speedKmh] from [iti.mad.atomsense.domain.entity.WeatherSnapshot.wind] separately.
     *
     * @param windSpeedKmh The actual wind speed, always available from WindInfo.
     * @return Revolutions per minute. 0 = static, max = 180.
     */
    fun resolveWindFanRpm(windSpeedKmh: Float): Float {
        return if (windSpeedKmh < 2f) {
            0f  // Below perception threshold — don't waste frames
        } else {
            (windSpeedKmh * 1.5f).coerceAtMost(180f)
        }
    }

    /**
     * Overloaded convenience that extracts wind speed from the condition
     * when the condition IS Wind. For other conditions, returns 0.
     * Use the [windSpeedKmh] overload when you have WindInfo available.
     */
    fun resolveWindFanRpm(condition: WeatherCondition): Float {
        val speedKmh = when (condition) {
            is WeatherCondition.Wind -> condition.speedKmh
            else -> 0f
        }
        return resolveWindFanRpm(speedKmh)
    }

    /**
     * Determines the particle effect type for the weather overlay Canvas.
     *
     * @param condition The primary weather condition.
     * @return The [ParticleType] to render on the weather background.
     */
    fun resolveParticleType(condition: WeatherCondition): ParticleType {
        return when (condition) {
            is WeatherCondition.Clear -> ParticleType.NONE
            is WeatherCondition.Cloudy -> ParticleType.NONE
            is WeatherCondition.Rain -> {
                if (condition.isHeavy) ParticleType.RAIN_HEAVY
                else ParticleType.RAIN_DROPS
            }
            is WeatherCondition.Snow -> ParticleType.SNOWFLAKES
            is WeatherCondition.Wind -> ParticleType.NONE
            is WeatherCondition.Thunderstorm -> ParticleType.RAIN_HEAVY
            is WeatherCondition.Haze -> ParticleType.FOG_WISPS
        }
    }

    /**
     * Resolves particle density multiplier based on condition intensity.
     * Applied to [ParticleType.baseParticleCount] to get the actual count.
     *
     * @return Multiplier in range [0.5f, 2.5f]. 1.0f = base count.
     */
    fun resolveParticleDensity(condition: WeatherCondition): Float {
        return when (condition) {
            is WeatherCondition.Rain -> {
                (0.5f + (condition.intensityMmPerHour / 10f)).coerceIn(0.5f, 2.5f)
            }
            is WeatherCondition.Snow -> {
                (0.5f + (condition.intensityMmPerHour / 3f)).coerceIn(0.5f, 2.0f)
            }
            is WeatherCondition.Thunderstorm -> {
                (1.5f + (condition.rainIntensityMmPerHour / 20f)).coerceIn(1.5f, 2.5f)
            }
            is WeatherCondition.Haze -> {
                if (condition.isDense) 1.5f
                else if (condition.isModerate) 1.0f
                else 0.7f
            }
            else -> 1.0f
        }
    }
}