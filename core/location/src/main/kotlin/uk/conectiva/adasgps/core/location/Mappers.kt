package uk.conectiva.adasgps.core.location

import uk.conectiva.adasgps.domain.location.Location

internal fun android.location.Location.toDomainModel(): Location = Location(
    latitude = latitude,
    longitude = longitude,
    altitudeMeters = if (hasAltitude()) altitude else null,
    accuracyMeters = if (hasAccuracy()) accuracy else null,
    speedMps = if (hasSpeed()) speed else null,
    bearingDegrees = if (hasBearing()) bearing else null,
    timestampMs = time
)
