package uk.conectiva.adasgps.domain.ar

data class DeviceOrientation(
    val pitchRad: Float,
    val rollRad: Float,
    val yawRad: Float
) {
    companion object {
        val Zero = DeviceOrientation(0f, 0f, 0f)
    }
}
