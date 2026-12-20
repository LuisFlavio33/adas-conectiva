package uk.conectiva.adasgps.feature.home.internal

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import uk.conectiva.adasgps.feature.home.CameraMode

class FollowControllerTest {

    private val attached = mutableListOf<Any>()
    private var attachCount = 0
    private var detachCount = 0
    private var snapCount = 0
    private lateinit var controller: FollowController<Any>

    @BeforeEach
    fun setUp() {
        attached.clear()
        attachCount = 0
        detachCount = 0
        snapCount = 0
        controller = FollowController(
            attach = { attached += it; attachCount++ },
            detach = { attached -= it; detachCount++ },
            createListener = { _ -> Any() },
            snapToCurrent = { snapCount++ }
        )
    }

    @Test
    fun `FREE nao registra nenhum listener`() {
        controller.apply(CameraMode.FREE)
        assertTrue(attached.isEmpty())
    }

    @Test
    fun `aplicar o mesmo modo de seguimento varias vezes mantem um unico listener`() {
        repeat(5) { controller.apply(CameraMode.FOLLOW_3D) }
        assertEquals(1, attached.size)
        assertEquals(1, attachCount)
        assertEquals(1, snapCount)
    }

    @Test
    fun `trocar 3D por 2D troca o listener sem vazar o anterior`() {
        controller.apply(CameraMode.FOLLOW_3D)
        controller.apply(CameraMode.FOLLOW_2D)
        assertEquals(1, attached.size)
        assertEquals(2, attachCount)
        assertEquals(1, detachCount)
    }

    @Test
    fun `passar para FREE remove o listener de seguimento`() {
        controller.apply(CameraMode.FOLLOW_3D)
        controller.apply(CameraMode.FREE)
        assertTrue(attached.isEmpty())
    }

    @Test
    fun `voltar a seguir depois de FREE registra de novo`() {
        controller.apply(CameraMode.FOLLOW_3D)
        controller.apply(CameraMode.FREE)
        controller.apply(CameraMode.FOLLOW_3D)
        assertEquals(1, attached.size)
        assertEquals(2, attachCount)
    }

    @Test
    fun `dispose remove o listener ativo e e idempotente`() {
        controller.apply(CameraMode.FOLLOW_2D)
        controller.dispose()
        controller.dispose()
        assertTrue(attached.isEmpty())
        assertEquals(1, detachCount)
    }

    @Test
    fun `apos dispose novos modos sao ignorados`() {
        controller.dispose()
        controller.apply(CameraMode.FOLLOW_3D)
        assertTrue(attached.isEmpty())
    }
}
