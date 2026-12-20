package uk.conectiva.adasgps.domain.navigation

import uk.conectiva.adasgps.domain.location.Location

data class Route(
    val id: String,
    val geometry: List<Location>,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val maneuvers: List<Maneuver>
)
