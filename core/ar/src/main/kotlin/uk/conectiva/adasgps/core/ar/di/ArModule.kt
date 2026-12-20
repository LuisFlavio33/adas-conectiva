package uk.conectiva.adasgps.core.ar.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uk.conectiva.adasgps.core.ar.CameraXCameraCatalog
import uk.conectiva.adasgps.core.ar.SensorOrientationProvider
import uk.conectiva.adasgps.domain.ar.CameraCatalog
import uk.conectiva.adasgps.domain.ar.OrientationProvider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ArModule {
    @Binds
    @Singleton
    abstract fun bindOrientationProvider(
        impl: SensorOrientationProvider
    ): OrientationProvider

    @Binds
    @Singleton
    abstract fun bindCameraCatalog(
        impl: CameraXCameraCatalog
    ): CameraCatalog
}
