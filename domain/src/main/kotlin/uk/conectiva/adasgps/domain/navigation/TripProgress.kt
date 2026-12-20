package uk.conectiva.adasgps.domain.navigation

import uk.conectiva.adasgps.domain.location.Location

data class TripProgress(
    val currentLocation: Location?,
    val distanceRemainingMeters: Double,
    val durationRemainingSeconds: Double,
    val etaEpochMs: Long,
    val currentManeuver: Maneuver?,
    val nextManeuver: Maneuver?,
    val isComplete: Boolean,
    val locationFresh: Boolean
)
