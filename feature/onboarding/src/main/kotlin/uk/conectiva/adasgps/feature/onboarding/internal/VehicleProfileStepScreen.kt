package uk.conectiva.adasgps.feature.onboarding.internal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.domain.preferences.VehicleProfile
import uk.conectiva.adasgps.feature.onboarding.OnboardingRoutes
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.core.designsystem.R as DsR
import uk.conectiva.adasgps.core.designsystem.component.label
import uk.conectiva.adasgps.feature.onboarding.R

@Composable
internal fun VehicleProfileStepScreen(
    currentProfile: VehicleProfile,
    onProfileSelected: (VehicleProfile) -> Unit,
    onNext: () -> Unit
) {
    OnboardingStepScaffold(
        progress = OnboardingRoutes.progressFor(OnboardingRoutes.VEHICLE),
        title = stringResource(R.string.onboarding_vehicle_title),
        primaryAction = stringResource(DsR.string.ds_action_continue),
        onPrimary = onNext
    ) {
        Text(stringResource(R.string.onboarding_vehicle_prompt), style = MaterialTheme.typography.bodyLarge)
        Column(modifier = Modifier.fillMaxWidth()) {
            ProfileRow(VehicleProfile.CAR.label(), Icons.Default.DirectionsCar, VehicleProfile.CAR == currentProfile) { onProfileSelected(VehicleProfile.CAR) }
            ProfileRow(VehicleProfile.MOTORCYCLE.label(), Icons.Default.TwoWheeler, VehicleProfile.MOTORCYCLE == currentProfile) { onProfileSelected(VehicleProfile.MOTORCYCLE) }
            ProfileRow(VehicleProfile.TRUCK.label(), Icons.Default.LocalShipping, VehicleProfile.TRUCK == currentProfile) { onProfileSelected(VehicleProfile.TRUCK) }
            ProfileRow(VehicleProfile.BICYCLE.label(), Icons.Default.DirectionsBike, VehicleProfile.BICYCLE == currentProfile) { onProfileSelected(VehicleProfile.BICYCLE) }
        }
    }
}

@Composable
private fun ProfileRow(label: String, icon: ImageVector, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Icon(icon, contentDescription = null, modifier = Modifier.padding(start = 8.dp))
        Text(label, modifier = Modifier.padding(start = 16.dp))
    }
}
