package uk.conectiva.adasgps.feature.settings.internal

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.domain.ar.CameraFacing
import uk.conectiva.adasgps.domain.ar.CameraOption
import uk.conectiva.adasgps.feature.settings.R

@Composable
internal fun CameraFacing.label(): String = stringResource(
    when (this) {
        CameraFacing.BACK -> R.string.settings_camera_facing_back
        CameraFacing.FRONT -> R.string.settings_camera_facing_front
        CameraFacing.EXTERNAL -> R.string.settings_camera_facing_external
        CameraFacing.UNKNOWN -> R.string.settings_camera_facing_unknown
    }
)

/** Ex.: "Externa (USB) · id 2". */
@Composable
internal fun CameraOption.label(): String =
    stringResource(R.string.settings_camera_label, facing.label(), id)

/**
 * Texto do valor da linha "Cámara AR": automatica, a camera escolhida ou, se a escolhida nao
 * esta mais no aparelho, um aviso de que esta indisponivel. [cameras] nulo = ainda carregando.
 */
@Composable
internal fun preferredCameraValue(preferredId: String?, cameras: List<CameraOption>?): String {
    if (preferredId == null) return stringResource(R.string.settings_camera_auto)
    val match = cameras?.firstOrNull { it.id == preferredId }
    return when {
        match != null -> match.label()
        // Lista ainda carregando: nao afirmar que esta indisponivel.
        cameras == null -> stringResource(R.string.settings_camera_by_id, preferredId)
        else -> stringResource(R.string.settings_camera_unavailable, preferredId)
    }
}
