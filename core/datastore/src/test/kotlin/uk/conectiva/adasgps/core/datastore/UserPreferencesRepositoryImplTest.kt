package uk.conectiva.adasgps.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import app.cash.turbine.test
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import uk.conectiva.adasgps.core.common.DispatchersProvider
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.preferences.UserPreferences
import uk.conectiva.adasgps.domain.preferences.VehicleProfile
import java.io.File

class UserPreferencesRepositoryImplTest {

    private val testDispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()

    private val testDispatchers = object : DispatchersProvider {
        override val default: CoroutineDispatcher = testDispatcher
        override val io: CoroutineDispatcher = testDispatcher
        override val main: CoroutineDispatcher = testDispatcher
        override val unconfined: CoroutineDispatcher = testDispatcher
    }

    private fun newDataStore(tempDir: File): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            scope = CoroutineScope(SupervisorJob() + testDispatcher),
            produceFile = { File(tempDir, "test.preferences_pb") }
        )

    @Test
    fun `preferences emits defaults when nothing stored`(@TempDir tempDir: File) = runTest(testDispatcher) {
        val repo = UserPreferencesRepositoryImpl(newDataStore(tempDir), testDispatchers)

        repo.preferences.test {
            assertEquals(UserPreferences.Default, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setLanguage persists and re-emits`(@TempDir tempDir: File) = runTest(testDispatcher) {
        val repo = UserPreferencesRepositoryImpl(newDataStore(tempDir), testDispatchers)

        repo.setLanguage(Language.ENGLISH)
        repo.preferences.test {
            assertEquals(Language.ENGLISH, awaitItem().language)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setUnits persists`(@TempDir tempDir: File) = runTest(testDispatcher) {
        val repo = UserPreferencesRepositoryImpl(newDataStore(tempDir), testDispatchers)

        repo.setUnits(Units.IMPERIAL)
        repo.preferences.test {
            assertEquals(Units.IMPERIAL, awaitItem().units)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setVehicleProfile persists`(@TempDir tempDir: File) = runTest(testDispatcher) {
        val repo = UserPreferencesRepositoryImpl(newDataStore(tempDir), testDispatchers)

        repo.setVehicleProfile(VehicleProfile.TRUCK)
        repo.preferences.test {
            assertEquals(VehicleProfile.TRUCK, awaitItem().vehicleProfile)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setOnboardingCompleted persists`(@TempDir tempDir: File) = runTest(testDispatcher) {
        val repo = UserPreferencesRepositoryImpl(newDataStore(tempDir), testDispatchers)

        repo.setOnboardingCompleted(true)
        repo.preferences.test {
            assertTrue(awaitItem().onboardingCompleted)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `preferredCameraId e nulo por padrao`(@TempDir tempDir: File) = runTest(testDispatcher) {
        val repo = UserPreferencesRepositoryImpl(newDataStore(tempDir), testDispatchers)

        repo.preferences.test {
            assertNull(awaitItem().preferredCameraId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setPreferredCameraId persiste e null volta ao automatico`(@TempDir tempDir: File) = runTest(testDispatcher) {
        val repo = UserPreferencesRepositoryImpl(newDataStore(tempDir), testDispatchers)

        repo.setPreferredCameraId("2")
        repo.preferences.test {
            assertEquals("2", awaitItem().preferredCameraId)
            cancelAndIgnoreRemainingEvents()
        }

        repo.setPreferredCameraId(null)
        repo.preferences.test {
            assertNull(awaitItem().preferredCameraId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resetAll clears all keys back to defaults`(@TempDir tempDir: File) = runTest(testDispatcher) {
        val repo = UserPreferencesRepositoryImpl(newDataStore(tempDir), testDispatchers)

        repo.setLanguage(Language.PORTUGUESE)
        repo.setUnits(Units.IMPERIAL)
        repo.setOnboardingCompleted(true)
        repo.setPreferredCameraId("3")

        repo.resetAll()

        repo.preferences.test {
            assertEquals(UserPreferences.Default, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
