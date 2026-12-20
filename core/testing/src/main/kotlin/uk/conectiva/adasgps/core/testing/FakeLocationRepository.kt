package uk.conectiva.adasgps.core.testing

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.location.LocationRepository

class FakeLocationRepository(
    initialLastKnown: Location? = null
) : LocationRepository {

    private val _lastKnown = MutableStateFlow(initialLastKnown)
    override val lastKnown: Flow<Location?> = _lastKnown.asStateFlow()

    private val _updates = MutableSharedFlow<Location>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    override val updates: Flow<Location> = _updates

    fun setLastKnown(location: Location?) {
        _lastKnown.value = location
    }

    suspend fun emitUpdate(location: Location) {
        _updates.emit(location)
    }
}
