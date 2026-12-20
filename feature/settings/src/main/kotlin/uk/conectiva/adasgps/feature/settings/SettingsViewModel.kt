package uk.conectiva.adasgps.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.conectiva.adasgps.domain.ar.CameraCatalog
import uk.conectiva.adasgps.domain.ar.CameraOption
import uk.conectiva.adasgps.domain.ar.sortedByPriority
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.preferences.VehicleProfile
import uk.conectiva.adasgps.domain.preferences.usecase.ObserveUserPreferencesUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.ResetOnboardingUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetLanguageUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetPreferredCameraUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetUnitsUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetVehicleProfileUseCase
import javax.inject.Inject
import uk.conectiva.adasgps.core.common.AppLocales
import uk.conectiva.adasgps.domain.preferences.applicationLocaleTags

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observePrefs: ObserveUserPreferencesUseCase,
    private val setLanguage: SetLanguageUseCase,
    private val setUnits: SetUnitsUseCase,
    private val setVehicleProfile: SetVehicleProfileUseCase,
    private val resetOnboarding: ResetOnboardingUseCase,
    private val setPreferredCamera: SetPreferredCameraUseCase,
    private val cameraCatalog: CameraCatalog
) : ViewModel() {

    private val _cameras = MutableStateFlow<List<CameraOption>?>(null)

    /**
     * Cameras que o aparelho oferece, em ordem de prioridade. `null` enquanto a lista ainda
     * esta sendo carregada; lista vazia quando nenhuma camera foi encontrada.
     */
    val cameras: StateFlow<List<CameraOption>?> = _cameras.asStateFlow()

    private val _cameraRestartNeeded = MutableStateFlow(false)

    /**
     * Verdadeiro quando o sistema enxerga uma câmera (ex.: USB plugada depois) que o CameraX não
     * enxerga: a lista do CameraX só é atualizada ao reiniciar o app.
     */
    val cameraRestartNeeded: StateFlow<Boolean> = _cameraRestartNeeded.asStateFlow()

    val uiState: StateFlow<SettingsUiState> = observePrefs()
        .map { SettingsUiState.Loaded(it) as SettingsUiState }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState.Loading
        )

    fun onLanguageSelected(language: Language) {
        viewModelScope.launch {
            setLanguage(language)
            AppLocales.apply(language.applicationLocaleTags)
        }
    }

    fun onUnitsSelected(units: Units) {
        viewModelScope.launch { setUnits(units) }
    }

    fun onVehicleProfileSelected(profile: VehicleProfile) {
        viewModelScope.launch { setVehicleProfile(profile) }
    }

    fun onCameraSelected(cameraId: String?) {
        viewModelScope.launch { setPreferredCamera(cameraId) }
    }

    /**
     * Consulta de novo as cameras. A lista do CameraX é fixa desde a inicialização do app, então
     * uma câmera USB plugada depois não entra nela; isso é detectado comparando com o sistema
     * ([cameraRestartNeeded]) e só um reinício do app resolve.
     */
    fun refreshCameras() {
        viewModelScope.launch {
            _cameraRestartNeeded.value = try {
                cameraCatalog.undetectedCameraIds().isNotEmpty()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            _cameras.value = try {
                cameraCatalog.availableCameras().sortedByPriority()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    fun onResetOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            resetOnboarding()
            onDone()
        }
    }
}
