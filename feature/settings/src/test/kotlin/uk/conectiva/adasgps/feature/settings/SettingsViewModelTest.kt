package uk.conectiva.adasgps.feature.settings

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import uk.conectiva.adasgps.core.testing.FakeCameraCatalog
import uk.conectiva.adasgps.core.testing.FakeUserPreferencesRepository
import uk.conectiva.adasgps.domain.ar.CameraFacing
import uk.conectiva.adasgps.domain.ar.CameraOption
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.preferences.UserPreferences
import uk.conectiva.adasgps.domain.preferences.VehicleProfile
import uk.conectiva.adasgps.domain.preferences.usecase.ObserveUserPreferencesUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.ResetOnboardingUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetPreferredCameraUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetLanguageUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetUnitsUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetVehicleProfileUseCase

class SettingsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val catalog = FakeCameraCatalog()

    private fun vmWith(
        fake: FakeUserPreferencesRepository = FakeUserPreferencesRepository()
    ): Pair<SettingsViewModel, FakeUserPreferencesRepository> {
        val vm = SettingsViewModel(
            observePrefs = ObserveUserPreferencesUseCase(fake),
            setLanguage = SetLanguageUseCase(fake),
            setUnits = SetUnitsUseCase(fake),
            setVehicleProfile = SetVehicleProfileUseCase(fake),
            resetOnboarding = ResetOnboardingUseCase(fake),
            setPreferredCamera = SetPreferredCameraUseCase(fake),
            cameraCatalog = catalog
        )
        return vm to fake
    }

    @Test
    fun `uiState eventually emits Loaded with preferences`() = runTest(dispatcher) {
        val (vm, _) = vmWith()
        vm.uiState.test {
            // Skip Loading; assert we reach Loaded
            var current = awaitItem()
            if (current is SettingsUiState.Loading) {
                current = awaitItem()
            }
            assertTrue(current is SettingsUiState.Loaded)
            assertEquals(UserPreferences.Default, (current as SettingsUiState.Loaded).preferences)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onLanguageSelected persists`() = runTest(dispatcher) {
        val (vm, fake) = vmWith()
        vm.onLanguageSelected(Language.ENGLISH)
        assertEquals(Language.ENGLISH, fake.state.value.language)
    }

    @Test
    fun `onUnitsSelected persists`() = runTest(dispatcher) {
        val (vm, fake) = vmWith()
        vm.onUnitsSelected(Units.IMPERIAL)
        assertEquals(Units.IMPERIAL, fake.state.value.units)
    }

    @Test
    fun `onVehicleProfileSelected persists`() = runTest(dispatcher) {
        val (vm, fake) = vmWith()
        vm.onVehicleProfileSelected(VehicleProfile.BICYCLE)
        assertEquals(VehicleProfile.BICYCLE, fake.state.value.vehicleProfile)
    }

    @Test
    fun `onCameraSelected persiste a camera escolhida`() = runTest(dispatcher) {
        val (vm, fake) = vmWith()
        vm.onCameraSelected("2")
        assertEquals("2", fake.state.value.preferredCameraId)
    }

    @Test
    fun `onCameraSelected null volta ao modo automatico`() = runTest(dispatcher) {
        val (vm, fake) = vmWith(
            FakeUserPreferencesRepository(UserPreferences.Default.copy(preferredCameraId = "2"))
        )
        vm.onCameraSelected(null)
        assertNull(fake.state.value.preferredCameraId)
    }

    @Test
    fun `cameras comecam como nulo e depois listam em ordem de prioridade`() = runTest(dispatcher) {
        val front = CameraOption("1", CameraFacing.FRONT)
        val back = CameraOption("0", CameraFacing.BACK)
        val usb = CameraOption("2", CameraFacing.EXTERNAL)
        catalog.cameras = listOf(front, usb, back)
        val (vm, _) = vmWith()

        assertNull(vm.cameras.value)
        vm.refreshCameras()

        assertEquals(listOf(usb, back, front), vm.cameras.value)
    }

    @Test
    fun `camera conectada que o CameraX nao ve marca reinicio necessario`() = runTest(dispatcher) {
        catalog.cameras = listOf(CameraOption("0", CameraFacing.BACK))
        catalog.undetected = listOf("5")
        val (vm, _) = vmWith()

        assertFalse(vm.cameraRestartNeeded.value)
        vm.refreshCameras()

        assertTrue(vm.cameraRestartNeeded.value)
    }

    @Test
    fun `sem camera nao detectada o reinicio nao e pedido e some quando a camera passa a ser vista`() =
        runTest(dispatcher) {
            catalog.undetected = listOf("5")
            val (vm, _) = vmWith()
            vm.refreshCameras()
            assertTrue(vm.cameraRestartNeeded.value)

            catalog.undetected = emptyList()
            vm.refreshCameras()
            assertFalse(vm.cameraRestartNeeded.value)
        }

    @Test
    fun `sem cameras a lista carregada e vazia e nao nula`() = runTest(dispatcher) {
        catalog.cameras = emptyList()
        val (vm, _) = vmWith()
        vm.refreshCameras()
        assertEquals(emptyList<CameraOption>(), vm.cameras.value)
    }

    @Test
    fun `onResetOnboarding sets flag false and triggers callback`() = runTest(dispatcher) {
        val (vm, fake) = vmWith(
            FakeUserPreferencesRepository(
                UserPreferences.Default.copy(onboardingCompleted = true)
            )
        )
        var calledBack = false
        vm.onResetOnboarding { calledBack = true }
        assertEquals(false, fake.state.value.onboardingCompleted)
        assertTrue(calledBack)
    }
}
