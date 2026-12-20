package uk.conectiva.adasgps.core.ar

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import uk.conectiva.adasgps.domain.ar.CameraIntrinsics
import uk.conectiva.adasgps.domain.ar.DeviceOrientation
import uk.conectiva.adasgps.domain.location.Location
import kotlin.math.PI
import kotlin.math.abs

class ArProjectionTest {

    private val intrinsics = CameraIntrinsics(
        horizontalFovRad = (60.0 * PI / 180.0).toFloat(),
        verticalFovRad = (45.0 * PI / 180.0).toFloat(),
        screenWidthPx = 1920,
        screenHeightPx = 1080
    )

    private fun loc(lat: Double, lon: Double) = Location(
        latitude = lat, longitude = lon,
        altitudeMeters = null, accuracyMeters = null,
        speedMps = null, bearingDegrees = null, timestampMs = 0L
    )

    @Test
    fun `target ahead is centered on screen`() {
        val here = loc(40.0, -3.0)
        val target = loc(40.001, -3.0)
        val result = ArProjection.project(
            target, here, headingRad = 0.0,
            deviceOrientation = DeviceOrientation.Zero, intrinsics = intrinsics
        )
        assertNotNull(result)
        assertTrue(result!!.isInFront)
        assertEquals(intrinsics.screenWidthPx / 2f, result.xPx, 5f)
        assertEquals(intrinsics.screenHeightPx / 2f, result.yPx, 5f)
        assertTrue(abs(result.distanceMeters - 111.0) < 5.0)
    }

    @Test
    fun `target behind returns null`() {
        val here = loc(40.0, -3.0)
        val target = loc(39.999, -3.0)
        val result = ArProjection.project(
            target, here, headingRad = 0.0,
            deviceOrientation = DeviceOrientation.Zero, intrinsics = intrinsics
        )
        assertNull(result)
    }

    @Test
    fun `target to the right (east) projects to right half of screen`() {
        val here = loc(40.0, -3.0)
        val target = loc(40.0, -2.999)
        val result = ArProjection.project(
            target, here, headingRad = 0.0,
            deviceOrientation = DeviceOrientation.Zero, intrinsics = intrinsics
        )
        assertNotNull(result)
        assertTrue(result!!.isInFront)
        assertEquals(intrinsics.screenWidthPx.toFloat(), result.xPx, 5f)
    }

    @Test
    fun `target slightly to the right within FOV projects between center and right edge`() {
        val here = loc(40.0, -3.0)
        val target = loc(40.000846, -2.999598)
        val result = ArProjection.project(
            target, here, headingRad = 0.0,
            deviceOrientation = DeviceOrientation.Zero, intrinsics = intrinsics
        )
        assertNotNull(result)
        assertTrue(result!!.isInFront)
        val expectedX = intrinsics.screenWidthPx / 2f + (intrinsics.screenWidthPx / 2f) * (20f / 30f)
        assertEquals(expectedX, result.xPx, 30f)
    }

    @Test
    fun `pitch up moves yPx down (target appears lower in frame)`() {
        val here = loc(40.0, -3.0)
        val target = loc(40.001, -3.0)
        val centered = ArProjection.project(target, here, 0.0, DeviceOrientation.Zero, intrinsics)!!
        val pitchedUp = ArProjection.project(
            target, here, 0.0,
            DeviceOrientation(pitchRad = (15.0 * PI / 180.0).toFloat(), 0f, 0f),
            intrinsics
        )!!
        assertTrue(pitchedUp.yPx > centered.yPx,
            "Expected pitched-up to lower yPx > centered yPx (Android Y grows down)")
    }

    @Test
    fun `roll does not affect xPx or yPx`() {
        val here = loc(40.0, -3.0)
        val target = loc(40.001, -3.0)
        val noRoll = ArProjection.project(target, here, 0.0, DeviceOrientation.Zero, intrinsics)!!
        val rolled = ArProjection.project(
            target, here, 0.0,
            DeviceOrientation(0f, (15.0 * PI / 180.0).toFloat(), 0f), intrinsics
        )!!
        assertEquals(noRoll.xPx, rolled.xPx, 0.01f)
        assertEquals(noRoll.yPx, rolled.yPx, 0.01f)
    }

    @Test
    fun `haversine Madrid to Barcelona is approximately 505 km`() {
        val km = ArProjection.haversineMeters(40.4168, -3.7038, 41.3851, 2.1734) / 1000.0
        assertTrue(abs(km - 505.0) < 10.0, "Expected ~505 km, got $km")
    }

    @Test
    fun `bearing Madrid to Barcelona is approximately 76 degrees (ENE)`() {
        val bearingDeg = Math.toDegrees(
            ArProjection.initialBearingRad(40.4168, -3.7038, 41.3851, 2.1734)
        )
        val normalized = (bearingDeg + 360.0) % 360.0
        // True initial bearing from Madrid (40.42°N, 3.70°W) to Barcelona (41.39°N, 2.17°E) is ~75.8°.
        assertTrue(abs(normalized - 75.8) < 2.0, "Expected ~75.8°, got $normalized")
    }

    @Test
    fun `normalizeAngle wraps to negative pi positive pi range`() {
        assertEquals(0f, ArProjection.normalizeAngle(0f), 1e-5f)
        assertEquals(0f, ArProjection.normalizeAngle((2 * PI).toFloat()), 1e-4f)
        assertEquals(0f, ArProjection.normalizeAngle((-2 * PI).toFloat()), 1e-4f)
        assertEquals(PI.toFloat(), ArProjection.normalizeAngle(PI.toFloat()), 1e-5f)
        assertEquals((-PI / 2).toFloat(), ArProjection.normalizeAngle((3 * PI / 2).toFloat()), 1e-4f)
    }

    @Test
    fun `target at same point returns null`() {
        val here = loc(40.0, -3.0)
        val result = ArProjection.project(here, here, 0.0, DeviceOrientation.Zero, intrinsics)
        assertNull(result)
    }

    @Test
    fun `yaw offset shifts the projection`() {
        val here = loc(40.0, -3.0)
        val target = loc(40.001, -3.0)
        val yawed = ArProjection.project(
            target, here, headingRad = (10.0 * PI / 180.0),
            deviceOrientation = DeviceOrientation.Zero, intrinsics = intrinsics
        )!!
        assertTrue(yawed.xPx < intrinsics.screenWidthPx / 2f,
            "Target should appear left of center when user heading is east of target bearing")
    }
}
