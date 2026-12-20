package uk.conectiva.adasgps.core.mapbox

object MapStyleProvider {
    const val NAVIGATION_DAY = "mapbox://styles/mapbox/navigation-day-v1"
    const val NAVIGATION_NIGHT = "mapbox://styles/mapbox/navigation-night-v1"

    fun styleFor(isDark: Boolean): String =
        if (isDark) NAVIGATION_NIGHT else NAVIGATION_DAY
}
