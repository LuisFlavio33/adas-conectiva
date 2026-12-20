package uk.conectiva.adasgps.feature.home.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.mapbox.geojson.Feature
import com.mapbox.geojson.LineString
import com.mapbox.geojson.Point
import com.mapbox.maps.MapView
import com.mapbox.maps.extension.style.layers.addLayer
import com.mapbox.maps.extension.style.layers.generated.lineLayer
import com.mapbox.maps.extension.style.layers.properties.generated.LineCap
import com.mapbox.maps.extension.style.layers.properties.generated.LineJoin
import com.mapbox.maps.extension.style.sources.addSource
import com.mapbox.maps.extension.style.sources.generated.GeoJsonSource
import com.mapbox.maps.extension.style.sources.generated.geoJsonSource
import com.mapbox.maps.extension.style.sources.getSourceAs
import com.mapbox.maps.Style
import uk.conectiva.adasgps.domain.navigation.Route

private const val SOURCE_ID = "nav-route-source"
private const val LAYER_ID = "nav-route-layer"

@Composable
internal fun NavigationPolyline(mapView: MapView, route: Route?) {
    DisposableEffect(route?.id) {
        mapView.mapboxMap.getStyle { style ->
            if (route == null) {
                removeRouteLayer(style)
            } else {
                drawRoute(style, route)
            }
        }
        onDispose {
            mapView.mapboxMap.getStyle { style -> removeRouteLayer(style) }
        }
    }
}

private fun drawRoute(style: Style, route: Route) {
    val points = route.geometry.map { Point.fromLngLat(it.longitude, it.latitude) }
    val lineString = LineString.fromLngLats(points)
    val feature = Feature.fromGeometry(lineString)
    if (!style.styleSourceExists(SOURCE_ID)) {
        style.addSource(geoJsonSource(SOURCE_ID) { feature(feature) })
        style.addLayer(
            lineLayer(LAYER_ID, SOURCE_ID) {
                lineColor("#1976D2")
                lineWidth(6.0)
                lineCap(LineCap.ROUND)
                lineJoin(LineJoin.ROUND)
            }
        )
    } else {
        val src = style.getSourceAs<GeoJsonSource>(SOURCE_ID)
        src?.feature(feature)
    }
}

private fun removeRouteLayer(style: Style) {
    style.removeStyleLayer(LAYER_ID)
    style.removeStyleSource(SOURCE_ID)
}
