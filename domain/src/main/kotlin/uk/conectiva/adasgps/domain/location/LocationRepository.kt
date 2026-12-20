package uk.conectiva.adasgps.domain.location

import kotlinx.coroutines.flow.Flow

/**
 * Source of device location.
 *
 * Caller is responsible for ensuring ACCESS_FINE_LOCATION permission is granted
 * before collecting [updates] or [lastKnown]. Without permission, both flows
 * raise SecurityException.
 */
interface LocationRepository {
    val lastKnown: Flow<Location?>
    val updates: Flow<Location>
}
