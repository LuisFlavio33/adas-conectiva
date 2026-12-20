package uk.conectiva.adasgps.domain.ar

data class ScreenPoint(
    val xPx: Float,
    val yPx: Float,
    val distanceMeters: Double,
    val isInFront: Boolean
)
