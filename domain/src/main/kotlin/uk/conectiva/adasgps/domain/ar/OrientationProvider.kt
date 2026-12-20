package uk.conectiva.adasgps.domain.ar

import kotlinx.coroutines.flow.Flow

interface OrientationProvider {
    val orientation: Flow<DeviceOrientation>
}
