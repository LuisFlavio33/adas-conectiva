package uk.conectiva.adasgps.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import uk.conectiva.adasgps.core.datastore.UserPreferencesRepositoryImpl
import uk.conectiva.adasgps.domain.preferences.UserPreferencesRepository
import javax.inject.Singleton

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences"
)

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    @Provides
    @Singleton
    fun provideUserPreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.userPreferencesDataStore
}

@Module
@InstallIn(SingletonComponent::class)
abstract class UserPreferencesRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository
}
