package uk.conectiva.adasgps.domain.location

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class LocationTest {

    private val sample = Location(
        latitude = 40.4168,
        longitude = -3.7038,
        altitudeMeters = 650.0,
        accuracyMeters = 5.5f,
        speedMps = 12.3f,
        bearingDegrees = 90.0f,
        timestampMs = 1_700_000_000_000L
    )

    @Test
    fun `equal locations are equal`() {
        val copy = sample.copy()
        assertEquals(sample, copy)
    }

    @Test
    fun `copy with different latitude is not equal`() {
        assertNotEquals(sample, sample.copy(latitude = 41.0))
    }

    @Test
    fun `nullable fields can be null`() {
        val minimal = Location(
            latitude = 0.0,
            longitude = 0.0,
            altitudeMeters = null,
            accuracyMeters = null,
            speedMps = null,
            bearingDegrees = null,
            timestampMs = 0L
        )
        assertNull(minimal.altitudeMeters)
    }
}
