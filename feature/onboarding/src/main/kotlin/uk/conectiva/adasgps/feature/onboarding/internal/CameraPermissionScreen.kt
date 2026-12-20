package uk.conectiva.adasgps.feature.onboarding.internal

import android.Manifest
import androidx.compose.runtime.Composable
import uk.conectiva.adasgps.feature.onboarding.OnboardingRoutes

@Composable
internal fun CameraPermissionScreen(onNext: () -> Unit) {
    PermissionStepScreen(
        permission = Manifest.permission.CAMERA,
        rationale = CameraRationale,
        progress = OnboardingRoutes.progressFor(OnboardingRoutes.CAMERA),
        isOptional = true,
        onNext = onNext
    )
}
