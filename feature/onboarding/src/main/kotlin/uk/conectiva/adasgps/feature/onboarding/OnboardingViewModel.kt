package uk.conectiva.adasgps.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.preferences.UserPreferences
import uk.conectiva.adasgps.domain.preferences.VehicleProfile
import uk.conectiva.adasgps.domain.preferences.usecase.CompleteOnboardingUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.ObserveUserPreferencesUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetLanguageUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetUnitsUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetVehicleProfileUseCase
import javax.inject.Inject
import uk.conectiva.adasgps.core.common.AppLocales
import uk.conectiva.adasgps.domain.preferences.applicationLocaleTags

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    observePrefs: ObserveUserPreferencesUseCase,
    private val setLanguage: SetLanguageUseCase,
    private val setUnits: SetUnitsUseCase,
    private val setVehicleProfile: SetVehicleProfileUseCase,
    private val completeOnboarding: CompleteOnboardingUseCase
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = observePrefs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences.Default
        )

    fun onLanguageSelected(language: Language) {
        viewModelScope.launch {
            setLanguage(language)
            applyLocale(language)
        }
    }

    fun onUnitsSelected(units: Units) {
        viewModelScope.launch { setUnits(units) }
    }

    fun onVehicleProfileSelected(profile: VehicleProfile) {
        viewModelScope.launch { setVehicleProfile(profile) }
    }

    fun onFinish() {
        viewModelScope.launch { completeOnboarding() }
    }

    private fun applyLocale(language: Language) {
        AppLocales.apply(language.applicationLocaleTags)
    }
}
