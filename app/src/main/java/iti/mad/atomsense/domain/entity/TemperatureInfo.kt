package iti.mad.atomsense.domain.entity

/**
 * Temperature data stored canonically in Celsius.
 *
 * Conversion from Kelvin (API default) happens in the mapper.
 * Conversion to Fahrenheit is provided as a computed property for the UI.
 *
 * The Odometer Number Roll animation will read [displayCelsius] or [displayFahrenheit]
 * and animate between the old and new integer values.
 */
data class TemperatureInfo(

    /** Current temperature in degrees Celsius. */
    val currentCelsius: Float,

    /** "Feels like" temperature in degrees Celsius. */
    val feelsLikeCelsius: Float,

    /** Daily minimum temperature in degrees Celsius. */
    val minCelsius: Float,

    /** Daily maximum temperature in degrees Celsius. */
    val maxCelsius: Float
) {
    // ── Fahrenheit Conversions ──────────────────────────────────────

    val currentFahrenheit: Float get() = celsiusToFahrenheit(currentCelsius)
    val feelsLikeFahrenheit: Float get() = celsiusToFahrenheit(feelsLikeCelsius)
    val minFahrenheit: Float get() = celsiusToFahrenheit(minCelsius)
    val maxFahrenheit: Float get() = celsiusToFahrenheit(maxCelsius)

    // ── Rounded Display Values (for Odometer animation) ────────────
    // Odometer animates INTEGER transitions. These provide stable snap targets.

    val displayCelsius: Int get() = kotlin.math.round(currentCelsius).toInt()
    val displayFahrenheit: Int get() = kotlin.math.round(currentFahrenheit).toInt()
    val displayMinCelsius: Int get() = kotlin.math.round(minCelsius).toInt()
    val displayMaxCelsius: Int get() = kotlin.math.round(maxCelsius).toInt()
    val displayMinFahrenheit: Int get() = kotlin.math.round(minFahrenheit).toInt()
    val displayMaxFahrenheit: Int get() = kotlin.math.round(maxFahrenheit).toInt()

    companion object {
        /** Kelvin to Celsius: subtract 273.15 */
        fun fromKelvin(
            current: Float,
            feelsLike: Float,
            min: Float,
            max: Float
        ): TemperatureInfo = TemperatureInfo(
            currentCelsius = current - KELVIN_OFFSET,
            feelsLikeCelsius = feelsLike - KELVIN_OFFSET,
            minCelsius = min - KELVIN_OFFSET,
            maxCelsius = max - KELVIN_OFFSET
        )

        private fun celsiusToFahrenheit(celsius: Float): Float = celsius * 9f / 5f + 32f

        private const val KELVIN_OFFSET = 273.15f
    }
}