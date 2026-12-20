package uk.conectiva.adasgps.feature.onboarding.internal

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import uk.conectiva.adasgps.core.permissions.PermissionRationale
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.core.designsystem.R as DsR
import uk.conectiva.adasgps.feature.onboarding.R

@OptIn(ExperimentalPermissionsApi::class)
@Composable
internal fun PermissionStepScreen(
    permission: String,
    rationale: PermissionRationale,
    progress: Float,
    isOptional: Boolean = false,
    onNext: () -> Unit
) {
    val state = rememberPermissionState(permission)
    val granted = state.status == PermissionStatus.Granted

    OnboardingStepScaffold(
        progress = progress,
        title = stringResource(rationale.titleRes),
        primaryAction = stringResource(
            if (granted) DsR.string.ds_action_continue else DsR.string.ds_action_grant
        ),
        onPrimary = {
            if (granted) onNext() else state.launchPermissionRequest()
        },
        secondaryAction = if (isOptional && !granted) stringResource(DsR.string.ds_action_skip) else null,
        onSecondary = if (isOptional) onNext else null
    ) {
        Icon(
            imageVector = rationale.icon,
            contentDescription = null,
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.CenterHorizontally),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(stringResource(rationale.descriptionRes), style = MaterialTheme.typography.bodyLarge)
        val status = state.status
        if (status is PermissionStatus.Denied && status.shouldShowRationale) {
            Text(
                stringResource(R.string.onboarding_permission_needed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
    LaunchedEffect(granted) { if (granted) onNext() }
}
