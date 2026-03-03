package iti.mad.atomsense.domain.entity

/**
 * Geographic location metadata.
 *
 * Used both for API-fetched locations and user-saved favorites.
 * The [id] field maps to the OpenWeatherMap city ID and doubles
 * as the SharedElement key for the Map Pin → List Item morph animation.
 */
data class LocationInfo(

    /** OpenWeatherMap city ID. Also used as shared element animation key. */
    val id: Long,

    /** Human-readable location name (e.g., "Province of Turin"). */
    val name: String,

    /** ISO 3166-1 alpha-2 country code (e.g., "IT"). */
    val countryCode: String,

    /** Latitude in decimal degrees. */
    val latitude: Double,

    /** Longitude in decimal degrees. */
    val longitude: Double
) {
    /**
     * Stable key for Compose SharedTransitionLayout.
     * Format: "location_{id}" ensures uniqueness across the composition tree.
     */
    val sharedElementKey: String get() = "location_$id"
}