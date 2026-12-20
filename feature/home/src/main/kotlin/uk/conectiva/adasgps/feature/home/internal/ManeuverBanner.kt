package uk.conectiva.adasgps.feature.home.internal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.domain.navigation.Maneuver
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.feature.home.R

@Composable
internal fun ManeuverBanner(
    maneuver: Maneuver?,
    distanceToManeuverMeters: Double?,
    isRecalculating: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            if (maneuver != null) {
                Icon(
                    imageVector = maneuver.icon(),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    if (isRecalculating) {
                        Text(stringResource(R.string.home_maneuver_recalculating), style = MaterialTheme.typography.titleMedium)
                    } else {
                        distanceToManeuverMeters?.let {
                            Text(stringResource(R.string.home_maneuver_in_distance, formatDistance(it)), style = MaterialTheme.typography.labelLarge)
                        }
                        Text(maneuver.instructionText, style = MaterialTheme.typography.titleMedium)
                    }
                }
            } else {
                Text(
                    stringResource(
                        if (isRecalculating) R.string.home_maneuver_recalculating
                        else R.string.home_maneuver_waiting_gps
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
