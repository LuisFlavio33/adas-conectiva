package uk.conectiva.adasgps.feature.settings.internal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.core.common.AppRestart
import uk.conectiva.adasgps.core.designsystem.R as DsR
import uk.conectiva.adasgps.domain.ar.CameraOption
import uk.conectiva.adasgps.feature.settings.R

/**
 * Escolha da camera do AR: "Automatica" (null) ou uma das [cameras]. [cameras] nulo = carregando.
 * Se a camera atual ([current]) nao esta na lista, ela continua marcada (e some so se o usuario
 * escolher outra), para nao apagar a preferencia sem querer.
 */
@Composable
internal fun CameraDialog(
    current: String?,
    cameras: List<CameraOption>?,
    restartNeeded: Boolean,
    onConfirm: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_dialog_camera_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                CameraChoiceRow(
                    label = stringResource(R.string.settings_camera_auto),
                    selected = selected == null,
                    onClick = { selected = null }
                )
                when {
                    cameras == null -> Text(
                        stringResource(R.string.settings_camera_loading),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    cameras.isEmpty() -> Text(
                        stringResource(R.string.settings_camera_none_found),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    else -> cameras.forEach { camera ->
                        CameraChoiceRow(
                            label = camera.label(),
                            selected = selected == camera.id,
                            onClick = { selected = camera.id }
                        )
                    }
                }
                if (restartNeeded) {
                    // Camera (ex.: USB) plugada depois de o app iniciar: o CameraX so a ve num processo novo.
                    val context = LocalContext.current
                    Text(
                        stringResource(R.string.settings_camera_restart_needed),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    TextButton(onClick = { AppRestart.restart(context) }) {
                        Text(stringResource(DsR.string.ds_action_restart_app))
                    }
                }
                val missing = current
                if (cameras != null && missing != null && cameras.none { it.id == missing }) {
                    CameraChoiceRow(
                        label = stringResource(R.string.settings_camera_unavailable, missing),
                        selected = selected == missing,
                        onClick = { selected = missing }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected) }) {
                Text(stringResource(DsR.string.ds_action_accept))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(DsR.string.ds_action_cancel)) }
        }
    )
}

@Composable
private fun CameraChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}
