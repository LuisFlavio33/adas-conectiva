package uk.conectiva.adasgps.core.mapbox

object CameraDefaults {
    const val DEFAULT_ZOOM_FOLLOW_3D = 16.5
    const val DEFAULT_ZOOM_FOLLOW_2D = 15.5
    const val DEFAULT_PITCH_3D = 45.0
    const val DEFAULT_PITCH_2D = 0.0

    // Fallback antes del primer GPS fix (Madrid centro)
    const val FALLBACK_LAT = 40.4168
    const val FALLBACK_LNG = -3.7038
    const val FALLBACK_ZOOM = 5.0
}
