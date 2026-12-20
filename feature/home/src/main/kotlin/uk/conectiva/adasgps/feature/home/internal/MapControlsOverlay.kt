package uk.conectiva.adasgps.feature.home.internal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.feature.home.CameraMode
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.feature.home.R

@Composable
internal fun MapControlsOverlay(
    cameraMode: CameraMode,
    onRecenter: () -> Unit,
    onToggle2D3D: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.End
    ) {
        if (cameraMode == CameraMode.FREE) {
            SmallFloatingActionButton(onClick = onRecenter) {
                Icon(Icons.Default.MyLocation, contentDescription = stringResource(R.string.home_recenter_cd))
            }
        }
        SmallFloatingActionButton(onClick = onToggle2D3D) {
            Icon(
                imageVector = if (cameraMode == CameraMode.FOLLOW_2D)
                    Icons.Default.ViewInAr else Icons.Default.Map,
                contentDescription = stringResource(
                    if (cameraMode == CameraMode.FOLLOW_2D) R.string.home_view_3d_cd
                    else R.string.home_view_2d_cd
                )
            )
        }
    }
}
