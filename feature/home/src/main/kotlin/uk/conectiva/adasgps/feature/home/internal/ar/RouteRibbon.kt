package uk.conectiva.adasgps.feature.home.internal.ar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import uk.conectiva.adasgps.core.ar.ArProjection
import uk.conectiva.adasgps.domain.ar.CameraIntrinsics
import uk.conectiva.adasgps.domain.ar.DeviceOrientation
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.navigation.Route

@Composable
internal fun RouteRibbon(
    route: Route,
    here: Location,
    headingRad: Double,
    deviceOrientation: DeviceOrientation,
    intrinsics: CameraIntrinsics,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val pointsAhead = route.geometry.take(12)
        val projected = pointsAhead.mapNotNull { p ->
            ArProjection.project(p, here, headingRad, deviceOrientation, intrinsics)
        }.filter { it.isInFront && it.distanceMeters > 1 }
        if (projected.size < 2) return@Canvas

        val path = Path().apply {
            val first = projected.first()
            moveTo(first.xPx, first.yPx)
            projected.drop(1).forEach { lineTo(it.xPx, it.yPx) }
        }
        drawPath(
            path = path,
            color = Color(0xFF1976D2).copy(alpha = 0.7f),
            style = Stroke(width = 12f, cap = StrokeCap.Round)
        )
    }
}
