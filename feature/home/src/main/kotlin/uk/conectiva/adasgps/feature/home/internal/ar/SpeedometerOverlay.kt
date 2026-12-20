package uk.conectiva.adasgps.feature.home.internal.ar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.domain.preferences.Units

@Composable
internal fun SpeedometerOverlay(
    speedMps: Float?,
    units: Units,
    modifier: Modifier = Modifier
) {
    val display = if (speedMps == null) {
        "-- ${if (units == Units.IMPERIAL) "mph" else "km/h"}"
    } else if (units == Units.IMPERIAL) {
        "%.0f mph".format(speedMps * 2.23694f)
    } else {
        "%.0f km/h".format(speedMps * 3.6f)
    }
    Card(
        modifier = modifier.padding(16.dp),
        colors = CardDefaults.cardColors(),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                display,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}
