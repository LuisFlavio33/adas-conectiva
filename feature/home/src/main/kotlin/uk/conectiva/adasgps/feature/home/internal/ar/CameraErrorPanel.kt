package uk.conectiva.adasgps.feature.home.internal.ar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NoPhotography
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.core.ar.ArCameraError
import uk.conectiva.adasgps.core.common.AppRestart
import uk.conectiva.adasgps.core.designsystem.R as DsR
import uk.conectiva.adasgps.feature.home.R
import uk.conectiva.adasgps.feature.home.internal.hud.HudTags

/**
 * Aviso mostrado no meio da tela quando a câmera do AR não abre. O HUD (parar navegação etc.)
 * continua visível ao redor; aqui o usuário pode tentar de novo, escolher outra câmera ou voltar ao mapa.
 * O conteúdo rola se a altura (paisagem) for pouca.
 */
@Composable
internal fun CameraErrorPanel(
    error: ArCameraError,
    detail: String?,
    onRetry: () -> Unit,
    onChooseCamera: () -> Unit,
    onBackToMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.padding(12.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.NoPhotography,
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.home_camera_error_title),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(error.messageRes()),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            if (error == ArCameraError.UNKNOWN && !detail.isNullOrBlank()) {
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(12.dp))
            if (error == ArCameraError.RESTART_NEEDED) {
                // "Tentar de novo" não adianta: o CameraX só enxerga a câmera nova num processo novo.
                val context = LocalContext.current
                Button(
                    onClick = { AppRestart.restart(context) },
                    modifier = Modifier.fillMaxWidth().testTag(HudTags.RESTART_APP)
                ) {
                    Text(stringResource(DsR.string.ds_action_restart_app))
                }
            } else {
                Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(DsR.string.ds_action_retry))
                }
            }
            TextButton(onClick = onChooseCamera, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.home_camera_error_choose_camera))
            }
            TextButton(onClick = onBackToMap, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(DsR.string.ds_action_back_to_map))
            }
        }
    }
}

private fun ArCameraError.messageRes(): Int = when (this) {
    ArCameraError.NO_CAMERA -> R.string.home_camera_error_none
    ArCameraError.IN_USE -> R.string.home_camera_error_busy
    ArCameraError.DISABLED -> R.string.home_camera_error_disabled
    ArCameraError.RESTART_NEEDED -> R.string.home_camera_error_restart_needed
    ArCameraError.UNKNOWN -> R.string.home_camera_error_unknown
}
