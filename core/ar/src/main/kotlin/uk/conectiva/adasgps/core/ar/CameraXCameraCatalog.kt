package uk.conectiva.adasgps.core.ar

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import uk.conectiva.adasgps.domain.ar.CameraCatalog
import uk.conectiva.adasgps.domain.ar.CameraOption
import uk.conectiva.adasgps.domain.ar.undetectedCameraIds
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lista as câmeras que o CameraX enxerga (traseira, frontal e externas/USB).
 *
 * Atenção: no CameraX 1.4.1 a lista é montada quando o provider é iniciado e não é atualizada;
 * uma câmera plugada depois não aparece até reiniciar o app. [undetectedCameraIds] compara com o
 * Camera2 para avisar o usuário disso.
 */
@Singleton
class CameraXCameraCatalog @Inject constructor(
    @ApplicationContext private val context: Context
) : CameraCatalog {

    override suspend fun availableCameras(): List<CameraOption> =
        try {
            awaitCameraProvider(context).availableCameraInfos.mapNotNull { it.toCameraOptionOrNull() }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w("CameraXCameraCatalog", "Could not list cameras", t)
            emptyList()
        }

    override suspend fun undetectedCameraIds(): List<String> =
        try {
            val cameraXIds = awaitCameraProvider(context).availableCameraInfos
                .mapNotNull { it.toCameraOptionOrNull()?.id }
            undetectedCameraIds(cameraXIds, systemCameras(context))
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w("CameraXCameraCatalog", "Could not compare cameras with Camera2", t)
            emptyList()
        }
}
