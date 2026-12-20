package uk.conectiva.adasgps.core.ar

import android.util.Log
import androidx.camera.core.CameraState
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation
import uk.conectiva.adasgps.domain.ar.CameraIntrinsics
import uk.conectiva.adasgps.domain.ar.CameraResolution
import uk.conectiva.adasgps.domain.ar.resolveCamera
import uk.conectiva.adasgps.domain.ar.undetectedCameraIds

private const val TAG = "ArHost"

/** Fase interna do bind da câmera; o [ArCameraState] público é derivado dela e do tamanho da tela. */
private sealed interface Phase {
    data object Starting : Phase
    data class Bound(val fov: FieldOfView) : Phase
    data class Failed(val error: ArCameraError, val detail: String?) : Phase
}

/**
 * Preview da câmera do AR. Escolhe a câmera por [preferredCameraId] > externa (USB) > traseira > qualquer
 * (ver [resolveCamera]) e nunca derruba o app: qualquer falha vira [ArCameraState.Failed].
 *
 * [content] é desenhado sobre o preview e recebe sempre o estado atual (inclusive em falha), de modo que o
 * HUD (parar navegação etc.) não depende de a câmera ter aberto nem de haver intrínsecos. As sobreposições
 * projetadas só devem ser desenhadas em [ArCameraState.Ready]. `retry` tenta abrir a câmera de novo, mas
 * NÃO faz aparecer uma câmera plugada depois: no CameraX 1.4.1 a lista de câmeras é fixa desde a inicialização
 * do processo; nesse caso o estado é [ArCameraError.RESTART_NEEDED] e só reiniciar o app resolve.
 */
@Composable
fun ArHost(
    modifier: Modifier = Modifier,
    preferredCameraId: String? = null,
    content: @Composable BoxScope.(state: ArCameraState, retry: () -> Unit) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember(context) { PreviewView(context) }
    var attempt by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf<Phase>(Phase.Starting) }
    var sizePx by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(lifecycleOwner, preferredCameraId, attempt) {
        phase = Phase.Starting
        var provider: ProcessCameraProvider? = null
        var preview: Preview? = null
        var cameraState: LiveData<CameraState>? = null
        var fov = FieldOfView.Fallback
        val observer = Observer<CameraState> { st ->
            val error = st.error?.let { classifyCameraStateError(it.code) }
            if (error != null) {
                phase = Phase.Failed(error, st.error?.cause?.message)
            } else if (st.type == CameraState.Type.OPEN && phase is Phase.Failed) {
                phase = Phase.Bound(fov)
            }
        }
        try {
            provider = awaitCameraProvider(context)
            val candidates = provider.availableCameraInfos
                .mapNotNull { info -> info.toCameraOptionOrNull()?.let { it to info } }
            val options = candidates.map { it.first }
            // A lista do CameraX é fixa desde a inicialização: compara com o Camera2 para
            // distinguir "não há câmera" de "há uma câmera USB que só um reinício revela".
            val undetected = undetectedCameraIds(options.map { it.id }, systemCameras(context))
            val chosen = when (val resolution = resolveCamera(options, preferredCameraId, undetected)) {
                is CameraResolution.Use -> resolution.camera
                CameraResolution.NoCamera -> {
                    phase = Phase.Failed(ArCameraError.NO_CAMERA, null)
                    return@LaunchedEffect
                }
                CameraResolution.RestartNeeded -> {
                    phase = Phase.Failed(ArCameraError.RESTART_NEEDED, null)
                    return@LaunchedEffect
                }
            }
            Log.i(TAG, "Opening camera id=${chosen.id} facing=${chosen.facing}")

            preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            provider.unbindAll()
            val camera = provider.bindToLifecycle(
                lifecycleOwner,
                selectorForCameraId(chosen.id),
                preview
            )
            fov = readFieldOfView(camera.cameraInfo)
            phase = Phase.Bound(fov)
            cameraState = camera.cameraInfo.cameraState.also { it.observe(lifecycleOwner, observer) }
            awaitCancellation()
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to open camera", t)
            phase = Phase.Failed(classifyCameraFailure(t), t.message)
        } finally {
            cameraState?.removeObserver(observer)
            preview?.let { runCatching { provider?.unbind(it) } }
        }
    }

    val state: ArCameraState = when (val p = phase) {
        Phase.Starting -> ArCameraState.Starting
        is Phase.Failed -> ArCameraState.Failed(p.error, p.detail)
        is Phase.Bound ->
            if (sizePx.width > 0 && sizePx.height > 0) {
                ArCameraState.Ready(
                    CameraIntrinsics(
                        horizontalFovRad = p.fov.horizontalRad,
                        verticalFovRad = p.fov.verticalRad,
                        screenWidthPx = sizePx.width,
                        screenHeightPx = sizePx.height
                    )
                )
            } else {
                ArCameraState.Starting
            }
    }

    Box(modifier = modifier.fillMaxSize().onSizeChanged { sizePx = it }) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { previewView }
        )
        content(state) { attempt++ }
    }
}
