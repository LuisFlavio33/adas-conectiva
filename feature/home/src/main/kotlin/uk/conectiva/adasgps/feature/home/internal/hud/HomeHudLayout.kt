package uk.conectiva.adasgps.feature.home.internal.hud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Tags das regiões do HUD (usadas pelos testes de layout). */
internal object HudTags {
    const val TOP = "hud_top"
    const val BOTTOM = "hud_bottom"
    const val MIDDLE = "hud_middle"
    const val RAIL = "hud_rail"
    const val RESTART_APP = "hud_restart_app"
}

/** Largura máxima do painel lateral (cartões) em paisagem. */
internal val HudPanelMaxWidth: Dp = 380.dp

/** Fração máxima da largura ocupada pelo painel lateral em paisagem. */
private const val HUD_PANEL_WIDTH_FRACTION = 0.5f

/**
 * Esqueleto de posicionamento do HUD sobre o mapa ou a câmera. Cada região tem espaço próprio,
 * então nada sobrepõe nada por construção:
 *
 *  - Retrato:   [top] / (meio + [rail]) / [bottom], de cima para baixo.
 *  - Paisagem:  painel esquerdo ([top] ... [bottom]) | meio | [rail] à direita.
 *
 * [rail] é a coluna de botões flutuantes (alinhada embaixo, com largura própria), [middle] é o
 * conteúdo do meio (ex.: aviso de erro da câmera) e [snackbar] fica no rodapé do meio.
 * Tudo respeita os insets de sistema (barras, recorte de tela, teclado).
 * As medidas ficam disponíveis em [onMetrics] para acomodar os ornamentos do mapa.
 */
@Composable
internal fun HomeHudLayout(
    modifier: Modifier = Modifier,
    onMetrics: (HudMetrics) -> Unit = {},
    top: @Composable () -> Unit = {},
    middle: @Composable BoxScope.() -> Unit = {},
    bottom: @Composable () -> Unit = {},
    rail: @Composable ColumnScope.() -> Unit = {},
    snackbar: @Composable () -> Unit = {}
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safe = WindowInsets.safeDrawing
    val insets = InsetsPx(
        left = safe.getLeft(density, layoutDirection),
        top = safe.getTop(density),
        right = safe.getRight(density, layoutDirection),
        bottom = safe.getBottom(density)
    )

    var topPx by remember { mutableIntStateOf(0) }
    var bottomPx by remember { mutableIntStateOf(0) }
    var panelWidthPx by remember { mutableIntStateOf(0) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight
        val panelWidth = minOf(maxWidth * HUD_PANEL_WIDTH_FRACTION, HudPanelMaxWidth)

        val metrics = HudMetrics(
            isLandscape = isLandscape,
            insets = insets,
            topContentPx = topPx,
            bottomContentPx = bottomPx,
            panelWidthPx = panelWidthPx
        )
        LaunchedEffect(metrics) { onMetrics(metrics) }

        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            if (isLandscape) {
                Row(Modifier.fillMaxSize()) {
                    Column(
                        Modifier
                            .width(panelWidth)
                            .fillMaxHeight()
                            .onSizeChanged { panelWidthPx = it.width }
                    ) {
                        Box(Modifier.testTag(HudTags.TOP).onSizeChanged { topPx = it.height }) { top() }
                        Spacer(Modifier.weight(1f))
                        Box(Modifier.testTag(HudTags.BOTTOM).onSizeChanged { bottomPx = it.height }) { bottom() }
                    }
                    HudMiddle(Modifier.weight(1f).fillMaxHeight(), middle, snackbar)
                    HudRail(rail)
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxWidth().testTag(HudTags.TOP).onSizeChanged { topPx = it.height }) { top() }
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        HudMiddle(Modifier.weight(1f).fillMaxHeight(), middle, snackbar)
                        HudRail(rail)
                    }
                    Box(Modifier.fillMaxWidth().testTag(HudTags.BOTTOM).onSizeChanged { bottomPx = it.height }) { bottom() }
                }
            }
        }
    }
}

@Composable
private fun HudMiddle(
    modifier: Modifier,
    middle: @Composable BoxScope.() -> Unit,
    snackbar: @Composable () -> Unit
) {
    Box(modifier.testTag(HudTags.MIDDLE)) {
        middle()
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) { snackbar() }
    }
}

@Composable
private fun HudRail(rail: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxHeight().testTag(HudTags.RAIL).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom),
        horizontalAlignment = Alignment.End,
        content = rail
    )
}
