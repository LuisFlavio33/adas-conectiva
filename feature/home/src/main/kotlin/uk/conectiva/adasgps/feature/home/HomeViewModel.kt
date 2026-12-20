package uk.conectiva.adasgps.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uk.conectiva.adasgps.core.common.ServiceStarter
import uk.conectiva.adasgps.core.navigation.NavigationForegroundService
import uk.conectiva.adasgps.core.permissions.CameraPermissionChecker
import uk.conectiva.adasgps.core.permissions.LocationPermissionChecker
import uk.conectiva.adasgps.domain.ar.ViewMode
import uk.conectiva.adasgps.domain.display.KeepScreenOnState
import uk.conectiva.adasgps.domain.location.LocationRepository
import uk.conectiva.adasgps.domain.navigation.NavigationEngine
import uk.conectiva.adasgps.domain.navigation.Route
import uk.conectiva.adasgps.domain.navigation.TripProgress
import uk.conectiva.adasgps.domain.navigation.toRoutingProfile
import uk.conectiva.adasgps.domain.preferences.UserPreferencesRepository
import uk.conectiva.adasgps.domain.preferences.effectiveTag
import uk.conectiva.adasgps.domain.search.Place
import uk.conectiva.adasgps.domain.search.PlaceSearchRepository
import uk.conectiva.adasgps.domain.search.SearchSuggestion
import uk.conectiva.adasgps.domain.tts.QueueMode
import uk.conectiva.adasgps.domain.tts.SpeechSynthesizer
import java.util.Locale
import javax.inject.Inject

sealed interface HomeUiState {
    val hasLocationPermission: Boolean
    val hasCameraPermission: Boolean
    val cameraMode: CameraMode
    val viewMode: ViewMode

    data class Idle(
        override val hasLocationPermission: Boolean,
        override val hasCameraPermission: Boolean,
        override val cameraMode: CameraMode,
        override val viewMode: ViewMode = ViewMode.MAP
    ) : HomeUiState

    data class Searching(
        override val hasLocationPermission: Boolean,
        override val hasCameraPermission: Boolean,
        override val cameraMode: CameraMode,
        val query: String,
        val suggestions: List<SearchSuggestion>,
        val isLoading: Boolean,
        val error: HomeMessage? = null,
        override val viewMode: ViewMode = ViewMode.MAP
    ) : HomeUiState

    data class RoutePreview(
        override val hasLocationPermission: Boolean,
        override val hasCameraPermission: Boolean,
        override val cameraMode: CameraMode,
        val destination: Place,
        val route: Route,
        val isComputing: Boolean = false,
        override val viewMode: ViewMode = ViewMode.MAP
    ) : HomeUiState

    data class Navigating(
        override val hasLocationPermission: Boolean,
        override val hasCameraPermission: Boolean,
        override val cameraMode: CameraMode,
        val route: Route,
        val progress: TripProgress?,
        val isOffRoute: Boolean = false,
        override val viewMode: ViewMode = ViewMode.MAP
    ) : HomeUiState
}

private sealed interface SearchOutcome {
    data class Found(val suggestions: List<SearchSuggestion>) : SearchOutcome
    data class Failed(val detail: String?) : SearchOutcome
}

/** A tela deve ficar ligada durante o AR e a navegação (o mapa parado não precisa). */
val HomeUiState.keepScreenOn: Boolean
    get() = viewMode == ViewMode.AR || this is HomeUiState.Navigating

sealed interface HomeEffect {
    data class ShowMessage(val message: HomeMessage) : HomeEffect
    data object RequestPostNotifications : HomeEffect
    data object RequestCameraPermission : HomeEffect
}

@OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val permissionChecker: LocationPermissionChecker,
    private val cameraPermissionChecker: CameraPermissionChecker,
    private val locationRepository: LocationRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val searchRepository: PlaceSearchRepository,
    private val navigationEngine: NavigationEngine,
    private val speech: SpeechSynthesizer,
    private val serviceStarter: ServiceStarter,
    private val keepScreenOn: KeepScreenOnState
) : ViewModel() {

    private val _uiState: MutableStateFlow<HomeUiState> = MutableStateFlow(
        HomeUiState.Idle(
            hasLocationPermission = permissionChecker.hasFineLocation(),
            hasCameraPermission = cameraPermissionChecker.hasCamera(),
            cameraMode = CameraMode.FOLLOW_3D
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<HomeEffect>(extraBufferCapacity = 4)
    val effects = _effects.asSharedFlow()

    private val queryFlow = MutableStateFlow("")
    private var lastReroute: Long = 0L
    private var observerJob: Job? = null

    init {
        // A decisão de manter a tela ligada fica aqui, no ViewModel (que sobrevive a abrir Ajustes),
        // e a Activity aplica a flag; assim ela não se perde quando a HomeScreen sai da composição.
        _uiState
            .map { it.keepScreenOn }
            .distinctUntilChanged()
            .onEach { keepScreenOn.set(it) }
            .launchIn(viewModelScope)

        queryFlow
            .debounce(300L)
            .flatMapLatest { q ->
                if (q.isBlank()) flowOf<SearchOutcome>(SearchOutcome.Found(emptyList()))
                else searchRepository.suggest(
                    q,
                    runCatching { /* proximity not awaited synchronously here */ null }.getOrNull(),
                    currentLanguageTag()
                )
                    .map<List<SearchSuggestion>, SearchOutcome> { SearchOutcome.Found(it) }
                    .catch { e -> emit(SearchOutcome.Failed(e.message)) }
            }
            .onEach { outcome ->
                _uiState.update { s ->
                    if (s !is HomeUiState.Searching) return@update s
                    when (outcome) {
                        is SearchOutcome.Found ->
                            s.copy(suggestions = outcome.suggestions, isLoading = false, error = null)
                        is SearchOutcome.Failed -> s.copy(
                            suggestions = emptyList(),
                            isLoading = false,
                            error = HomeMessage.SearchFailed(outcome.detail)
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun refreshPermissionState() {
        val locationGranted = permissionChecker.hasFineLocation()
        val cameraGranted = cameraPermissionChecker.hasCamera()
        _uiState.update { current ->
            when (current) {
                is HomeUiState.Idle -> current.copy(
                    hasLocationPermission = locationGranted,
                    hasCameraPermission = cameraGranted
                )
                is HomeUiState.Searching -> current.copy(
                    hasLocationPermission = locationGranted,
                    hasCameraPermission = cameraGranted
                )
                is HomeUiState.RoutePreview -> current.copy(
                    hasLocationPermission = locationGranted,
                    hasCameraPermission = cameraGranted
                )
                is HomeUiState.Navigating -> current.copy(
                    hasLocationPermission = locationGranted,
                    hasCameraPermission = cameraGranted
                )
            }
        }
    }

    fun onRecenter() = mutateCamera(CameraMode.FOLLOW_3D)
    fun onToggle2D3D() = mutateCamera(
        when (_uiState.value.cameraMode) {
            CameraMode.FOLLOW_2D -> CameraMode.FOLLOW_3D
            CameraMode.FOLLOW_3D -> CameraMode.FOLLOW_2D
            CameraMode.FREE -> CameraMode.FOLLOW_3D
        }
    )
    fun onUserGesturedMap() = mutateCamera(CameraMode.FREE)

    fun onToggleViewMode() {
        val current = _uiState.value
        val target = if (current.viewMode == ViewMode.MAP) ViewMode.AR else ViewMode.MAP

        if (target == ViewMode.AR && !current.hasCameraPermission) {
            _effects.tryEmit(HomeEffect.RequestCameraPermission)
            return
        }

        _uiState.update { s ->
            when (s) {
                is HomeUiState.Idle -> s.copy(viewMode = target)
                is HomeUiState.Searching -> s   // searching is always MAP — no-op
                is HomeUiState.RoutePreview -> s.copy(viewMode = target)
                is HomeUiState.Navigating -> s.copy(viewMode = target)
            }
        }
    }

    /**
     * Resultado do pedido de permissão da câmera (única fonte do pedido). Entra no AR direto, sem
     * passar por [onToggleViewMode], que pediria a permissão de novo porque o estado ainda não
     * refletia o resultado.
     *
     * Também entra no AR quando negada: depois de "não perguntar de novo" o sistema devolve a
     * negação sem mostrar diálogo, e o botão do AR ficaria mudo. No AR sem permissão a tela mostra
     * o aviso com o atalho para os ajustes do sistema (e o botão de voltar ao mapa).
     */
    @Suppress("UNUSED_PARAMETER")
    fun onCameraPermissionResult(granted: Boolean) {
        refreshPermissionState()
        _uiState.update { s ->
            when (s) {
                is HomeUiState.Idle -> s.copy(viewMode = ViewMode.AR)
                is HomeUiState.Searching -> s
                is HomeUiState.RoutePreview -> s.copy(viewMode = ViewMode.AR)
                is HomeUiState.Navigating -> s.copy(viewMode = ViewMode.AR)
            }
        }
    }

    private fun mutateCamera(mode: CameraMode) {
        _uiState.update { s ->
            when (s) {
                is HomeUiState.Idle -> s.copy(cameraMode = mode)
                is HomeUiState.Searching -> s.copy(cameraMode = mode)
                is HomeUiState.RoutePreview -> s.copy(cameraMode = mode)
                is HomeUiState.Navigating -> s.copy(cameraMode = mode)
            }
        }
    }

    fun onSearchFocused() {
        val s = _uiState.value
        _uiState.value = HomeUiState.Searching(
            hasLocationPermission = s.hasLocationPermission,
            hasCameraPermission = s.hasCameraPermission,
            cameraMode = s.cameraMode,
            query = "",
            suggestions = emptyList(),
            isLoading = false,
            viewMode = ViewMode.MAP
        )
        queryFlow.value = ""
    }

    fun onQueryChanged(query: String) {
        val s = _uiState.value as? HomeUiState.Searching ?: return
        _uiState.value = s.copy(query = query, isLoading = query.isNotBlank())
        queryFlow.value = query
    }

    fun onCancelSearch() {
        val s = _uiState.value
        _uiState.value = HomeUiState.Idle(
            hasLocationPermission = s.hasLocationPermission,
            hasCameraPermission = s.hasCameraPermission,
            cameraMode = s.cameraMode,
            viewMode = s.viewMode
        )
        queryFlow.value = ""
    }

    fun onSuggestionSelected(suggestionId: String) {
        val s = _uiState.value as? HomeUiState.Searching ?: return
        viewModelScope.launch {
            val placeResult = searchRepository.retrieve(suggestionId)
            val place = placeResult.getOrElse {
                _effects.tryEmit(HomeEffect.ShowMessage(HomeMessage.DestinationUnavailable))
                return@launch
            }
            val here = runCatching { locationRepository.lastKnown.first() }.getOrNull()
            if (here == null) {
                _effects.tryEmit(HomeEffect.ShowMessage(HomeMessage.NoLocation))
                return@launch
            }
            val prefs = preferencesRepository.preferences.first()
            val languageTag = prefs.language.effectiveTag(Locale.getDefault().toLanguageTag())
            val routeResult = navigationEngine.requestRoute(
                origin = here,
                destination = place,
                profile = prefs.vehicleProfile.toRoutingProfile(),
                languageTag = languageTag
            )
            val route = routeResult.getOrElse { err ->
                val msg = err.message?.take(220) ?: "?"
                _effects.tryEmit(HomeEffect.ShowMessage(HomeMessage.RouteFailed(msg)))
                _uiState.value = HomeUiState.Idle(
                    hasLocationPermission = s.hasLocationPermission,
                    hasCameraPermission = s.hasCameraPermission,
                    cameraMode = s.cameraMode,
                    viewMode = s.viewMode
                )
                return@launch
            }
            _uiState.value = HomeUiState.RoutePreview(
                hasLocationPermission = s.hasLocationPermission,
                hasCameraPermission = s.hasCameraPermission,
                cameraMode = s.cameraMode,
                destination = place,
                route = route,
                viewMode = ViewMode.MAP
            )
        }
    }

    fun onCancelPreview() {
        val s = _uiState.value
        _uiState.value = HomeUiState.Idle(
            hasLocationPermission = s.hasLocationPermission,
            hasCameraPermission = s.hasCameraPermission,
            cameraMode = s.cameraMode,
            viewMode = s.viewMode
        )
    }

    fun onStartNavigation() {
        val s = _uiState.value as? HomeUiState.RoutePreview ?: return
        viewModelScope.launch {
            val prefs = preferencesRepository.preferences.first()
            val locale = Locale.forLanguageTag(
                prefs.language.effectiveTag(Locale.getDefault().toLanguageTag())
            )
            val ttsOk = speech.init(locale)
            if (!ttsOk) _effects.tryEmit(HomeEffect.ShowMessage(HomeMessage.VoiceUnavailable))

            serviceStarter.startForeground(NavigationForegroundService::class.java)
            navigationEngine.startTripSession(s.route)

            _uiState.value = HomeUiState.Navigating(
                hasLocationPermission = s.hasLocationPermission,
                hasCameraPermission = s.hasCameraPermission,
                cameraMode = CameraMode.FOLLOW_3D,
                route = s.route,
                progress = null,
                viewMode = ViewMode.MAP // a navegação sempre abre no mapa; o AR é só pelo botão
            )

            observerJob?.cancel()
            observerJob = launch {
                launch {
                    navigationEngine.tripProgress.collect { progress ->
                        _uiState.update { current ->
                            if (current is HomeUiState.Navigating) current.copy(progress = progress) else current
                        }
                        if (progress.isComplete) {
                            stopNavigationInternal(completed = true)
                        }
                    }
                }
                launch {
                    navigationEngine.voiceInstructions.collect { vi ->
                        speech.speak(vi.text, QueueMode.FLUSH)
                    }
                }
                launch {
                    navigationEngine.offRouteEvents.collect {
                        val now = System.currentTimeMillis()
                        if (now - lastReroute < REROUTE_DEBOUNCE_MS) return@collect
                        lastReroute = now
                        val current = _uiState.value as? HomeUiState.Navigating ?: return@collect
                        _uiState.value = current.copy(isOffRoute = true)
                        val here = runCatching { locationRepository.lastKnown.first() }.getOrNull()
                            ?: return@collect
                        val newRoute = navigationEngine.requestRoute(
                            origin = here,
                            destination = current.route.destinationPlace(),
                            profile = prefs.vehicleProfile.toRoutingProfile(),
                            languageTag = locale.toLanguageTag()
                        ).getOrNull()
                        if (newRoute != null) {
                            _uiState.update { st ->
                                if (st is HomeUiState.Navigating) st.copy(route = newRoute, isOffRoute = false) else st
                            }
                        }
                    }
                }
            }
        }
    }

    fun onStopNavigation() {
        viewModelScope.launch { stopNavigationInternal(completed = false) }
    }

    private fun stopNavigationInternal(completed: Boolean) {
        observerJob?.cancel()
        observerJob = null
        navigationEngine.stopTripSession()
        serviceStarter.stop(NavigationForegroundService::class.java)
        speech.stop()
        val s = _uiState.value
        _uiState.value = HomeUiState.Idle(
            hasLocationPermission = s.hasLocationPermission,
            hasCameraPermission = s.hasCameraPermission,
            cameraMode = s.cameraMode,
            viewMode = s.viewMode
        )
        if (completed) _effects.tryEmit(HomeEffect.ShowMessage(HomeMessage.Arrived))
    }

    private suspend fun currentLanguageTag(): String =
        preferencesRepository.preferences.first()
            .language.effectiveTag(Locale.getDefault().toLanguageTag())

    private fun Route.destinationPlace(): Place {
        val last = geometry.last()
        return Place(
            id = "route-dest-$id",
            name = "Destino",
            address = null,
            coordinates = last,
            featureType = null
        )
    }

    // Convenience flows/accessors for HomeScreen
    val unitsFlow = preferencesRepository.preferences.map { it.units }
    val preferredCameraIdFlow = preferencesRepository.preferences
        .map { it.preferredCameraId }
        .distinctUntilChanged()
    val lastKnownFlow = locationRepository.lastKnown

    override fun onCleared() {
        // A Home saiu de vez da pilha: nada mais justifica manter a tela ligada.
        keepScreenOn.set(false)
        super.onCleared()
    }

    companion object {
        private const val REROUTE_DEBOUNCE_MS = 5_000L
    }
}
