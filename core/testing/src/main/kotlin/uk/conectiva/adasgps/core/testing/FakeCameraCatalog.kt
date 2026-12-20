package uk.conectiva.adasgps.core.testing

import uk.conectiva.adasgps.domain.ar.CameraCatalog
import uk.conectiva.adasgps.domain.ar.CameraOption

class FakeCameraCatalog(
    var cameras: List<CameraOption> = emptyList(),
    var undetected: List<String> = emptyList()
) : CameraCatalog {
    var calls = 0
        private set

    override suspend fun availableCameras(): List<CameraOption> {
        calls++
        return cameras
    }

    override suspend fun undetectedCameraIds(): List<String> = undetected
}
