package uk.conectiva.adasgps.feature.home.internal

import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.plugin.PuckBearing
import com.mapbox.maps.plugin.attribution.attribution
import com.mapbox.maps.plugin.compass.compass
import com.mapbox.maps.plugin.gestures.OnMoveListener
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.plugin.locationcomponent.OnIndicatorPositionChangedListener
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.logo.logo
import com.mapbox.maps.plugin.scalebar.scalebar
import uk.conectiva.adasgps.feature.home.CameraMode
import uk.conectiva.adasgps.feature.home.internal.hud.OrnamentMargins
import uk.conectiva.adasgps.feature.home.internal.hud.RoutePadding

internal fun setupLocationPuck(mapView: MapView) {
    mapView.location.apply {
        enabled = true
        locationPuck = createDefault2DPuck(withBearing = true)
        puckBearing = PuckBearing.HEADING
        puckBearingEnabled = true
    }
}

/**
 * Câmera do mapa: segue o puck conforme o [CameraMode] e avisa quando o usuário arrasta o mapa.
 * Todos os listeners registrados no MapView são removidos em [dispose].
 */
internal class MapSession(
    private val mapView: MapView,
    onUserGesturedMap: () -> Unit
) {
    private val follow = FollowController<OnIndicatorPositionChangedListener>(
        attach = { mapView.location.addOnIndicatorPositionChangedListener(it) },
        detach = { mapView.location.removeOnIndicatorPositionChangedListener(it) },
        createListener = { params ->
            OnIndicatorPositionChangedListener { point: Point ->
                mapView.mapboxMap.setCamera(
                    CameraOptions.Builder()
                        .center(point)
                        .zoom(params.zoom)
                        .pitch(params.pitch)
                        .build()
                )
            }
        },
        snapToCurrent = { params ->
            mapView.mapboxMap.setCamera(
                CameraOptions.Builder()
                    .center(mapView.mapboxMap.cameraState.center)
                    .zoom(params.zoom)
                    .pitch(params.pitch)
                    .build()
            )
        }
    )

    private val moveListener = object : OnMoveListener {
        override fun onMoveBegin(detector: com.mapbox.android.gestures.MoveGestureDetector) {
            onUserGesturedMap()
        }
        override fun onMove(detector: com.mapbox.android.gestures.MoveGestureDetector): Boolean = false
        override fun onMoveEnd(detector: com.mapbox.android.gestures.MoveGestureDetector) = Unit
    }

    init {
        mapView.gestures.addOnMoveListener(moveListener)
    }

    fun applyCameraMode(mode: CameraMode) = follow.apply(mode)

    fun dispose() {
        follow.dispose()
        mapView.gestures.removeOnMoveListener(moveListener)
    }
}

/** Posiciona escala, logo, atribuição e bússola fora da área ocupada pelo HUD. */
internal fun applyOrnamentMargins(mapView: MapView, margins: OrnamentMargins) {
    mapView.scalebar.updateSettings {
        marginLeft = margins.scaleBarLeft.toFloat()
        marginTop = margins.scaleBarTop.toFloat()
    }
    mapView.logo.updateSettings {
        marginLeft = margins.logoLeft.toFloat()
        marginBottom = margins.logoBottom.toFloat()
    }
    mapView.attribution.updateSettings {
        marginLeft = margins.attributionLeft.toFloat()
        marginBottom = margins.attributionBottom.toFloat()
    }
    mapView.compass.updateSettings {
        marginTop = margins.compassTop.toFloat()
        marginRight = margins.compassRight.toFloat()
    }
}

/** Enquadra a rota no mapa deixando [padding] (px) livre nas bordas, para ela não ficar sob os cartões. */
internal fun fitToRoute(
    mapView: MapView,
    route: uk.conectiva.adasgps.domain.navigation.Route,
    padding: RoutePadding
) {
    if (route.geometry.isEmpty()) return
    val points = route.geometry.map {
        com.mapbox.geojson.Point.fromLngLat(it.longitude, it.latitude)
    }
    val camera = mapView.mapboxMap.cameraForCoordinates(
        coordinates = points,
        camera = com.mapbox.maps.CameraOptions.Builder().build(),
        coordinatesPadding = com.mapbox.maps.EdgeInsets(
            padding.top.toDouble(),
            padding.left.toDouble(),
            padding.bottom.toDouble(),
            padding.right.toDouble()
        ),
        maxZoom = null,
        offset = null
    )
    mapView.mapboxMap.setCamera(camera)
}
