package uk.conectiva.adasgps.core.search.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uk.conectiva.adasgps.core.search.MapboxPlaceSearchRepository
import uk.conectiva.adasgps.domain.search.PlaceSearchRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SearchModule {
    @Binds
    @Singleton
    abstract fun bindPlaceSearchRepository(
        impl: MapboxPlaceSearchRepository
    ): PlaceSearchRepository
}
