package uk.conectiva.adasgps.feature.onboarding

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import uk.conectiva.adasgps.core.testing.FakeUserPreferencesRepository
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.preferences.VehicleProfile
import uk.conectiva.adasgps.domain.preferences.usecase.CompleteOnboardingUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.ObserveUserPreferencesUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetLanguageUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetUnitsUseCase
import uk.conectiva.adasgps.domain.preferences.usecase.SetVehicleProfileUseCase

class OnboardingViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun vmWith(
        fake: FakeUserPreferencesRepository = FakeUserPreferencesRepository()
    ): Pair<OnboardingViewModel, FakeUserPreferencesRepository> {
        val vm = OnboardingViewModel(
            observePrefs = ObserveUserPreferencesUseCase(fake),
            setLanguage = SetLanguageUseCase(fake),
            setUnits = SetUnitsUseCase(fake),
            setVehicleProfile = SetVehicleProfileUseCase(fake),
            completeOnboarding = CompleteOnboardingUseCase(fake)
        )
        return vm to fake
    }

    @Test
    fun `selecting language persists`() = runTest(dispatcher) {
        val (vm, fake) = vmWith()
        vm.onLanguageSelected(Language.PORTUGUESE)
        assertEquals(Language.PORTUGUESE, fake.state.value.language)
    }

    @Test
    fun `selecting units persists`() = runTest(dispatcher) {
        val (vm, fake) = vmWith()
        vm.onUnitsSelected(Units.IMPERIAL)
        assertEquals(Units.IMPERIAL, fake.state.value.units)
    }

    @Test
    fun `selecting vehicle profile persists`() = runTest(dispatcher) {
        val (vm, fake) = vmWith()
        vm.onVehicleProfileSelected(VehicleProfile.MOTORCYCLE)
        assertEquals(VehicleProfile.MOTORCYCLE, fake.state.value.vehicleProfile)
    }

    @Test
    fun `onFinish marks onboarding completed`() = runTest(dispatcher) {
        val (vm, fake) = vmWith()
        vm.onFinish()
        assertTrue(fake.state.value.onboardingCompleted)
    }

    @Test
    fun `preferences StateFlow emits initial defaults`() = runTest(dispatcher) {
        val (vm, _) = vmWith()
        vm.preferences.test {
            val first = awaitItem()
            assertEquals(Language.SYSTEM, first.language)
            assertEquals(Units.METRIC, first.units)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
