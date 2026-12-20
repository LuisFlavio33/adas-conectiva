package uk.conectiva.adasgps.domain.location

data class Location(
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double?,
    val accuracyMeters: Float?,
    val speedMps: Float?,
    val bearingDegrees: Float?,
    val timestampMs: Long
)
