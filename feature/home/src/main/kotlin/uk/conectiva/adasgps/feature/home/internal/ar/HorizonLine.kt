package uk.conectiva.adasgps.feature.home.internal.ar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import uk.conectiva.adasgps.domain.ar.CameraIntrinsics
import uk.conectiva.adasgps.domain.ar.DeviceOrientation
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.tan

@Composable
internal fun HorizonLine(
    deviceOrientation: DeviceOrientation,
    intrinsics: CameraIntrinsics,
    modifier: Modifier = Modifier
) {
    if (abs(deviceOrientation.pitchRad) > (PI / 3).toFloat()) return // > 60° hide
    Canvas(modifier = modifier.fillMaxSize()) {
        val centerY = size.height / 2f
        val pitchOffset = tan(deviceOrientation.pitchRad) *
                (size.height / intrinsics.verticalFovRad)
        val y = centerY + pitchOffset
        drawLine(
            color = Color.White.copy(alpha = 0.4f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 2f
        )
    }
}
