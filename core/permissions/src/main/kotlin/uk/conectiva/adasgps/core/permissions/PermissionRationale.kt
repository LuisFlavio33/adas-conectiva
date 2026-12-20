package uk.conectiva.adasgps.core.permissions

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector

data class PermissionRationale(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val icon: ImageVector
)
