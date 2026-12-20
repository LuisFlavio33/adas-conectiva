package uk.conectiva.adasgps.domain.preferences

import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setLanguage(language: Language)
    suspend fun setUnits(units: Units)
    suspend fun setVehicleProfile(profile: VehicleProfile)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setPreferredCameraId(id: String?)
    suspend fun resetAll()
}
