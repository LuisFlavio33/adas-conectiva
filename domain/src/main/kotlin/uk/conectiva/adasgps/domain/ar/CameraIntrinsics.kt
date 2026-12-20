package uk.conectiva.adasgps.domain.ar

data class CameraIntrinsics(
    val horizontalFovRad: Float,
    val verticalFovRad: Float,
    val screenWidthPx: Int,
    val screenHeightPx: Int
)
