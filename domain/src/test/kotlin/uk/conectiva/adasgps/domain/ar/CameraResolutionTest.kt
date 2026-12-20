package uk.conectiva.adasgps.domain.ar

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CameraResolutionTest {

    private val back = CameraOption("0", CameraFacing.BACK)
    private val usb = CameraOption("5", CameraFacing.EXTERNAL)

    // --- undetectedCameraIds: o Camera2 (sistema) enxerga e o CameraX nao ---

    @Test
    fun `camera plugada depois do CameraX iniciar aparece como nao detectada`() {
        val system = listOf(SystemCamera("0", true), SystemCamera("5", true))
        assertEquals(listOf("5"), undetectedCameraIds(cameraXIds = listOf("0"), systemCameras = system))
    }

    @Test
    fun `sem diferenca entre sistema e CameraX nao ha camera nao detectada`() {
        val system = listOf(SystemCamera("0", true), SystemCamera("1", true))
        assertEquals(emptyList<String>(), undetectedCameraIds(listOf("0", "1"), system))
    }

    @Test
    fun `camera que o CameraX descarta de proposito nao conta (nao compativel com versoes anteriores)`() {
        // Ex.: camera de profundidade/IR: o Camera2 lista, o CameraX nunca expoe.
        val system = listOf(SystemCamera("0", true), SystemCamera("3", backwardCompatible = false))
        assertEquals(emptyList<String>(), undetectedCameraIds(listOf("0"), system))
    }

    @Test
    fun `lista do sistema vazia nao gera nao detectadas`() {
        assertEquals(emptyList<String>(), undetectedCameraIds(listOf("0"), emptyList()))
    }

    // --- resolveCamera ---

    @Test
    fun `usa a camera preferida quando ela esta disponivel`() {
        assertEquals(
            CameraResolution.Use(back),
            resolveCamera(listOf(back, usb), preferredId = "0", undetectedIds = emptyList())
        )
    }

    @Test
    fun `sem nenhuma camera no CameraX e uma camera nova no sistema pede para reiniciar`() {
        assertEquals(
            CameraResolution.RestartNeeded,
            resolveCamera(emptyList(), preferredId = null, undetectedIds = listOf("5"))
        )
    }

    @Test
    fun `sem nenhuma camera em lugar nenhum nao ha camera`() {
        assertEquals(
            CameraResolution.NoCamera,
            resolveCamera(emptyList(), preferredId = null, undetectedIds = emptyList())
        )
    }

    @Test
    fun `camera preferida plugada depois do CameraX iniciar pede para reiniciar mesmo havendo outra`() {
        assertEquals(
            CameraResolution.RestartNeeded,
            resolveCamera(listOf(back), preferredId = "5", undetectedIds = listOf("5"))
        )
    }

    @Test
    fun `preferida que nao existe em lugar nenhum cai para a ordem automatica`() {
        assertEquals(
            CameraResolution.Use(usb),
            resolveCamera(listOf(back, usb), preferredId = "9", undetectedIds = listOf("7"))
        )
    }

    @Test
    fun `modo automatico com camera ja disponivel nao bloqueia por camera nova`() {
        assertEquals(
            CameraResolution.Use(back),
            resolveCamera(listOf(back), preferredId = null, undetectedIds = listOf("5"))
        )
    }

    @Test
    fun `id preferido em branco e ignorado`() {
        assertEquals(
            CameraResolution.Use(usb),
            resolveCamera(listOf(back, usb), preferredId = " ", undetectedIds = emptyList())
        )
    }
}
