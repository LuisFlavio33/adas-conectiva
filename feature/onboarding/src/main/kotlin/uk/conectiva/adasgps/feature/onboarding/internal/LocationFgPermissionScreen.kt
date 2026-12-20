package uk.conectiva.adasgps.feature.onboarding.internal

import android.Manifest
import androidx.compose.runtime.Composable
import uk.conectiva.adasgps.feature.onboarding.OnboardingRoutes

@Composable
internal fun LocationFgPermissionScreen(onNext: () -> Unit) {
    PermissionStepScreen(
        permission = Manifest.permission.ACCESS_FINE_LOCATION,
        rationale = LocationFgRationale,
        progress = OnboardingRoutes.progressFor(OnboardingRoutes.LOCATION_FG),
        isOptional = false,
        onNext = onNext
    )
}
