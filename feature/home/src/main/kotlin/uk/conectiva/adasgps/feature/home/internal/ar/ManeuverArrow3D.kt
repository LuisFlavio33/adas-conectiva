package uk.conectiva.adasgps.feature.home.internal.ar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.core.ar.ArProjection
import uk.conectiva.adasgps.domain.ar.CameraIntrinsics
import uk.conectiva.adasgps.domain.ar.DeviceOrientation
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.navigation.Maneuver
import uk.conectiva.adasgps.feature.home.internal.icon

@Composable
internal fun ManeuverArrow3D(
    maneuver: Maneuver,
    here: Location,
    headingRad: Double,
    deviceOrientation: DeviceOrientation,
    intrinsics: CameraIntrinsics,
    modifier: Modifier = Modifier
) {
    val projection = ArProjection.project(
        target = maneuver.location,
        here = here,
        headingRad = headingRad,
        deviceOrientation = deviceOrientation,
        intrinsics = intrinsics
    ) ?: return

    val sizeDp = (1000.0 / projection.distanceMeters).coerceIn(40.0, 120.0).toInt().dp
    val density = LocalDensity.current
    val xDp = with(density) { projection.xPx.toDp() }
    val yDp = with(density) { projection.yPx.toDp() }

    Box(modifier = modifier.fillMaxSize()) {
        Icon(
            imageVector = maneuver.icon(),
            contentDescription = maneuver.instructionText,
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = xDp - sizeDp / 2, y = yDp - sizeDp / 2)
                .size(sizeDp)
        )
    }
}
