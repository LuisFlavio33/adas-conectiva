package uk.conectiva.adasgps.core.testing

import uk.conectiva.adasgps.core.permissions.CameraPermissionChecker

class FakeCameraPermissionChecker(
    var cameraGranted: Boolean = true
) : CameraPermissionChecker {
    override fun hasCamera(): Boolean = cameraGranted
}
