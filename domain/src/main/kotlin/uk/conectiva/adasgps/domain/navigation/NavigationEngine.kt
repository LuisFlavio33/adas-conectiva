package uk.conectiva.adasgps.domain.navigation

import kotlinx.coroutines.flow.Flow
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.search.Place

interface NavigationEngine {
    suspend fun requestRoute(
        origin: Location,
        destination: Place,
        profile: RoutingProfile,
        languageTag: String
    ): Result<Route>

    fun startTripSession(route: Route)
    fun stopTripSession()

    val tripProgress: Flow<TripProgress>
    val voiceInstructions: Flow<VoiceInstruction>
    val offRouteEvents: Flow<Unit>
}
