package uk.conectiva.adasgps.domain.ar

/** Para onde a câmera aponta; EXTERNAL inclui câmeras USB (ex.: câmera frontal do veículo). */
enum class CameraFacing { BACK, FRONT, EXTERNAL, UNKNOWN }

data class CameraOption(val id: String, val facing: CameraFacing)

/** Fonte das câmeras disponíveis no aparelho (implementada com o CameraX em :core:ar). */
interface CameraCatalog {
    /** Câmeras que o CameraX enxergou ao inicializar (a lista não muda até reiniciar o app). */
    suspend fun availableCameras(): List<CameraOption>

    /** Ids de câmeras que o sistema enxerga agora e o CameraX não (ver [undetectedCameraIds]). */
    suspend fun undetectedCameraIds(): List<String>
}

private fun CameraFacing.priority(): Int = when (this) {
    // Externa (USB) primeiro: no multimídia o alvo é a câmera frontal USB, e muitas centrais
    // expõem a câmera de ré como LENS_FACING_BACK, que não serve para o AR.
    CameraFacing.EXTERNAL -> 0
    CameraFacing.BACK -> 1
    CameraFacing.FRONT -> 2
    CameraFacing.UNKNOWN -> 3
}

/** Ordena por prioridade (externa, traseira, frontal, desconhecida); estável entre iguais. */
fun List<CameraOption>.sortedByPriority(): List<CameraOption> = sortedBy { it.facing.priority() }

/**
 * Escolhe a câmera do AR: a preferida do usuário se estiver disponível; senão a externa (USB),
 * depois a traseira, depois qualquer uma. null quando não há nenhuma câmera.
 */
fun chooseCamera(available: List<CameraOption>, preferredId: String?): CameraOption? {
    if (!preferredId.isNullOrBlank()) {
        available.firstOrNull { it.id == preferredId }?.let { return it }
    }
    return available.sortedByPriority().firstOrNull()
}
