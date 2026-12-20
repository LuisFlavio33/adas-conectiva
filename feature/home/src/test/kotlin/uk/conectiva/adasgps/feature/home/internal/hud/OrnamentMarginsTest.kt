package uk.conectiva.adasgps.feature.home.internal.hud

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class OrnamentMarginsTest {

    private val gap = 10
    private val logoWidth = 100

    @Test
    fun `retrato empurra escala e logo para fora dos cartoes de cima e de baixo`() {
        val m = computeOrnamentMargins(
            HudMetrics(
                isLandscape = false,
                insets = InsetsPx(left = 0, top = 80, right = 0, bottom = 120),
                topContentPx = 200,
                bottomContentPx = 300,
                panelWidthPx = 0
            ),
            gapPx = gap,
            logoWidthPx = logoWidth
        )
        assertEquals(80 + 200 + gap, m.scaleBarTop)
        assertEquals(gap, m.scaleBarLeft)
        assertEquals(120 + 300 + gap, m.logoBottom)
        assertEquals(120 + 300 + gap, m.attributionBottom)
        assertEquals(gap, m.logoLeft)
        assertEquals(gap + logoWidth, m.attributionLeft)
    }

    @Test
    fun `paisagem empurra os ornamentos para a direita do painel lateral`() {
        val m = computeOrnamentMargins(
            HudMetrics(
                isLandscape = true,
                insets = InsetsPx(left = 60, top = 40, right = 60, bottom = 0),
                topContentPx = 200,
                bottomContentPx = 300,
                panelWidthPx = 900
            ),
            gapPx = gap,
            logoWidthPx = logoWidth
        )
        assertEquals(60 + 900 + gap, m.scaleBarLeft)
        assertEquals(40 + gap, m.scaleBarTop)
        assertEquals(60 + 900 + gap, m.logoLeft)
        assertEquals(60 + 900 + gap + logoWidth, m.attributionLeft)
        assertEquals(gap, m.logoBottom)
    }

    @Test
    fun `bussola fica no canto superior direito abaixo da barra de status`() {
        val portrait = computeOrnamentMargins(
            HudMetrics(false, InsetsPx(0, 80, 20, 0), topContentPx = 200, bottomContentPx = 0, panelWidthPx = 0),
            gapPx = gap, logoWidthPx = logoWidth
        )
        assertEquals(80 + 200 + gap, portrait.compassTop)
        assertEquals(20 + gap, portrait.compassRight)

        val landscape = computeOrnamentMargins(
            HudMetrics(true, InsetsPx(0, 40, 60, 0), topContentPx = 200, bottomContentPx = 0, panelWidthPx = 900),
            gapPx = gap, logoWidthPx = logoWidth
        )
        assertEquals(40 + gap, landscape.compassTop)
        assertEquals(60 + gap, landscape.compassRight)
    }

    @Test
    fun `sem conteudo medido usa so os insets do sistema e a folga`() {
        val m = computeOrnamentMargins(HudMetrics(), gapPx = gap, logoWidthPx = logoWidth)
        assertEquals(gap, m.scaleBarTop)
        assertEquals(gap, m.logoBottom)
    }
}

class RouteFitPaddingTest {

    private val gap = 24

    @Test
    fun `retrato reserva as faixas de cima e de baixo dos cartoes`() {
        val p = computeRouteFitPadding(
            HudMetrics(
                isLandscape = false,
                insets = InsetsPx(left = 0, top = 80, right = 0, bottom = 120),
                topContentPx = 200,
                bottomContentPx = 300
            ),
            gapPx = gap
        )
        assertEquals(RoutePadding(top = 80 + 200 + gap, left = gap, bottom = 120 + 300 + gap, right = gap), p)
    }

    @Test
    fun `paisagem reserva o painel lateral inteiro e nao as faixas de cima e de baixo`() {
        val p = computeRouteFitPadding(
            HudMetrics(
                isLandscape = true,
                insets = InsetsPx(left = 60, top = 40, right = 50, bottom = 30),
                topContentPx = 150,
                bottomContentPx = 220,
                panelWidthPx = 900
            ),
            gapPx = gap
        )
        // Os cartoes (top + bottom) estao dentro do painel da esquerda: a rota fica a direita dele.
        assertEquals(RoutePadding(top = 40 + gap, left = 60 + 900 + gap, bottom = 30 + gap, right = 50 + gap), p)
    }

    @Test
    fun `metricas ainda nao medidas nao contam como layout pronto`() {
        assertEquals(false, HudMetrics().isMeasured)
        assertEquals(true, HudMetrics(topContentPx = 1).isMeasured)
        assertEquals(true, HudMetrics(isLandscape = true, panelWidthPx = 500).isMeasured)
    }
}
