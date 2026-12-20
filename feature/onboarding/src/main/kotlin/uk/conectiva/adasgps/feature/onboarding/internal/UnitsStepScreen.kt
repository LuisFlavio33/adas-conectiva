package uk.conectiva.adasgps.feature.onboarding.internal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.feature.onboarding.OnboardingRoutes
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.core.designsystem.R as DsR
import uk.conectiva.adasgps.core.designsystem.component.label
import uk.conectiva.adasgps.feature.onboarding.R

@Composable
internal fun UnitsStepScreen(
    currentUnits: Units,
    onUnitsSelected: (Units) -> Unit,
    onNext: () -> Unit
) {
    OnboardingStepScaffold(
        progress = OnboardingRoutes.progressFor(OnboardingRoutes.UNITS),
        title = stringResource(R.string.onboarding_units_title),
        primaryAction = stringResource(DsR.string.ds_action_continue),
        onPrimary = onNext
    ) {
        Text(
            stringResource(R.string.onboarding_units_prompt),
            style = MaterialTheme.typography.bodyLarge
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            UnitsRow(Units.METRIC.label(), Units.METRIC == currentUnits) { onUnitsSelected(Units.METRIC) }
            UnitsRow(Units.IMPERIAL.label(), Units.IMPERIAL == currentUnits) { onUnitsSelected(Units.IMPERIAL) }
        }
    }
}

@Composable
private fun UnitsRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}
