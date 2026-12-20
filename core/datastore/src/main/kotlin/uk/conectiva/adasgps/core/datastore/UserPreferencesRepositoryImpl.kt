package uk.conectiva.adasgps.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import uk.conectiva.adasgps.core.common.DispatchersProvider
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.preferences.UserPreferences
import uk.conectiva.adasgps.domain.preferences.UserPreferencesRepository
import uk.conectiva.adasgps.domain.preferences.VehicleProfile
import java.io.IOException
import javax.inject.Inject

class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val dispatchers: DispatchersProvider
) : UserPreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it.toDomainModel() }
        .flowOn(dispatchers.io)

    override suspend fun setLanguage(language: Language) {
        dataStore.edit { it[PreferencesKeys.LANGUAGE] = language.tag }
    }

    override suspend fun setUnits(units: Units) {
        dataStore.edit { it[PreferencesKeys.UNITS] = units.toStringValue() }
    }

    override suspend fun setVehicleProfile(profile: VehicleProfile) {
        dataStore.edit { it[PreferencesKeys.VEHICLE_PROFILE] = profile.toStringValue() }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[PreferencesKeys.ONBOARDING_COMPLETED] = completed }
    }

    override suspend fun setPreferredCameraId(id: String?) {
        dataStore.edit {
            if (id.isNullOrBlank()) it.remove(PreferencesKeys.PREFERRED_CAMERA_ID)
            else it[PreferencesKeys.PREFERRED_CAMERA_ID] = id
        }
    }

    override suspend fun resetAll() {
        dataStore.edit { it.clear() }
    }
}
