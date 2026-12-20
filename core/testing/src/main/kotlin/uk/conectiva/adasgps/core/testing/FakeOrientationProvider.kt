package uk.conectiva.adasgps.core.testing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import uk.conectiva.adasgps.domain.ar.DeviceOrientation
import uk.conectiva.adasgps.domain.ar.OrientationProvider

class FakeOrientationProvider(
    initial: DeviceOrientation = DeviceOrientation.Zero
) : OrientationProvider {
    private val _state = MutableStateFlow(initial)
    override val orientation: Flow<DeviceOrientation> = _state.asStateFlow()

    fun emit(o: DeviceOrientation) { _state.value = o }
}
