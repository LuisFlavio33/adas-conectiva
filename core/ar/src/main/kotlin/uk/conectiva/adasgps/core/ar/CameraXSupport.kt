package uk.conectiva.adasgps.core.ar

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.util.Log
import android.util.SizeF
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import uk.conectiva.adasgps.domain.ar.CameraFacing
import uk.conectiva.adasgps.domain.ar.CameraOption
import uk.conectiva.adasgps.domain.ar.SystemCamera
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.PI
import kotlin.math.atan

private const val TAG = "CameraXSupport"

/** Campo de visão da câmera, em radianos. */
internal data class FieldOfView(val horizontalRad: Float, val verticalRad: Float) {
    companion object {
        /** Usado quando o aparelho (ex.: câmera USB) não informa sensor/focal. */
        val Fallback = FieldOfView(
            horizontalRad = (60.0 * PI / 180.0).toFloat(),
            verticalRad = (45.0 * PI / 180.0).toFloat()
        )
    }
}

/** Aguarda o [ProcessCameraProvider] sem bloquear a thread. */
internal suspend fun awaitCameraProvider(context: Context): ProcessCameraProvider =
    suspendCancellableCoroutine { cont ->
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener(
            {
                try {
                    cont.resume(future.get())
                } catch (t: Throwable) {
                    cont.resumeWithException(t)
                }
            },
            ContextCompat.getMainExecutor(context)
        )
        cont.invokeOnCancellation { future.cancel(false) }
    }

/**
 * Câmeras que o sistema (Camera2) lista agora. Diferente da lista do CameraX, esta reflete câmeras
 * USB plugadas depois da inicialização do app.
 */
internal fun systemCameras(context: Context): List<SystemCamera> {
    val manager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return emptyList()
    val ids = runCatching { manager.cameraIdList.toList() }.getOrDefault(emptyList())
    return ids.map { id ->
        val capabilities = runCatching {
            manager.getCameraCharacteristics(id).get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
        }.getOrNull()
        val backwardCompatible = capabilities?.contains(
            CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_BACKWARD_COMPATIBLE
        ) == true
        SystemCamera(id = id, backwardCompatible = backwardCompatible)
    }
}

/** Converte a [CameraInfo] do CameraX na opção de domínio (id do Camera2 + lado). */
@OptIn(ExperimentalCamera2Interop::class)
internal fun CameraInfo.toCameraOptionOrNull(): CameraOption? {
    val id = runCatching { Camera2CameraInfo.from(this).cameraId }.getOrNull() ?: return null
    val facing = when (runCatching { lensFacing }.getOrDefault(CameraSelector.LENS_FACING_UNKNOWN)) {
        CameraSelector.LENS_FACING_BACK -> CameraFacing.BACK
        CameraSelector.LENS_FACING_FRONT -> CameraFacing.FRONT
        CameraSelector.LENS_FACING_EXTERNAL -> CameraFacing.EXTERNAL
        else -> CameraFacing.UNKNOWN
    }
    return CameraOption(id = id, facing = facing)
}

/** Seletor que casa exatamente a câmera de id [cameraId] (inclui câmeras USB/externas). */
@OptIn(ExperimentalCamera2Interop::class)
internal fun selectorForCameraId(cameraId: String): CameraSelector =
    CameraSelector.Builder()
        .addCameraFilter { infos ->
            infos.filter { info ->
                runCatching { Camera2CameraInfo.from(info).cameraId }.getOrNull() == cameraId
            }
        }
        .build()

@OptIn(ExperimentalCamera2Interop::class)
internal fun readFieldOfView(cameraInfo: CameraInfo): FieldOfView {
    val camera2Info = runCatching { Camera2CameraInfo.from(cameraInfo) }.getOrNull()
    val sensorSize: SizeF? = runCatching {
        camera2Info?.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
    }.getOrNull()
    val focalLengths: FloatArray? = runCatching {
        camera2Info?.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
    }.getOrNull()

    if (sensorSize == null || focalLengths == null || focalLengths.isEmpty() || focalLengths[0] <= 0f) {
        Log.w(TAG, "Camera2 FOV unavailable; using 60°/45° fallback")
        return FieldOfView.Fallback
    }
    val focal = focalLengths[0]
    return FieldOfView(
        horizontalRad = (2 * atan((sensorSize.width / (2 * focal)).toDouble())).toFloat(),
        verticalRad = (2 * atan((sensorSize.height / (2 * focal)).toDouble())).toFloat()
    )
}
