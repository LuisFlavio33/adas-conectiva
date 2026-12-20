package uk.conectiva.adasgps.core.location.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uk.conectiva.adasgps.core.location.FusedLocationRepository
import uk.conectiva.adasgps.domain.location.LocationRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LocationModule {
    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        impl: FusedLocationRepository
    ): LocationRepository
}
