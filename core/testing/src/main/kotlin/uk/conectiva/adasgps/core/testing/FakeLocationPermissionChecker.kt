package uk.conectiva.adasgps.core.testing

import uk.conectiva.adasgps.core.permissions.LocationPermissionChecker

class FakeLocationPermissionChecker(
    var fineGranted: Boolean = false,
    var backgroundGranted: Boolean = false
) : LocationPermissionChecker {
    override fun hasFineLocation(): Boolean = fineGranted
    override fun hasBackgroundLocation(): Boolean = backgroundGranted
}
