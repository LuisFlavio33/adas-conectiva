package uk.conectiva.adasgps.feature.onboarding

object OnboardingRoutes {
    const val GRAPH = "onboarding"
    const val WELCOME = "onboarding/welcome"
    const val LOCATION_FG = "onboarding/permLocationFg"
    const val LOCATION_BG = "onboarding/permLocationBg"
    const val CAMERA = "onboarding/permCamera"
    const val NOTIFICATIONS = "onboarding/permNotifications"
    const val UNITS = "onboarding/units"
    const val VEHICLE = "onboarding/vehicle"
    const val READY = "onboarding/ready"

    val ORDER = listOf(
        WELCOME, LOCATION_FG, LOCATION_BG, CAMERA,
        NOTIFICATIONS, UNITS, VEHICLE, READY
    )

    fun progressFor(route: String): Float {
        val idx = ORDER.indexOf(route).coerceAtLeast(0)
        return (idx + 1).toFloat() / ORDER.size
    }
}
