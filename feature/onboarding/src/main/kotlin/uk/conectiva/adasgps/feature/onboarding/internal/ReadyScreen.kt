package uk.conectiva.adasgps.feature.onboarding.internal

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uk.conectiva.adasgps.feature.onboarding.OnboardingRoutes
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.feature.onboarding.R

@Composable
internal fun ReadyScreen(onFinish: () -> Unit) {
    OnboardingStepScaffold(
        progress = OnboardingRoutes.progressFor(OnboardingRoutes.READY),
        title = stringResource(R.string.onboarding_ready_title),
        primaryAction = stringResource(R.string.onboarding_ready_action),
        onPrimary = onFinish
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier
                .size(96.dp)
                .align(Alignment.CenterHorizontally),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            stringResource(R.string.onboarding_ready_body),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
