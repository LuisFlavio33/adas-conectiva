package uk.conectiva.adasgps.feature.home.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.mapbox.maps.MapView
import uk.conectiva.adasgps.core.mapbox.MapStyleProvider
import uk.conectiva.adasgps.feature.home.CameraMode
import uk.conectiva.adasgps.feature.home.internal.hud.OrnamentMargins

private class MapSessionHolder {
    var session: MapSession? = null
    var lastMargins: OrnamentMargins? = null
}

@Composable
internal fun MapHost(
    cameraMode: CameraMode,
    onUserGesturedMap: () -> Unit,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    /** null mantém as margens padrão do Mapbox. */
    ornamentMargins: OrnamentMargins? = null,
    overlays: @Composable (MapView) -> Unit = {}
) {
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    val holder = remember { MapSessionHolder() }

    // Remove os listeners do mapa quando o MapHost sai da composição (ex.: ao ir para o AR).
    DisposableEffect(holder) {
        onDispose {
            holder.session?.dispose()
            holder.session = null
        }
    }

    var lastStyleUri by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).also { mv ->
                    val initial = MapStyleProvider.styleFor(isDarkTheme)
                    mv.mapboxMap.loadStyle(initial)
                    lastStyleUri = initial
                    setupLocationPuck(mv)
                    holder.session = MapSession(mv, onUserGesturedMap)
                    mapViewRef = mv
                }
            },
            update = { mv ->
                val target = MapStyleProvider.styleFor(isDarkTheme)
                if (target != lastStyleUri) {
                    mv.mapboxMap.loadStyle(target)
                    lastStyleUri = target
                }
                holder.session?.applyCameraMode(cameraMode)
                if (ornamentMargins != null && ornamentMargins != holder.lastMargins) {
                    applyOrnamentMargins(mv, ornamentMargins)
                    holder.lastMargins = ornamentMargins
                }
            }
        )
        mapViewRef?.let { overlays(it) }
    }
}
