package uk.conectiva.adasgps.domain.navigation

import uk.conectiva.adasgps.domain.location.Location

data class Maneuver(
    val type: ManeuverType,
    val modifier: ManeuverModifier?,
    val instructionText: String,
    val distanceFromStartMeters: Double,
    val location: Location
)

enum class ManeuverType {
    TURN, MERGE, ON_RAMP, OFF_RAMP, FORK,
    ROUNDABOUT, ROUNDABOUT_EXIT,
    CONTINUE, DEPART, ARRIVE,
    NEW_NAME, NOTIFICATION, OTHER
}

enum class ManeuverModifier {
    LEFT, SHARP_LEFT, SLIGHT_LEFT,
    RIGHT, SHARP_RIGHT, SLIGHT_RIGHT,
    STRAIGHT, UTURN
}
