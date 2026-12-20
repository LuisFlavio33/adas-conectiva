package uk.conectiva.adasgps.domain.ar

/**
 * Câmera como o sistema (Camera2, `CameraManager.cameraIdList`) a enxerga agora.
 * [backwardCompatible]: tem a capacidade BACKWARD_COMPATIBLE; o CameraX descarta as que não têm
 * (profundidade, IR etc.), então elas nunca devem contar como "câmera nova".
 */
data class SystemCamera(val id: String, val backwardCompatible: Boolean)

/**
 * Ids que o sistema enxerga e o CameraX não: câmera (ex.: USB) plugada depois de o CameraX
 * inicializar. A lista de câmeras do CameraX 1.4.1 é montada uma vez na inicialização e não é
 * atualizada; só reiniciar o app (processo) faz o CameraX enxergar a câmera nova.
 */
fun undetectedCameraIds(
    cameraXIds: Collection<String>,
    systemCameras: List<SystemCamera>
): List<String> = systemCameras
    .filter { it.backwardCompatible && it.id !in cameraXIds }
    .map { it.id }

/** Resultado de escolher a câmera do AR levando em conta câmeras que só o sistema enxerga. */
sealed interface CameraResolution {
    data class Use(val camera: CameraOption) : CameraResolution

    /** Nenhuma câmera em lugar nenhum. */
    data object NoCamera : CameraResolution

    /** Há câmera conectada que o CameraX ainda não enxerga: é preciso reiniciar o app. */
    data object RestartNeeded : CameraResolution
}

/**
 * Como [chooseCamera], mas distingue "não há câmera" de "há uma câmera que só o sistema vê":
 * - a preferida do usuário, se o CameraX a lista;
 * - se a preferida só o sistema vê ([undetectedIds]) → [CameraResolution.RestartNeeded];
 * - senão a ordem automática; sem nenhuma câmera no CameraX, mas com alguma em [undetectedIds]
 *   → [CameraResolution.RestartNeeded]; sem nenhuma em lugar nenhum → [CameraResolution.NoCamera].
 */
fun resolveCamera(
    available: List<CameraOption>,
    preferredId: String?,
    undetectedIds: List<String>
): CameraResolution {
    val hasPreferred = !preferredId.isNullOrBlank()
    if (hasPreferred && available.none { it.id == preferredId } && preferredId in undetectedIds) {
        return CameraResolution.RestartNeeded
    }
    val chosen = chooseCamera(available, preferredId)
    return when {
        chosen != null -> CameraResolution.Use(chosen)
        undetectedIds.isNotEmpty() -> CameraResolution.RestartNeeded
        else -> CameraResolution.NoCamera
    }
}
