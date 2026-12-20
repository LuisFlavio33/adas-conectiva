package uk.conectiva.adasgps.core.ar

import uk.conectiva.adasgps.domain.ar.CameraIntrinsics
import uk.conectiva.adasgps.domain.ar.DeviceOrientation
import uk.conectiva.adasgps.domain.ar.ScreenPoint
import uk.conectiva.adasgps.domain.location.Location
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object ArProjection {

    private const val EARTH_RADIUS_METERS = 6_371_000.0

    fun project(
        target: Location,
        here: Location,
        headingRad: Double,
        deviceOrientation: DeviceOrientation,
        intrinsics: CameraIntrinsics
    ): ScreenPoint? {
        val distance = haversineMeters(
            here.latitude, here.longitude,
            target.latitude, target.longitude
        )
        if (distance < 1e-3) return null

        val targetBearing = initialBearingRad(
            here.latitude, here.longitude,
            target.latitude, target.longitude
        )

        val effectiveHeading = headingRad + deviceOrientation.yawRad
        val relBearing = normalizeAngle((targetBearing - effectiveHeading).toFloat())

        val halfHFov = intrinsics.horizontalFovRad / 2f

        if (abs(relBearing) > (PI / 2).toFloat() + halfHFov) return null

        val centerX = intrinsics.screenWidthPx / 2f
        val centerY = intrinsics.screenHeightPx / 2f

        if (abs(relBearing) > halfHFov) {
            val clampedX = if (relBearing > 0) intrinsics.screenWidthPx.toFloat() else 0f
            val yPx = centerY + tan(deviceOrientation.pitchRad) *
                    (intrinsics.screenHeightPx / intrinsics.verticalFovRad)
            return ScreenPoint(
                xPx = clampedX, yPx = yPx,
                distanceMeters = distance, isInFront = true
            )
        }

        val xPx = centerX + (relBearing / halfHFov) * centerX
        val yPx = centerY + tan(deviceOrientation.pitchRad) *
                (intrinsics.screenHeightPx / intrinsics.verticalFovRad)

        return ScreenPoint(xPx = xPx, yPx = yPx, distanceMeters = distance, isInFront = true)
    }

    fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val φ1 = Math.toRadians(lat1)
        val φ2 = Math.toRadians(lat2)
        val Δφ = Math.toRadians(lat2 - lat1)
        val Δλ = Math.toRadians(lon2 - lon1)
        val a = sin(Δφ / 2).let { it * it } +
                cos(φ1) * cos(φ2) * sin(Δλ / 2).let { it * it }
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_METERS * c
    }

    fun initialBearingRad(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val φ1 = Math.toRadians(lat1)
        val φ2 = Math.toRadians(lat2)
        val Δλ = Math.toRadians(lon2 - lon1)
        val y = sin(Δλ) * cos(φ2)
        val x = cos(φ1) * sin(φ2) - sin(φ1) * cos(φ2) * cos(Δλ)
        return atan2(y, x)
    }

    fun normalizeAngle(angleRad: Float): Float {
        var a = angleRad
        val twoPi = (2 * PI).toFloat()
        while (a > PI) a -= twoPi
        while (a <= -PI) a += twoPi
        return a
    }
}
