package uk.conectiva.adasgps.core.testing

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.navigation.NavigationEngine
import uk.conectiva.adasgps.domain.navigation.Route
import uk.conectiva.adasgps.domain.navigation.RoutingProfile
import uk.conectiva.adasgps.domain.navigation.TripProgress
import uk.conectiva.adasgps.domain.navigation.VoiceInstruction
import uk.conectiva.adasgps.domain.search.Place

class FakeNavigationEngine(
    var routeResult: Result<Route> = Result.failure(IllegalStateException("not configured"))
) : NavigationEngine {

    val tripProgressFlow = MutableSharedFlow<TripProgress>(
        replay = 1, extraBufferCapacity = 8, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val voiceFlow = MutableSharedFlow<VoiceInstruction>(
        extraBufferCapacity = 8, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val offRouteFlow = MutableSharedFlow<Unit>(
        extraBufferCapacity = 4, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val requestRouteCalls = mutableListOf<Triple<Location, Place, RoutingProfile>>()
    val requestRouteLanguages = mutableListOf<String>()
    var startCalled: Route? = null
    var stopCalled: Boolean = false

    override suspend fun requestRoute(
        origin: Location,
        destination: Place,
        profile: RoutingProfile,
        languageTag: String
    ): Result<Route> {
        requestRouteCalls.add(Triple(origin, destination, profile))
        requestRouteLanguages.add(languageTag)
        return routeResult
    }

    override fun startTripSession(route: Route) { startCalled = route }
    override fun stopTripSession() { stopCalled = true }

    override val tripProgress: Flow<TripProgress> = tripProgressFlow.asSharedFlow()
    override val voiceInstructions: Flow<VoiceInstruction> = voiceFlow.asSharedFlow()
    override val offRouteEvents: Flow<Unit> = offRouteFlow.asSharedFlow()
}
