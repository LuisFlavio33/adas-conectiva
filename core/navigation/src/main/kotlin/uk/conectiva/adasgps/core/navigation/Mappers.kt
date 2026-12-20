package uk.conectiva.adasgps.core.navigation

import com.mapbox.api.directions.v5.models.LegStep
import com.mapbox.api.directions.v5.models.StepManeuver
import com.mapbox.api.directions.v5.models.VoiceInstructions as SdkVoice
import com.mapbox.geojson.LineString
import com.mapbox.navigation.base.route.NavigationRoute
import com.mapbox.navigation.base.trip.model.RouteProgress
import com.mapbox.navigation.base.trip.model.RouteProgressState
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.navigation.Maneuver
import uk.conectiva.adasgps.domain.navigation.ManeuverModifier
import uk.conectiva.adasgps.domain.navigation.ManeuverType
import uk.conectiva.adasgps.domain.navigation.Route
import uk.conectiva.adasgps.domain.navigation.TripProgress
import uk.conectiva.adasgps.domain.navigation.VoiceInstruction

internal fun NavigationRoute.toDomainRoute(): Route {
    val directions = directionsRoute
    val geometryLine = directions.geometry()
        ?.let { LineString.fromPolyline(it, 6) }
        ?.coordinates()
        .orEmpty()
        .map { p ->
            Location(
                latitude = p.latitude(),
                longitude = p.longitude(),
                altitudeMeters = null,
                accuracyMeters = null,
                speedMps = null,
                bearingDegrees = null,
                timestampMs = 0L
            )
        }
    val maneuvers = directions.legs().orEmpty().flatMap { leg ->
        leg.steps().orEmpty().map { step -> step.toDomainManeuver() }
    }
    return Route(
        id = id,
        geometry = geometryLine,
        distanceMeters = directions.distance(),
        durationSeconds = directions.duration(),
        maneuvers = maneuvers
    )
}

internal fun LegStep.toDomainManeuver(): Maneuver {
    val m = maneuver()
    return Maneuver(
        type = mapManeuverType(m.type()),
        modifier = mapManeuverModifier(m.modifier()),
        instructionText = m.instruction().orEmpty(),
        distanceFromStartMeters = distance(),
        location = Location(
            latitude = m.location().latitude(),
            longitude = m.location().longitude(),
            altitudeMeters = null,
            accuracyMeters = null,
            speedMps = null,
            bearingDegrees = null,
            timestampMs = 0L
        )
    )
}

internal fun RouteProgress.toDomainTripProgress(): TripProgress {
    val stepProgress = currentLegProgress?.currentStepProgress
    val step = stepProgress?.step
    val upcoming = currentLegProgress?.upcomingStep
    return TripProgress(
        currentLocation = null, // location merged from LocationObserver upstream
        distanceRemainingMeters = distanceRemaining.toDouble(),
        durationRemainingSeconds = durationRemaining,
        etaEpochMs = System.currentTimeMillis() + (durationRemaining * 1000L).toLong(),
        currentManeuver = step?.toDomainManeuver(),
        nextManeuver = upcoming?.toDomainManeuver(),
        isComplete = currentState == RouteProgressState.COMPLETE,
        locationFresh = true
    )
}

internal fun SdkVoice.toDomainVoice(): VoiceInstruction = VoiceInstruction(
    text = announcement().orEmpty(),
    announceAtDistanceMeters = distanceAlongGeometry() ?: 0.0
)

private fun mapManeuverType(raw: String?): ManeuverType = when (raw) {
    StepManeuver.TURN -> ManeuverType.TURN
    StepManeuver.MERGE -> ManeuverType.MERGE
    StepManeuver.ON_RAMP -> ManeuverType.ON_RAMP
    StepManeuver.OFF_RAMP -> ManeuverType.OFF_RAMP
    StepManeuver.FORK -> ManeuverType.FORK
    StepManeuver.ROUNDABOUT -> ManeuverType.ROUNDABOUT
    StepManeuver.EXIT_ROUNDABOUT -> ManeuverType.ROUNDABOUT_EXIT
    StepManeuver.CONTINUE -> ManeuverType.CONTINUE
    StepManeuver.DEPART -> ManeuverType.DEPART
    StepManeuver.ARRIVE -> ManeuverType.ARRIVE
    StepManeuver.NEW_NAME -> ManeuverType.NEW_NAME
    StepManeuver.NOTIFICATION -> ManeuverType.NOTIFICATION
    else -> ManeuverType.OTHER
}

private fun mapManeuverModifier(raw: String?): ManeuverModifier? = when (raw) {
    "left" -> ManeuverModifier.LEFT
    "sharp left" -> ManeuverModifier.SHARP_LEFT
    "slight left" -> ManeuverModifier.SLIGHT_LEFT
    "right" -> ManeuverModifier.RIGHT
    "sharp right" -> ManeuverModifier.SHARP_RIGHT
    "slight right" -> ManeuverModifier.SLIGHT_RIGHT
    "straight" -> ManeuverModifier.STRAIGHT
    "uturn" -> ManeuverModifier.UTURN
    else -> null
}
