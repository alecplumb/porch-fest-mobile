package org.towerporchfest.model

/**
 * Environment settings, supplied by each app at startup. The shared module holds no
 * environment constants of its own: Android reads these from build flavors, iOS from xcconfig.
 */
data class AppConfig(
    /** Backend root without a trailing slash, e.g. `http://10.0.2.2:8000`. */
    val baseUrl: String,
    /** Short label such as `local` or `prod`, for logs and debug UI. */
    val environment: String,
    /** MapLibre style JSON URL for the basemap. */
    val mapStyleUrl: String,
) {
    companion object {
        /** Free, keyless OpenStreetMap vector tiles from OpenFreeMap. A val, not a const, for the name Swift sees. */
        @Suppress("MayBeConstant")
        val defaultMapStyleUrl: String = "https://tiles.openfreemap.org/styles/liberty"
    }
}

/** Where the map opens before the user moves it: the Tower District, Fresno. */
// Vals, not consts, for the names Swift sees.
@Suppress("MayBeConstant")
object FestivalMapDefaults {
    val latitude: Double = 36.765
    val longitude: Double = -119.805
    val zoom: Double = 14.0
}

/**
 * What the app calls itself to the backend, e.g. `PorchFest/0.1.0 (Android)`. A named type
 * so the graph can carry it without a qualifier; each app builds it from its own version.
 */
class UserAgent(val value: String)
