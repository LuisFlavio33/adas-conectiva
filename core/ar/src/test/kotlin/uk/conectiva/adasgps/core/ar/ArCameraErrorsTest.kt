package uk.conectiva.adasgps.core.ar

import androidx.camera.core.CameraState
import androidx.camera.core.CameraUnavailableException
import androidx.camera.core.InitializationException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.concurrent.ExecutionException

class ArCameraErrorsTest {

    @Test
    fun `camera em uso por outro app`() {
        assertEquals(
            ArCameraError.IN_USE,
            classifyCameraFailure(CameraUnavailableException(CameraUnavailableException.CAMERA_IN_USE))
        )
        assertEquals(
            ArCameraError.IN_USE,
            classifyCameraFailure(CameraUnavailableException(CameraUnavailableException.CAMERA_MAX_IN_USE))
        )
    }

    @Test
    fun `camera desativada`() {
        assertEquals(
            ArCameraError.DISABLED,
            classifyCameraFailure(CameraUnavailableException(CameraUnavailableException.CAMERA_DISABLED))
        )
    }

    @Test
    fun `camera desconectada conta como nenhuma camera`() {
        assertEquals(
            ArCameraError.NO_CAMERA,
            classifyCameraFailure(CameraUnavailableException(CameraUnavailableException.CAMERA_DISCONNECTED))
        )
    }

    @Test
    fun `seletor sem camera correspondente conta como nenhuma camera`() {
        val e = IllegalArgumentException(
            "Provided camera selector unable to resolve a camera for the given use case"
        )
        assertEquals(ArCameraError.NO_CAMERA, classifyCameraFailure(e))
    }

    @Test
    fun `desembrulha ExecutionException e InitializationException`() {
        val inner = CameraUnavailableException(CameraUnavailableException.CAMERA_IN_USE)
        assertEquals(
            ArCameraError.IN_USE,
            classifyCameraFailure(ExecutionException(InitializationException(inner)))
        )
    }

    @Test
    fun `erro desconhecido vira UNKNOWN`() {
        assertEquals(ArCameraError.UNKNOWN, classifyCameraFailure(RuntimeException("boom")))
        assertEquals(ArCameraError.UNKNOWN, classifyCameraFailure(IllegalStateException()))
    }

    @Test
    fun `erros do estado da camera do CameraX`() {
        assertEquals(ArCameraError.IN_USE, classifyCameraStateError(CameraState.ERROR_CAMERA_IN_USE))
        assertEquals(ArCameraError.IN_USE, classifyCameraStateError(CameraState.ERROR_MAX_CAMERAS_IN_USE))
        assertEquals(ArCameraError.DISABLED, classifyCameraStateError(CameraState.ERROR_CAMERA_DISABLED))
        assertEquals(ArCameraError.UNKNOWN, classifyCameraStateError(CameraState.ERROR_CAMERA_FATAL_ERROR))
        assertEquals(ArCameraError.UNKNOWN, classifyCameraStateError(CameraState.ERROR_STREAM_CONFIG))
    }

    @Test
    fun `erro recuperavel do CameraX nao e mostrado ao usuario`() {
        assertNull(classifyCameraStateError(CameraState.ERROR_OTHER_RECOVERABLE_ERROR))
    }
}
