package uk.conectiva.adasgps.feature.settings

import uk.conectiva.adasgps.domain.preferences.UserPreferences

sealed interface SettingsUiState {
    object Loading : SettingsUiState
    data class Loaded(val preferences: UserPreferences) : SettingsUiState
}
