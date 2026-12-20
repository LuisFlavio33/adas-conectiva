package uk.conectiva.adasgps.feature.home.internal

import uk.conectiva.adasgps.core.mapbox.CameraDefaults
import uk.conectiva.adasgps.feature.home.CameraMode

/** Zoom/inclinação da câmera enquanto segue o puck. */
internal data class FollowParams(val zoom: Double, val pitch: Double)

internal fun CameraMode.followParams(): FollowParams? = when (this) {
    CameraMode.FOLLOW_3D -> FollowParams(
        CameraDefaults.DEFAULT_ZOOM_FOLLOW_3D,
        CameraDefaults.DEFAULT_PITCH_3D
    )
    CameraMode.FOLLOW_2D -> FollowParams(
        CameraDefaults.DEFAULT_ZOOM_FOLLOW_2D,
        CameraDefaults.DEFAULT_PITCH_2D
    )
    CameraMode.FREE -> null
}

/**
 * Mantém no máximo UM listener de seguimento registrado, trocando-o quando o modo muda e
 * removendo-o em FREE e no [dispose]. Antes, cada recomposição adicionava um listener novo ao
 * mapa (vazamento) e o listener continuava forçando a câmera mesmo depois de o usuário arrastar o mapa.
 *
 * [L] é o tipo do listener (no app, `OnIndicatorPositionChangedListener`); o controlador não
 * conhece o Mapbox, o que permite testá-lo em JVM.
 */
internal class FollowController<L : Any>(
    private val attach: (L) -> Unit,
    private val detach: (L) -> Unit,
    private val createListener: (FollowParams) -> L,
    private val snapToCurrent: (FollowParams) -> Unit
) {
    private var current: L? = null
    private var currentParams: FollowParams? = null
    private var disposed = false

    fun apply(mode: CameraMode) {
        if (disposed) return
        val params = mode.followParams()
        if (params == currentParams) return
        current?.let(detach)
        current = null
        currentParams = params
        if (params != null) {
            val listener = createListener(params)
            current = listener
            attach(listener)
            snapToCurrent(params)
        }
    }

    fun dispose() {
        if (disposed) return
        disposed = true
        current?.let(detach)
        current = null
        currentParams = null
    }
}
