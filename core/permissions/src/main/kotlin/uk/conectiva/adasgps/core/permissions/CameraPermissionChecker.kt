package uk.conectiva.adasgps.core.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

interface CameraPermissionChecker {
    fun hasCamera(): Boolean
}

class CameraPermissionCheckerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : CameraPermissionChecker {
    override fun hasCamera(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
}
