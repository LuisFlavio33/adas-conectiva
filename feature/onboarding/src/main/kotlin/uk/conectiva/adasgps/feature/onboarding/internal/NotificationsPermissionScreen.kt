package uk.conectiva.adasgps.feature.onboarding.internal

import android.Manifest
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import uk.conectiva.adasgps.feature.onboarding.OnboardingRoutes

@Composable
internal fun NotificationsPermissionScreen(onNext: () -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        LaunchedEffect(Unit) { onNext() }
        return
    }
    PermissionStepScreen(
        permission = Manifest.permission.POST_NOTIFICATIONS,
        rationale = NotificationsRationale,
        progress = OnboardingRoutes.progressFor(OnboardingRoutes.NOTIFICATIONS),
        isOptional = false,
        onNext = onNext
    )
}
