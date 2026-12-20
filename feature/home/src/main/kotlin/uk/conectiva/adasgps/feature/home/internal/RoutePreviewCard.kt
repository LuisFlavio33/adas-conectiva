package uk.conectiva.adasgps.feature.home.internal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.domain.navigation.Route
import uk.conectiva.adasgps.domain.search.Place
import uk.conectiva.adasgps.core.designsystem.R as DsR
import uk.conectiva.adasgps.feature.home.R

/**
 * Cartão do destino com distância/tempo e as ações. Em [compact] (paisagem, onde a altura é
 * pouca) os botões ficam lado a lado; em qualquer caso o conteúdo rola se faltar altura, de modo
 * que "Iniciar navegação" nunca fica cortado.
 */
@Composable
internal fun RoutePreviewCard(
    destination: Place,
    route: Route,
    onStart: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(if (compact) 12.dp else 16.dp)
        ) {
            Text(
                destination.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            destination.address?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val figureStyle =
                    if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge
                Text(formatDistance(route.distanceMeters), style = figureStyle)
                Spacer(Modifier.width(16.dp))
                Text(formatDuration(route.durationSeconds), style = figureStyle)
            }
            Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
            if (compact) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(onClick = onStart, modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.home_start_navigation),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = onCancel) { Text(stringResource(DsR.string.ds_action_cancel)) }
                }
            } else {
                Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.home_start_navigation))
                }
                TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(DsR.string.ds_action_cancel))
                }
            }
        }
    }
}
