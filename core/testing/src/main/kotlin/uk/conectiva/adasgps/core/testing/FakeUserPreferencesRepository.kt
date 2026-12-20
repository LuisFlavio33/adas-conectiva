package uk.conectiva.adasgps.core.testing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.preferences.UserPreferences
import uk.conectiva.adasgps.domain.preferences.UserPreferencesRepository
import uk.conectiva.adasgps.domain.preferences.VehicleProfile

class FakeUserPreferencesRepository(
    initial: UserPreferences = UserPreferences.Default
) : UserPreferencesRepository {

    private val _state = MutableStateFlow(initial)
    val state: StateFlow<UserPreferences> = _state.asStateFlow()

    override val preferences: StateFlow<UserPreferences> = state

    override suspend fun setLanguage(language: Language) {
        _state.update { it.copy(language = language) }
    }

    override suspend fun setUnits(units: Units) {
        _state.update { it.copy(units = units) }
    }

    override suspend fun setVehicleProfile(profile: VehicleProfile) {
        _state.update { it.copy(vehicleProfile = profile) }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        _state.update { it.copy(onboardingCompleted = completed) }
    }

    override suspend fun setPreferredCameraId(id: String?) {
        _state.update { it.copy(preferredCameraId = id) }
    }

    override suspend fun resetAll() {
        _state.value = UserPreferences.Default
    }
}
