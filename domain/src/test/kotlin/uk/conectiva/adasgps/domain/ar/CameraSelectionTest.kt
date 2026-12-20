package uk.conectiva.adasgps.domain.ar

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class CameraSelectionTest {

    private val back = CameraOption("0", CameraFacing.BACK)
    private val front = CameraOption("1", CameraFacing.FRONT)
    private val external = CameraOption("2", CameraFacing.EXTERNAL)
    private val unknown = CameraOption("9", CameraFacing.UNKNOWN)

    @Test
    fun `lista vazia nao tem camera escolhida`() {
        assertNull(chooseCamera(emptyList(), preferredId = null))
        assertNull(chooseCamera(emptyList(), preferredId = "2"))
    }

    @Test
    fun `camera escolhida pelo usuario vence quando esta disponivel`() {
        assertEquals(external, chooseCamera(listOf(back, front, external), preferredId = "2"))
        assertEquals(front, chooseCamera(listOf(back, front, external), preferredId = "1"))
    }

    @Test
    fun `camera escolhida indisponivel cai para a ordem padrao`() {
        assertEquals(external, chooseCamera(listOf(back, front, external), preferredId = "7"))
        assertEquals(back, chooseCamera(listOf(back, front), preferredId = "7"))
    }

    @Test
    fun `ordem padrao e externa depois traseira depois qualquer`() {
        assertEquals(external, chooseCamera(listOf(front, back, external), preferredId = null))
        assertEquals(back, chooseCamera(listOf(front, back, unknown), preferredId = null))
        assertEquals(external, chooseCamera(listOf(front, external, unknown), preferredId = null))
        assertEquals(front, chooseCamera(listOf(unknown, front), preferredId = null))
        assertEquals(unknown, chooseCamera(listOf(unknown), preferredId = null))
    }

    @Test
    fun `so camera externa USB e escolhida no multimidia sem camera traseira`() {
        assertEquals(external, chooseCamera(listOf(external), preferredId = null))
    }

    @Test
    fun `multimidia com camera de re como traseira e camera frontal USB externa usa a USB`() {
        // Muitas centrais expoem a camera de re como LENS_FACING_BACK; o alvo e a frontal USB.
        val reverseCamera = CameraOption("0", CameraFacing.BACK)
        val usbFront = CameraOption("5", CameraFacing.EXTERNAL)
        assertEquals(usbFront, chooseCamera(listOf(reverseCamera, usbFront), preferredId = null))
        assertEquals(usbFront, chooseCamera(listOf(usbFront, reverseCamera), preferredId = null))
        // Quem escolheu a de re manualmente continua com ela.
        assertEquals(reverseCamera, chooseCamera(listOf(reverseCamera, usbFront), preferredId = "0"))
    }

    @Test
    fun `entre iguais mantem a primeira da lista`() {
        val back2 = CameraOption("5", CameraFacing.BACK)
        assertEquals(back, chooseCamera(listOf(back, back2), preferredId = null))
        assertEquals(back2, chooseCamera(listOf(back2, back), preferredId = null))
    }

    @Test
    fun `id preferido em branco e ignorado`() {
        assertEquals(back, chooseCamera(listOf(front, back), preferredId = ""))
        assertEquals(back, chooseCamera(listOf(front, back), preferredId = "  "))
    }

    @Test
    fun `sortedByPriority ordena externa traseira frontal e desconhecida de forma estavel`() {
        val back2 = CameraOption("5", CameraFacing.BACK)
        val input = listOf(unknown, front, back, external, back2)
        assertEquals(listOf(external, back, back2, front, unknown), input.sortedByPriority())
    }
}
