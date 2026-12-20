package uk.conectiva.adasgps.feature.onboarding.internal

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import uk.conectiva.adasgps.core.permissions.PermissionRationale
import uk.conectiva.adasgps.feature.onboarding.R

internal val LocationFgRationale = PermissionRationale(
    titleRes = R.string.onboarding_location_fg_title,
    descriptionRes = R.string.onboarding_location_fg_description,
    icon = Icons.Default.LocationOn
)

internal val LocationBgRationale = PermissionRationale(
    titleRes = R.string.onboarding_location_bg_title,
    descriptionRes = R.string.onboarding_location_bg_description,
    icon = Icons.Default.LocationOn
)

internal val CameraRationale = PermissionRationale(
    titleRes = R.string.onboarding_camera_title,
    descriptionRes = R.string.onboarding_camera_description,
    icon = Icons.Default.PhotoCamera
)

internal val NotificationsRationale = PermissionRationale(
    titleRes = R.string.onboarding_notifications_title,
    descriptionRes = R.string.onboarding_notifications_description,
    icon = Icons.Default.Notifications
)
