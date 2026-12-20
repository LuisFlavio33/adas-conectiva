package uk.conectiva.adasgps.feature.home.internal.hud

/** Insets do sistema (barras, recorte de tela, teclado), em pixels. */
internal data class InsetsPx(
    val left: Int = 0,
    val top: Int = 0,
    val right: Int = 0,
    val bottom: Int = 0
)

/**
 * Geometria da camada de HUD sobre o mapa/câmera, em pixels, medida em tempo de execução:
 * em retrato os cartões ocupam a faixa de cima e a de baixo; em paisagem, um painel lateral à esquerda.
 */
internal data class HudMetrics(
    val isLandscape: Boolean = false,
    val insets: InsetsPx = InsetsPx(),
    val topContentPx: Int = 0,
    val bottomContentPx: Int = 0,
    val panelWidthPx: Int = 0
) {
    /** Falso até o HUD ser medido pela primeira vez (todas as medidas ainda zeradas). */
    val isMeasured: Boolean
        get() = topContentPx > 0 || bottomContentPx > 0 || panelWidthPx > 0
}

/** Margens (px) dos ornamentos do Mapbox para que não fiquem sob o HUD nem sob as barras do sistema. */
internal data class OrnamentMargins(
    val scaleBarLeft: Int,
    val scaleBarTop: Int,
    val logoLeft: Int,
    val logoBottom: Int,
    val attributionLeft: Int,
    val attributionBottom: Int,
    val compassTop: Int,
    val compassRight: Int
)

internal fun computeOrnamentMargins(
    metrics: HudMetrics,
    gapPx: Int,
    logoWidthPx: Int
): OrnamentMargins {
    val insets = metrics.insets
    val leftReserved = if (metrics.isLandscape) metrics.panelWidthPx else 0
    val topReserved = if (metrics.isLandscape) 0 else metrics.topContentPx
    val bottomReserved = if (metrics.isLandscape) 0 else metrics.bottomContentPx

    val left = insets.left + leftReserved + gapPx
    val bottom = insets.bottom + bottomReserved + gapPx
    return OrnamentMargins(
        scaleBarLeft = left,
        scaleBarTop = insets.top + topReserved + gapPx,
        logoLeft = left,
        logoBottom = bottom,
        attributionLeft = left + logoWidthPx,
        attributionBottom = bottom,
        compassTop = insets.top + topReserved + gapPx,
        compassRight = insets.right + gapPx
    )
}

/** Folga (px) em cada borda da área do mapa livre dos cartões, usada para enquadrar a rota. */
internal data class RoutePadding(val top: Int, val left: Int, val bottom: Int, val right: Int)

/**
 * Padding para enquadrar a rota no mapa de modo que ela fique na parte visível, fora dos cartões:
 * em retrato reserva as faixas de cima e de baixo; em paisagem reserva o painel lateral inteiro
 * (os cartões de cima e de baixo ficam dentro dele) e só as barras do sistema nas outras bordas.
 */
internal fun computeRouteFitPadding(metrics: HudMetrics, gapPx: Int): RoutePadding {
    val insets = metrics.insets
    return if (metrics.isLandscape) {
        RoutePadding(
            top = insets.top + gapPx,
            left = insets.left + metrics.panelWidthPx + gapPx,
            bottom = insets.bottom + gapPx,
            right = insets.right + gapPx
        )
    } else {
        RoutePadding(
            top = insets.top + metrics.topContentPx + gapPx,
            left = insets.left + gapPx,
            bottom = insets.bottom + metrics.bottomContentPx + gapPx,
            right = insets.right + gapPx
        )
    }
}
