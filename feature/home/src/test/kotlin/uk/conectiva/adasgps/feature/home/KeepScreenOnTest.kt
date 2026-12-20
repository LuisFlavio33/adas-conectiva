package uk.conectiva.adasgps.feature.home

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import uk.conectiva.adasgps.domain.ar.ViewMode
import uk.conectiva.adasgps.domain.navigation.Route

class KeepScreenOnTest {

    private fun idle(viewMode: ViewMode) = HomeUiState.Idle(
        hasLocationPermission = true,
        hasCameraPermission = true,
        cameraMode = CameraMode.FOLLOW_3D,
        viewMode = viewMode
    )

    private fun navigating(viewMode: ViewMode) = HomeUiState.Navigating(
        hasLocationPermission = true,
        hasCameraPermission = true,
        cameraMode = CameraMode.FOLLOW_3D,
        route = Route(
            id = "r",
            geometry = emptyList(),
            distanceMeters = 0.0,
            durationSeconds = 0.0,
            maneuvers = emptyList()
        ),
        progress = null,
        viewMode = viewMode
    )

    @Test
    fun `mapa ocioso nao mantem a tela ligada`() {
        assertFalse(idle(ViewMode.MAP).keepScreenOn)
    }

    @Test
    fun `modo AR mantem a tela ligada`() {
        assertTrue(idle(ViewMode.AR).keepScreenOn)
    }

    @Test
    fun `navegacao ativa mantem a tela ligada no mapa e no AR`() {
        assertTrue(navigating(ViewMode.MAP).keepScreenOn)
        assertTrue(navigating(ViewMode.AR).keepScreenOn)
    }
}
