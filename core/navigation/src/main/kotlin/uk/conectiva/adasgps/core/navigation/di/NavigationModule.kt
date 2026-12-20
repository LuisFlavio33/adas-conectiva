package uk.conectiva.adasgps.core.navigation.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import uk.conectiva.adasgps.core.navigation.MapboxNavigationEngine
import uk.conectiva.adasgps.domain.navigation.NavigationEngine
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NavigationModule {
    @Binds
    @Singleton
    abstract fun bindNavigationEngine(
        impl: MapboxNavigationEngine
    ): NavigationEngine
}
