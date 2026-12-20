package uk.conectiva.adasgps.feature.home.internal.ar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import uk.conectiva.adasgps.domain.ar.ViewMode
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.feature.home.R

@Composable
internal fun ViewModeToggleFab(
    viewMode: ViewMode,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(onClick = onToggle, modifier = modifier) {
        when (viewMode) {
            ViewMode.MAP -> Icon(Icons.Default.CameraAlt, contentDescription = stringResource(R.string.home_view_ar_cd))
            ViewMode.AR -> Icon(Icons.Default.Map, contentDescription = stringResource(R.string.home_view_map_cd))
        }
    }
}
