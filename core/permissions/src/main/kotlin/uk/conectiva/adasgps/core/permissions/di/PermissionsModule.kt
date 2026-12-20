package uk.conectiva.adasgps.core.permissions.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uk.conectiva.adasgps.core.permissions.CameraPermissionChecker
import uk.conectiva.adasgps.core.permissions.CameraPermissionCheckerImpl
import uk.conectiva.adasgps.core.permissions.LocationPermissionChecker
import uk.conectiva.adasgps.core.permissions.LocationPermissionCheckerImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PermissionsModule {
    @Binds
    @Singleton
    abstract fun bindLocationPermissionChecker(
        impl: LocationPermissionCheckerImpl
    ): LocationPermissionChecker

    @Binds
    @Singleton
    abstract fun bindCameraPermissionChecker(
        impl: CameraPermissionCheckerImpl
    ): CameraPermissionChecker
}
