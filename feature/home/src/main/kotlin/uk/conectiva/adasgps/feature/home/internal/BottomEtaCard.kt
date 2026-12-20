package uk.conectiva.adasgps.feature.home.internal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.core.navigation.NavigationNotifications
import uk.conectiva.adasgps.domain.navigation.TripProgress
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.feature.home.R

@Composable
internal fun BottomEtaCard(
    progress: TripProgress?,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    progress?.etaEpochMs?.let { NavigationNotifications.formatEta(it) } ?: "--:--",
                    style = MaterialTheme.typography.headlineSmall
                )
                Row {
                    Text(
                        progress?.let { "${(it.durationRemainingSeconds / 60).toInt()} min" } ?: "-- min",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.width(16.dp))
                    Text(
                        progress?.let { formatDistance(it.distanceRemainingMeters) } ?: "-- m",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            IconButton(onClick = onStop) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.home_stop_navigation_cd))
            }
        }
    }
}
