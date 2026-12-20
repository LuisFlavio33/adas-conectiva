package uk.conectiva.adasgps.core.ar

import androidx.camera.core.CameraState
import androidx.camera.core.CameraUnavailableException
import uk.conectiva.adasgps.domain.ar.CameraIntrinsics

/** Motivo (para o usuário) de a câmera do AR não abrir. */
enum class ArCameraError {
    /** Nenhuma câmera encontrada (ou a escolhida foi desconectada). */
    NO_CAMERA,

    /** Câmera ocupada por outro app. */
    IN_USE,

    /** Câmera desativada por política do aparelho. */
    DISABLED,

    /**
     * Há uma câmera conectada que o sistema enxerga e o CameraX não (plugada depois de o CameraX
     * iniciar); só reiniciar o app a torna utilizável.
     */
    RESTART_NEEDED,

    UNKNOWN
}

/** Estado da câmera do AR, exposto pelo [ArHost] para a UI desenhar o HUD sempre. */
sealed interface ArCameraState {
    data object Starting : ArCameraState

    /** Câmera aberta; [intrinsics] vale para projetar as sobreposições do AR. */
    data class Ready(val intrinsics: CameraIntrinsics) : ArCameraState

    data class Failed(val error: ArCameraError, val detail: String? = null) : ArCameraState
}

private const val UNRESOLVED_SELECTOR_MESSAGE = "unable to resolve a camera"

/** Classifica a exceção do CameraX (inicialização ou bind) no erro mostrado ao usuário. */
internal fun classifyCameraFailure(error: Throwable): ArCameraError {
    var current: Throwable? = error
    var depth = 0
    while (current != null && depth < 8) {
        when (current) {
            is CameraUnavailableException -> return when (current.reason) {
                CameraUnavailableException.CAMERA_IN_USE,
                CameraUnavailableException.CAMERA_MAX_IN_USE -> ArCameraError.IN_USE
                CameraUnavailableException.CAMERA_DISABLED -> ArCameraError.DISABLED
                CameraUnavailableException.CAMERA_DISCONNECTED -> ArCameraError.NO_CAMERA
                else -> ArCameraError.UNKNOWN
            }
            is IllegalArgumentException ->
                if (current.message?.contains(UNRESOLVED_SELECTOR_MESSAGE) == true) {
                    return ArCameraError.NO_CAMERA
                }
        }
        current = current.cause?.takeIf { it !== current }
        depth++
    }
    return ArCameraError.UNKNOWN
}

/**
 * Classifica o erro de estado reportado pelo CameraX depois do bind (ex.: câmera em uso).
 * null para erros recuperáveis, que o CameraX tenta de novo sozinho.
 */
internal fun classifyCameraStateError(code: Int): ArCameraError? = when (code) {
    CameraState.ERROR_CAMERA_IN_USE,
    CameraState.ERROR_MAX_CAMERAS_IN_USE -> ArCameraError.IN_USE
    CameraState.ERROR_CAMERA_DISABLED -> ArCameraError.DISABLED
    CameraState.ERROR_OTHER_RECOVERABLE_ERROR -> null
    else -> ArCameraError.UNKNOWN
}
