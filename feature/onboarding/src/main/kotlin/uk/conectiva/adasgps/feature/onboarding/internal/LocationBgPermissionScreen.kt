package uk.conectiva.adasgps.feature.onboarding.internal

import android.Manifest
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import uk.conectiva.adasgps.feature.onboarding.OnboardingRoutes

@Composable
internal fun LocationBgPermissionScreen(onNext: () -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        LaunchedEffect(Unit) { onNext() }
        return
    }
    PermissionStepScreen(
        permission = Manifest.permission.ACCESS_BACKGROUND_LOCATION,
        rationale = LocationBgRationale,
        progress = OnboardingRoutes.progressFor(OnboardingRoutes.LOCATION_BG),
        isOptional = false,
        onNext = onNext
    )
}
