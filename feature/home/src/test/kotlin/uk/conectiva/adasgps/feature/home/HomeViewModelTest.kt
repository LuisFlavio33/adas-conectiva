package uk.conectiva.adasgps.feature.home

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import uk.conectiva.adasgps.core.navigation.NavigationForegroundService
import uk.conectiva.adasgps.core.testing.FakeCameraPermissionChecker
import uk.conectiva.adasgps.core.testing.FakeLocationPermissionChecker
import uk.conectiva.adasgps.core.testing.FakeLocationRepository
import uk.conectiva.adasgps.core.testing.FakeNavigationEngine
import uk.conectiva.adasgps.core.testing.FakePlaceSearchRepository
import uk.conectiva.adasgps.core.testing.FakeServiceStarter
import uk.conectiva.adasgps.core.testing.FakeSpeechSynthesizer
import uk.conectiva.adasgps.core.testing.FakeUserPreferencesRepository
import uk.conectiva.adasgps.domain.ar.ViewMode
import uk.conectiva.adasgps.domain.display.KeepScreenOnState
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.navigation.Maneuver
import uk.conectiva.adasgps.domain.navigation.ManeuverType
import uk.conectiva.adasgps.domain.navigation.Route
import uk.conectiva.adasgps.domain.navigation.TripProgress
import uk.conectiva.adasgps.domain.navigation.VoiceInstruction
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.search.Place
import uk.conectiva.adasgps.domain.search.SearchSuggestion

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var permission: FakeLocationPermissionChecker
    private lateinit var cameraPermission: FakeCameraPermissionChecker
    private lateinit var location: FakeLocationRepository
    private lateinit var prefs: FakeUserPreferencesRepository
    private lateinit var search: FakePlaceSearchRepository
    private lateinit var engine: FakeNavigationEngine
    private lateinit var speech: FakeSpeechSynthesizer
    private lateinit var services: FakeServiceStarter
    private lateinit var keepScreenOn: KeepScreenOnState

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        permission = FakeLocationPermissionChecker(fineGranted = true)
        cameraPermission = FakeCameraPermissionChecker(cameraGranted = true)
        location = FakeLocationRepository().apply { setLastKnown(sampleLocation()) }
        prefs = FakeUserPreferencesRepository()
        search = FakePlaceSearchRepository()
        engine = FakeNavigationEngine()
        speech = FakeSpeechSynthesizer()
        services = FakeServiceStarter()
        keepScreenOn = KeepScreenOnState()
    }

    @AfterEach
    fun teardown() { Dispatchers.resetMain() }

    private fun vm() = HomeViewModel(
        permissionChecker = permission,
        cameraPermissionChecker = cameraPermission,
        locationRepository = location,
        preferencesRepository = prefs,
        searchRepository = search,
        navigationEngine = engine,
        speech = speech,
        serviceStarter = services,
        keepScreenOn = keepScreenOn
    )

    private fun sampleLocation() = Location(
        latitude = 40.4168, longitude = -3.7038,
        altitudeMeters = null, accuracyMeters = null,
        speedMps = null, bearingDegrees = null,
        timestampMs = 1_700_000_000_000L
    )

    private fun samplePlace() = Place(
        id = "place-1", name = "Calle Mayor", address = "Madrid",
        coordinates = sampleLocation(), featureType = "address"
    )

    private fun sampleRoute() = Route(
        id = "r1",
        geometry = listOf(sampleLocation(), sampleLocation()),
        distanceMeters = 4200.0,
        durationSeconds = 720.0,
        maneuvers = listOf(
            Maneuver(ManeuverType.DEPART, null, "Salga", 0.0, sampleLocation()),
            Maneuver(ManeuverType.ARRIVE, null, "Llega", 4200.0, sampleLocation())
        )
    )

    @Test
    fun `initial state is Idle with FOLLOW_3D`() = runTest(testDispatcher) {
        val v = vm()
        val s = v.uiState.value as HomeUiState.Idle
        assertTrue(s.hasLocationPermission)
        assertEquals(CameraMode.FOLLOW_3D, s.cameraMode)
    }

    @Test
    fun `initial state reflects denied permission`() = runTest(testDispatcher) {
        permission.fineGranted = false
        val v = vm()
        assertFalse(v.uiState.value.hasLocationPermission)
    }

    @Test
    fun `onSearchFocused transitions Idle to Searching`() = runTest(testDispatcher) {
        val v = vm()
        v.onSearchFocused()
        assertTrue(v.uiState.value is HomeUiState.Searching)
    }

    @Test
    fun `onQueryChanged debounced suggest call propagates suggestions`() = runTest(testDispatcher) {
        search.suggestionsResult = Result.success(
            listOf(SearchSuggestion("s1", "Calle Mayor", "Madrid", "address", 100.0))
        )
        val v = vm()
        v.onSearchFocused()
        v.onQueryChanged("calle")
        advanceTimeBy(350L)
        advanceUntilIdle()
        val s = v.uiState.value as HomeUiState.Searching
        assertEquals(1, s.suggestions.size)
        assertEquals("Calle Mayor", s.suggestions.first().primaryText)
    }

    @Test
    fun `onCancelSearch returns to Idle`() = runTest(testDispatcher) {
        val v = vm()
        v.onSearchFocused()
        v.onCancelSearch()
        assertTrue(v.uiState.value is HomeUiState.Idle)
    }

    @Test
    fun `onSuggestionSelected with route success transitions to RoutePreview`() = runTest(testDispatcher) {
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        val s = v.uiState.value as HomeUiState.RoutePreview
        assertEquals("Calle Mayor", s.destination.name)
        assertEquals(4200.0, s.route.distanceMeters)
    }

    @Test
    fun `onSuggestionSelected with retrieve failure emits snackbar`() = runTest(testDispatcher) {
        search.retrieveResult = Result.failure(RuntimeException("net error"))
        val v = vm()
        v.onSearchFocused()
        v.effects.test {
            v.onSuggestionSelected("any")
            advanceUntilIdle()
            val effect = awaitItem()
            assertTrue(effect is HomeEffect.ShowMessage)
        }
    }

    @Test
    fun `onStartNavigation starts service engine and tts`() = runTest(testDispatcher) {
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        v.onStartNavigation()
        advanceUntilIdle()
        assertTrue(v.uiState.value is HomeUiState.Navigating)
        assertEquals(NavigationForegroundService::class.java, services.startedClass)
        assertEquals(sampleRoute().id, engine.startCalled?.id)
        assertTrue(speech.initialized != null)
    }

    @Test
    fun `tela ligada compartilhada acompanha o AR e a navegacao sem depender da HomeScreen`() =
        runTest(testDispatcher) {
            search.retrieveResult = Result.success(samplePlace())
            engine.routeResult = Result.success(sampleRoute())
            val v = vm()
            advanceUntilIdle()
            assertFalse(keepScreenOn.enabled.value)

            // AR liga e voltar ao mapa desliga.
            v.onToggleViewMode()
            advanceUntilIdle()
            assertTrue(keepScreenOn.enabled.value)
            v.onToggleViewMode()
            advanceUntilIdle()
            assertFalse(keepScreenOn.enabled.value)

            // Navegando (no mapa) liga. Abrir Ajustes destroi a HomeScreen, mas o ViewModel
            // continua na pilha: o valor compartilhado nao pode cair.
            v.onSearchFocused()
            v.onSuggestionSelected("place-1")
            advanceUntilIdle()
            v.onStartNavigation()
            advanceUntilIdle()
            assertEquals(ViewMode.MAP, v.uiState.value.viewMode)
            assertTrue(keepScreenOn.enabled.value)

            // Parar a navegacao desliga.
            v.onStopNavigation()
            advanceUntilIdle()
            assertFalse(keepScreenOn.enabled.value)
        }

    @Test
    fun `ao limpar o ViewModel a tela ligada compartilhada e liberada`() = runTest(testDispatcher) {
        val v = vm()
        v.onToggleViewMode()
        advanceUntilIdle()
        assertTrue(keepScreenOn.enabled.value)

        val onCleared = HomeViewModel::class.java.getDeclaredMethod("onCleared")
        onCleared.isAccessible = true
        onCleared.invoke(v)

        assertFalse(keepScreenOn.enabled.value)
    }

    @Test
    fun `Navigating receives tripProgress updates`() = runTest(testDispatcher) {
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        v.onStartNavigation()
        advanceUntilIdle()
        val progress = TripProgress(
            currentLocation = null,
            distanceRemainingMeters = 2000.0,
            durationRemainingSeconds = 360.0,
            etaEpochMs = 1_700_000_360_000L,
            currentManeuver = null,
            nextManeuver = null,
            isComplete = false,
            locationFresh = true
        )
        engine.tripProgressFlow.emit(progress)
        advanceUntilIdle()
        val s = v.uiState.value as HomeUiState.Navigating
        assertEquals(2000.0, s.progress?.distanceRemainingMeters)
    }

    @Test
    fun `Navigating speaks voice instructions`() = runTest(testDispatcher) {
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        v.onStartNavigation()
        advanceUntilIdle()
        engine.voiceFlow.emit(VoiceInstruction("Gire a la derecha", 200.0))
        advanceUntilIdle()
        assertEquals(listOf("Gire a la derecha"), speech.spoken)
    }

    @Test
    fun `Navigating reroutes on off-route after debounce`() = runTest(testDispatcher) {
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        v.onStartNavigation()
        advanceUntilIdle()
        engine.offRouteFlow.emit(Unit)
        advanceUntilIdle()
        assertEquals(2, engine.requestRouteCalls.size) // one for preview, one for reroute
    }

    @Test
    fun `onStopNavigation returns to Idle and stops dependencies`() = runTest(testDispatcher) {
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        v.onStartNavigation()
        advanceUntilIdle()
        v.onStopNavigation()
        advanceUntilIdle()
        assertTrue(v.uiState.value is HomeUiState.Idle)
        assertTrue(engine.stopCalled)
        assertEquals(NavigationForegroundService::class.java, services.stoppedClass)
        assertTrue(speech.stopped)
    }

    @Test
    fun `Navigating with isComplete progress returns to Idle and emits arrival snackbar`() = runTest(testDispatcher) {
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        v.onStartNavigation()
        advanceUntilIdle()
        v.effects.test {
            engine.tripProgressFlow.emit(
                TripProgress(
                    currentLocation = null,
                    distanceRemainingMeters = 0.0,
                    durationRemainingSeconds = 0.0,
                    etaEpochMs = System.currentTimeMillis(),
                    currentManeuver = null,
                    nextManeuver = null,
                    isComplete = true,
                    locationFresh = true
                )
            )
            advanceUntilIdle()
            assertTrue(v.uiState.value is HomeUiState.Idle)
            val msg = awaitItem() as HomeEffect.ShowMessage
            assertEquals(HomeMessage.Arrived, msg.message)
        }
    }

    @Test
    fun `onToggle2D3D cycles even in Searching state`() = runTest(testDispatcher) {
        val v = vm()
        v.onSearchFocused()
        v.onToggle2D3D()
        assertEquals(CameraMode.FOLLOW_2D, v.uiState.value.cameraMode)
        v.onToggle2D3D()
        assertEquals(CameraMode.FOLLOW_3D, v.uiState.value.cameraMode)
    }

    @Test
    fun `onUserGesturedMap sets FREE`() = runTest(testDispatcher) {
        val v = vm()
        v.onUserGesturedMap()
        assertEquals(CameraMode.FREE, v.uiState.value.cameraMode)
    }

    @Test
    fun `initial viewMode is MAP`() = runTest(testDispatcher) {
        val v = vm()
        assertEquals(ViewMode.MAP, v.uiState.value.viewMode)
    }

    @Test
    fun `onToggleViewMode from MAP to AR with camera granted`() = runTest(testDispatcher) {
        cameraPermission.cameraGranted = true
        val v = vm()
        v.onToggleViewMode()
        assertEquals(ViewMode.AR, v.uiState.value.viewMode)
    }

    @Test
    fun `onToggleViewMode from AR to MAP always works`() = runTest(testDispatcher) {
        cameraPermission.cameraGranted = true
        val v = vm()
        v.onToggleViewMode() // -> AR
        cameraPermission.cameraGranted = false
        v.onToggleViewMode() // AR -> MAP (no checks)
        assertEquals(ViewMode.MAP, v.uiState.value.viewMode)
    }

    @Test
    fun `onToggleViewMode to AR without camera permission emits RequestCameraPermission`() = runTest(testDispatcher) {
        cameraPermission.cameraGranted = false
        val v = vm()
        v.effects.test {
            v.onToggleViewMode()
            val effect = awaitItem()
            assertTrue(effect is HomeEffect.RequestCameraPermission)
            assertEquals(ViewMode.MAP, v.uiState.value.viewMode) // unchanged
        }
    }

    @Test
    fun `onToggleViewMode preserves variant Idle to Idle`() = runTest(testDispatcher) {
        val v = vm()
        v.onToggleViewMode()
        assertTrue(v.uiState.value is HomeUiState.Idle)
    }

    @Test
    fun `onSearchFocused from AR forces MAP`() = runTest(testDispatcher) {
        val v = vm()
        v.onToggleViewMode() // Idle(AR)
        v.onSearchFocused()
        val s = v.uiState.value as HomeUiState.Searching
        assertEquals(ViewMode.MAP, s.viewMode)
    }

    @Test
    fun `onToggleViewMode preserves viewMode through camera mode mutations`() = runTest(testDispatcher) {
        val v = vm()
        v.onToggleViewMode() // -> AR
        v.onToggle2D3D()
        assertEquals(ViewMode.AR, v.uiState.value.viewMode)
    }

    @Test
    fun `onSuggestionSelected with retrieve failure emits DestinationUnavailable`() = runTest(testDispatcher) {
        search.retrieveResult = Result.failure(RuntimeException("net error"))
        val v = vm()
        v.onSearchFocused()
        v.effects.test {
            v.onSuggestionSelected("any")
            advanceUntilIdle()
            assertEquals(HomeEffect.ShowMessage(HomeMessage.DestinationUnavailable), awaitItem())
        }
    }

    @Test
    fun `search error is exposed as SearchFailed with the exception message`() = runTest(testDispatcher) {
        search.suggestionsResult = Result.failure(RuntimeException("sem rede"))
        val v = vm()
        v.onSearchFocused()
        v.onQueryChanged("rua")
        advanceTimeBy(350L)
        advanceUntilIdle()
        val s = v.uiState.value as HomeUiState.Searching
        assertEquals(HomeMessage.SearchFailed("sem rede"), s.error)
    }

    @Test
    fun `search suggestions use the language chosen by the user`() = runTest(testDispatcher) {
        prefs.setLanguage(Language.PORTUGUESE)
        search.suggestionsResult = Result.success(emptyList())
        val v = vm()
        v.onSearchFocused()
        v.onQueryChanged("rua")
        advanceTimeBy(350L)
        advanceUntilIdle()
        assertEquals(listOf<String?>("pt"), search.suggestLanguages)
    }

    @Test
    fun `route request uses the language chosen by the user`() = runTest(testDispatcher) {
        prefs.setLanguage(Language.PORTUGUESE)
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        assertEquals(listOf("pt"), engine.requestRouteLanguages)
    }

    @Test
    fun `voice guidance is initialised with the language chosen by the user`() = runTest(testDispatcher) {
        prefs.setLanguage(Language.ENGLISH)
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        v.onStartNavigation()
        advanceUntilIdle()
        assertEquals("en", speech.initialized?.language)
    }

    @Test
    fun `onCameraPermissionResult granted abre o AR sem pedir a permissao de novo`() = runTest(testDispatcher) {
        cameraPermission.cameraGranted = false
        val v = vm()
        v.effects.test {
            v.onToggleViewMode()
            assertTrue(awaitItem() is HomeEffect.RequestCameraPermission)

            cameraPermission.cameraGranted = true
            v.onCameraPermissionResult(granted = true)

            assertEquals(ViewMode.AR, v.uiState.value.viewMode)
            assertTrue(v.uiState.value.hasCameraPermission)
            expectNoEvents()
        }
    }

    @Test
    fun `onCameraPermissionResult negada abre o AR mesmo assim para mostrar o aviso com atalho aos ajustes`() =
        runTest(testDispatcher) {
            // Depois de "nao perguntar de novo" o launcher devolve granted=false sem mostrar dialogo:
            // o botao do AR nao pode ficar mudo; o AR abre e a tela mostra CameraDeniedOverlay.
            cameraPermission.cameraGranted = false
            val v = vm()
            v.effects.test {
                v.onToggleViewMode()
                assertTrue(awaitItem() is HomeEffect.RequestCameraPermission)

                v.onCameraPermissionResult(granted = false)

                assertEquals(ViewMode.AR, v.uiState.value.viewMode)
                assertFalse(v.uiState.value.hasCameraPermission)
                expectNoEvents()
            }
        }

    @Test
    fun `onCameraPermissionResult negada na previa da rota abre o AR sem perder a rota`() = runTest(testDispatcher) {
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        cameraPermission.cameraGranted = false
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        assertTrue(v.uiState.value is HomeUiState.RoutePreview)

        v.onCameraPermissionResult(granted = false)

        val state = v.uiState.value
        assertTrue(state is HomeUiState.RoutePreview)
        assertEquals(ViewMode.AR, state.viewMode)
        assertFalse(state.hasCameraPermission)
    }

    @Test
    fun `onCameraPermissionResult negada durante a busca continua no mapa`() = runTest(testDispatcher) {
        cameraPermission.cameraGranted = false
        val v = vm()
        v.onSearchFocused()

        v.onCameraPermissionResult(granted = false)

        assertTrue(v.uiState.value is HomeUiState.Searching)
        assertEquals(ViewMode.MAP, v.uiState.value.viewMode)
    }

    @Test
    fun `iniciar a navegacao abre no mapa mesmo que a previa estivesse no AR`() = runTest(testDispatcher) {
        search.retrieveResult = Result.success(samplePlace())
        engine.routeResult = Result.success(sampleRoute())
        val v = vm()
        v.onSearchFocused()
        v.onSuggestionSelected("place-1")
        advanceUntilIdle()
        v.onToggleViewMode() // previa -> AR
        assertEquals(ViewMode.AR, v.uiState.value.viewMode)

        v.onStartNavigation()
        advanceUntilIdle()

        val s = v.uiState.value as HomeUiState.Navigating
        assertEquals(ViewMode.MAP, s.viewMode)
    }
}
