package uk.conectiva.adasgps.core.navigation

import android.content.Context
import android.util.Log
import com.mapbox.api.directions.v5.models.RouteOptions
import com.mapbox.geojson.Point
import com.mapbox.navigation.base.extensions.applyDefaultNavigationOptions
import com.mapbox.navigation.base.extensions.applyLanguageAndVoiceUnitOptions
import com.mapbox.navigation.base.options.NavigationOptions
import com.mapbox.navigation.base.route.NavigationRoute
import com.mapbox.navigation.base.route.NavigationRouterCallback
import com.mapbox.navigation.base.route.RouterFailure
import com.mapbox.navigation.core.MapboxNavigation
import com.mapbox.navigation.core.MapboxNavigationProvider
import com.mapbox.navigation.core.trip.session.OffRouteObserver
import com.mapbox.navigation.core.trip.session.RouteProgressObserver
import com.mapbox.navigation.core.trip.session.VoiceInstructionsObserver
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.navigation.NavigationEngine
import uk.conectiva.adasgps.domain.navigation.Route
import uk.conectiva.adasgps.domain.navigation.RoutingProfile
import uk.conectiva.adasgps.domain.navigation.TripProgress
import uk.conectiva.adasgps.domain.navigation.VoiceInstruction
import uk.conectiva.adasgps.domain.search.Place
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class MapboxNavigationEngine @Inject constructor(
    @ApplicationContext private val context: Context
) : NavigationEngine {

    private val mapbox: MapboxNavigation by lazy {
        val options = NavigationOptions.Builder(context).build()
        MapboxNavigationProvider.create(options)
    }

    private val _tripProgress = MutableSharedFlow<TripProgress>(
        replay = 1,
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    private val _voice = MutableSharedFlow<VoiceInstruction>(
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    private val _offRoute = MutableSharedFlow<Unit>(
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private val progressObserver = RouteProgressObserver { rp ->
        _tripProgress.tryEmit(rp.toDomainTripProgress())
    }
    private val voiceObserver = VoiceInstructionsObserver { vi ->
        _voice.tryEmit(vi.toDomainVoice())
    }
    private val offRouteObserver = OffRouteObserver { isOff ->
        if (isOff) _offRoute.tryEmit(Unit)
    }

    override val tripProgress: Flow<TripProgress> = _tripProgress.asSharedFlow()
    override val voiceInstructions: Flow<VoiceInstruction> = _voice.asSharedFlow()
    override val offRouteEvents: Flow<Unit> = _offRoute.asSharedFlow()

    override suspend fun requestRoute(
        origin: Location,
        destination: Place,
        profile: RoutingProfile,
        languageTag: String
    ): Result<Route> = suspendCancellableCoroutine { cont ->
        val originPoint = Point.fromLngLat(origin.longitude, origin.latitude)
        val destPoint = Point.fromLngLat(
            destination.coordinates.longitude,
            destination.coordinates.latitude
        )
        val routeOptions = RouteOptions.builder()
            .applyDefaultNavigationOptions()
            .applyLanguageAndVoiceUnitOptions(context)
            .coordinatesList(listOf(originPoint, destPoint))
            .profile(profile.mapboxId)
            .language(languageTag)
            .build()

        mapbox.requestRoutes(
            routeOptions,
            object : NavigationRouterCallback {
                override fun onRoutesReady(
                    routes: List<NavigationRoute>,
                    routerOrigin: String
                ) {
                    val first = routes.firstOrNull()
                    if (first != null) mapbox.setNavigationRoutes(routes)
                    if (cont.isActive) {
                        cont.resume(
                            if (first != null) Result.success(first.toDomainRoute())
                            else Result.failure(IllegalStateException("Empty routes"))
                        )
                    }
                }

                override fun onFailure(
                    reasons: List<RouterFailure>,
                    routeOptions: RouteOptions
                ) {
                    val detail = reasons.joinToString("; ") { rf ->
                        "type=${rf.type} msg=${rf.message} retryable=${rf.isRetryable} throwable=${rf.throwable?.javaClass?.simpleName}:${rf.throwable?.message} url=${rf.url}"
                    }
                    Log.e(TAG, "Route request failed. options=$routeOptions reasons=$detail")
                    if (cont.isActive) cont.resume(
                        Result.failure(RuntimeException("Route request failed: $detail"))
                    )
                }

                override fun onCanceled(
                    routeOptions: RouteOptions,
                    routerOrigin: String
                ) {
                    if (cont.isActive) cont.resume(
                        Result.failure(RuntimeException("Route request canceled"))
                    )
                }
            }
        )
    }

    override fun startTripSession(route: Route) {
        // The corresponding NavigationRoute was already set on the session by
        // requestRoute()'s onRoutesReady. Callers must invoke startTripSession
        // immediately after a successful requestRoute() for the same Route.
        mapbox.registerRouteProgressObserver(progressObserver)
        mapbox.registerVoiceInstructionsObserver(voiceObserver)
        mapbox.registerOffRouteObserver(offRouteObserver)
        mapbox.startTripSession()
    }

    override fun stopTripSession() {
        mapbox.unregisterRouteProgressObserver(progressObserver)
        mapbox.unregisterVoiceInstructionsObserver(voiceObserver)
        mapbox.unregisterOffRouteObserver(offRouteObserver)
        mapbox.stopTripSession()
        mapbox.setNavigationRoutes(emptyList())
    }

    companion object {
        private const val TAG = "MapboxNavEngine"
    }
}
