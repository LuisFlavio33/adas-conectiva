package uk.conectiva.adasgps.feature.home.internal.hud

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import uk.conectiva.adasgps.core.ar.ArCameraError
import uk.conectiva.adasgps.core.designsystem.R as DsR
import uk.conectiva.adasgps.core.ar.ArCameraState
import uk.conectiva.adasgps.domain.ar.CameraIntrinsics
import uk.conectiva.adasgps.domain.ar.ViewMode
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.navigation.Maneuver
import uk.conectiva.adasgps.domain.navigation.ManeuverModifier
import uk.conectiva.adasgps.domain.navigation.ManeuverType
import uk.conectiva.adasgps.domain.navigation.Route
import uk.conectiva.adasgps.domain.navigation.TripProgress
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.search.Place
import uk.conectiva.adasgps.domain.search.SearchSuggestion
import uk.conectiva.adasgps.feature.home.CameraMode
import uk.conectiva.adasgps.feature.home.HomeUiState
import uk.conectiva.adasgps.feature.home.R

/**
 * Testes de layout do HUD em JVM (Robolectric + Compose): garantem, nos tamanhos do celular de teste
 * (1080x2372 a 480 dpi = 360x790 dp) e de uma central multimídia, que as regiões do HUD não se
 * sobrepõem e que os botões não saem da tela.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HomeHudLayoutTest {

    @get:Rule
    val rule = createComposeRule()

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    // ------------------------------------------------------------------ fixtures

    private val here = Location(
        latitude = -23.55, longitude = -46.63,
        altitudeMeters = null, accuracyMeters = null,
        speedMps = 8f, bearingDegrees = 90f, timestampMs = 0L
    )
    private val place = Place(
        id = "p1",
        name = "Avenida Paulista, 1578 - Bela Vista",
        address = "Avenida Paulista, 1578, Bela Vista, São Paulo - SP, 01310-200, Brasil",
        coordinates = here,
        featureType = "address"
    )
    private val turn = Maneuver(
        ManeuverType.TURN, ManeuverModifier.LEFT,
        "Vire à esquerda na Avenida Brigadeiro Faria Lima", 300.0, here
    )
    private val route = Route(
        id = "r1", geometry = listOf(here, here), distanceMeters = 12_400.0,
        durationSeconds = 1_800.0, maneuvers = listOf(turn)
    )
    private val progress = TripProgress(
        currentLocation = here, distanceRemainingMeters = 8_300.0,
        durationRemainingSeconds = 1_100.0, etaEpochMs = 1_700_000_000_000L,
        currentManeuver = null, nextManeuver = turn, isComplete = false, locationFresh = true
    )

    private fun idle(mode: ViewMode = ViewMode.MAP) =
        HomeUiState.Idle(true, true, CameraMode.FREE, mode)

    private fun searching() = HomeUiState.Searching(
        true, true, CameraMode.FREE, "av",
        suggestions = List(8) { SearchSuggestion("s$it", "Avenida Paulista $it", "São Paulo", null, 1200.0) },
        isLoading = false
    )

    private fun preview(mode: ViewMode = ViewMode.MAP) =
        HomeUiState.RoutePreview(true, true, CameraMode.FREE, place, route, viewMode = mode)

    private fun navigating(mode: ViewMode = ViewMode.MAP) =
        HomeUiState.Navigating(true, true, CameraMode.FOLLOW_3D, route, progress, viewMode = mode)

    private val ready = ArCameraState.Ready(CameraIntrinsics(1f, 0.8f, 1000, 500))

    // ------------------------------------------------------------------- helpers

    private fun setMapHud(state: HomeUiState, rootHeightDp: Int? = null) {
        rule.setContent {
            MaterialTheme {
                val sized = if (rootHeightDp != null) Modifier.height(rootHeightDp.dp) else Modifier
                Box(sized) {
                    MapHud(
                        state = state,
                        actions = HomeActions(),
                        onOpenSettings = {},
                        onStartNavigation = {},
                        compactCards = true
                    )
                }
            }
        }
    }

    private fun setArHud(state: HomeUiState, camera: ArCameraState) {
        rule.setContent {
            MaterialTheme {
                ArHud(
                    state = state,
                    cameraState = camera,
                    units = Units.METRIC,
                    speedMps = 8f,
                    actions = HomeActions(),
                    onRetryCamera = {},
                    onChooseCamera = {},
                    onStartNavigation = {}
                )
            }
        }
    }

    private fun bounds(tag: String): DpRect = rule.onNodeWithTag(tag).getBoundsInRoot()

    private fun overlaps(a: DpRect, b: DpRect): Boolean =
        a.left < b.right && b.left < a.right && a.top < b.bottom && b.top < a.bottom

    private fun isEmpty(r: DpRect) = r.right - r.left <= 0.dp || r.bottom - r.top <= 0.dp

    /** Regiões do HUD dentro da tela e sem sobreposição entre si. */
    private fun assertRegionsDisjointAndInside() {
        val root = rule.onRoot().getBoundsInRoot()
        val regions = listOf(HudTags.TOP, HudTags.BOTTOM, HudTags.MIDDLE, HudTags.RAIL)
            .associateWith { bounds(it) }
        regions.forEach { (tag, r) ->
            assertTrue("$tag fora da tela: $r em $root", r.left >= root.left && r.top >= root.top &&
                r.right <= root.right && r.bottom <= root.bottom)
        }
        val tags = regions.keys.toList()
        for (i in tags.indices) for (j in i + 1 until tags.size) {
            val a = regions.getValue(tags[i]); val b = regions.getValue(tags[j])
            if (isEmpty(a) || isEmpty(b)) continue
            assertTrue("${tags[i]} $a sobrepõe ${tags[j]} $b", !overlaps(a, b))
        }
    }

    private fun assertInsideRoot(label: String, r: DpRect) {
        val root = rule.onRoot().getBoundsInRoot()
        assertTrue("$label fora da tela: $r em $root", r.left >= root.left && r.top >= root.top &&
            r.right <= root.right && r.bottom <= root.bottom)
    }

    private fun text(id: Int) = context.getString(id)

    // ------------------------------------------------- celular em retrato (360x790 dp)

    @Test
    @Config(qualifiers = "w360dp-h790dp-port-xxhdpi")
    fun retrato_tamanho_da_tela() {
        setMapHud(idle())
        val root = rule.onRoot().getBoundsInRoot()
        assertEquals(360f, root.right.value, 1f)
        // A altura útil é menor que 790 dp porque o Robolectric já desconta as barras do sistema.
        assertTrue("altura inesperada ${root.bottom}", root.bottom.value in 650f..790f)
    }

    @Test
    @Config(qualifiers = "w360dp-h790dp-port-xxhdpi")
    fun retrato_mapa_ocioso_fab_nao_cobre_a_busca() {
        setMapHud(idle())
        assertRegionsDisjointAndInside()
        val fab = rule.onNodeWithContentDescription(text(R.string.home_view_ar_cd)).getBoundsInRoot()
        assertTrue("FAB sobre a busca", !overlaps(fab, bounds(HudTags.TOP)))
    }

    @Test
    @Config(qualifiers = "w360dp-h790dp-port-xxhdpi")
    fun retrato_previa_da_rota() {
        setMapHud(preview())
        assertRegionsDisjointAndInside()
        rule.onNodeWithText(text(R.string.home_start_navigation)).assertIsDisplayed()
        val fab = rule.onNodeWithContentDescription(text(R.string.home_view_ar_cd)).getBoundsInRoot()
        assertTrue("FAB sobre a busca", !overlaps(fab, bounds(HudTags.TOP)))
        assertTrue("FAB sobre o cartão", !overlaps(fab, bounds(HudTags.BOTTOM)))
    }

    @Test
    @Config(qualifiers = "w360dp-h790dp-port-xxhdpi")
    fun retrato_navegando_fab_nao_cobre_a_faixa_de_manobra_nem_a_chegada() {
        setMapHud(navigating())
        assertRegionsDisjointAndInside()
        val fab = rule.onNodeWithContentDescription(text(R.string.home_view_ar_cd)).getBoundsInRoot()
        assertTrue("FAB sobre a manobra", !overlaps(fab, bounds(HudTags.TOP)))
        assertTrue("FAB sobre o ETA", !overlaps(fab, bounds(HudTags.BOTTOM)))
    }

    @Test
    @Config(qualifiers = "w360dp-h790dp-port-xxhdpi")
    fun retrato_buscando_resultados_dentro_da_tela() {
        setMapHud(searching())
        assertInsideRoot("topo", bounds(HudTags.TOP))
    }

    // --------------------------------------------- celular em paisagem (790x360 dp)

    @Test
    @Config(qualifiers = "w790dp-h360dp-land-xxhdpi")
    fun paisagem_mapa_ocioso() {
        setMapHud(idle())
        assertRegionsDisjointAndInside()
        val fab = rule.onNodeWithContentDescription(text(R.string.home_view_ar_cd)).getBoundsInRoot()
        assertTrue("FAB sobre a busca", !overlaps(fab, bounds(HudTags.TOP)))
    }

    @Test
    @Config(qualifiers = "w790dp-h360dp-land-xxhdpi")
    fun paisagem_previa_da_rota_botao_iniciar_visivel() {
        setMapHud(preview())
        assertRegionsDisjointAndInside()
        rule.onNodeWithText(text(R.string.home_start_navigation)).assertIsDisplayed()
        assertInsideRoot("Iniciar navegação", rule.onNodeWithText(text(R.string.home_start_navigation)).getBoundsInRoot())
    }

    @Test
    @Config(qualifiers = "w790dp-h360dp-land-xxhdpi")
    fun paisagem_previa_da_rota_com_barras_do_sistema_ocupando_altura() {
        // Pior caso: ~48 dp de altura tomados por barra de status e de navegação.
        setMapHud(preview(), rootHeightDp = 312)
        rule.onNodeWithText(text(R.string.home_start_navigation)).assertIsDisplayed()
        assertInsideRoot("Iniciar navegação", rule.onNodeWithText(text(R.string.home_start_navigation)).getBoundsInRoot())
        assertRegionsDisjointAndInside()
    }

    @Test
    @Config(qualifiers = "w790dp-h360dp-land-xxhdpi")
    fun paisagem_navegando_mapa() {
        setMapHud(navigating())
        assertRegionsDisjointAndInside()
        val fab = rule.onNodeWithContentDescription(text(R.string.home_view_ar_cd)).getBoundsInRoot()
        assertTrue("FAB sobre a manobra", !overlaps(fab, bounds(HudTags.TOP)))
        assertTrue("FAB sobre o ETA", !overlaps(fab, bounds(HudTags.BOTTOM)))
    }

    @Test
    @Config(qualifiers = "w790dp-h360dp-land-xxhdpi")
    fun paisagem_barra_de_busca_nao_ocupa_30_por_cento_da_altura() {
        setMapHud(idle())
        val top = bounds(HudTags.TOP)
        val heightFraction = (top.bottom - top.top).value / 360f
        assertTrue("barra de topo ocupa ${heightFraction * 100}% da altura", heightFraction < 0.25f)
    }

    // ------------------------------------------------------------- AR em paisagem

    @Test
    @Config(qualifiers = "w790dp-h360dp-land-xxhdpi")
    fun ar_navegando_velocimetro_nao_cobre_o_cartao_de_chegada() {
        setArHud(navigating(ViewMode.AR), ready)
        assertRegionsDisjointAndInside()
        val speed = rule.onNodeWithText("29 km/h").getBoundsInRoot()
        val eta = rule.onNodeWithContentDescription(text(R.string.home_stop_navigation_cd)).getBoundsInRoot()
        assertTrue("velocímetro $speed sobre o ETA $eta", !overlaps(speed, eta))
        val fab = rule.onNodeWithContentDescription(text(R.string.home_view_map_cd)).getBoundsInRoot()
        assertTrue("FAB sobre o velocímetro", !overlaps(fab, speed))
        assertTrue("FAB sobre o ETA", !overlaps(fab, eta))
    }

    @Test
    @Config(qualifiers = "w790dp-h360dp-land-xxhdpi")
    fun ar_erro_de_camera_mantem_o_hud_e_o_aviso_fica_no_meio() {
        setArHud(navigating(ViewMode.AR), ArCameraState.Failed(ArCameraError.NO_CAMERA))
        assertRegionsDisjointAndInside()
        // O HUD continua: dá para parar a navegação.
        rule.onNodeWithContentDescription(text(R.string.home_stop_navigation_cd)).assertIsDisplayed()
        // Aviso de erro visível e dentro da região do meio.
        rule.onNodeWithText(text(R.string.home_camera_error_title)).assertIsDisplayed()
        val message = rule.onNodeWithText(text(R.string.home_camera_error_none)).getBoundsInRoot()
        val middle = bounds(HudTags.MIDDLE)
        assertTrue("aviso $message fora do meio $middle", message.left >= middle.left &&
            message.right <= middle.right && message.top >= middle.top && message.bottom <= middle.bottom)
    }

    @Test
    @Config(qualifiers = "w790dp-h360dp-land-xxhdpi")
    fun ar_camera_conectada_depois_pede_reiniciar_o_app_em_vez_de_tentar_de_novo() {
        setArHud(navigating(ViewMode.AR), ArCameraState.Failed(ArCameraError.RESTART_NEEDED))
        assertRegionsDisjointAndInside()
        rule.onNodeWithContentDescription(text(R.string.home_stop_navigation_cd)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.home_camera_error_restart_needed)).assertIsDisplayed()
        rule.onNodeWithTag(HudTags.RESTART_APP).assertIsDisplayed()
        rule.onNodeWithText(text(DsR.string.ds_action_retry)).assertDoesNotExist()
        val button = rule.onNodeWithTag(HudTags.RESTART_APP).getBoundsInRoot()
        val middle = bounds(HudTags.MIDDLE)
        assertTrue("botão $button fora do meio $middle", button.left >= middle.left &&
            button.right <= middle.right && button.top >= middle.top && button.bottom <= middle.bottom)
    }

    @Test
    @Config(qualifiers = "w790dp-h360dp-land-xxhdpi")
    fun ar_previa_da_rota_botao_iniciar_visivel() {
        setArHud(preview(ViewMode.AR), ready)
        assertRegionsDisjointAndInside()
        rule.onNodeWithText(text(R.string.home_start_navigation)).assertIsDisplayed()
    }

    // ----------------------------------------------- central multimídia (1024x600 dp)

    @Test
    @Config(qualifiers = "w1024dp-h600dp-land-mdpi")
    fun multimidia_ar_navegando_com_camera_ocupada() {
        setArHud(navigating(ViewMode.AR), ArCameraState.Failed(ArCameraError.IN_USE))
        assertRegionsDisjointAndInside()
        rule.onNodeWithContentDescription(text(R.string.home_stop_navigation_cd)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.home_camera_error_busy)).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1024dp-h600dp-land-mdpi")
    fun multimidia_mapa_previa_da_rota() {
        setMapHud(preview())
        assertRegionsDisjointAndInside()
        rule.onNodeWithText(text(R.string.home_start_navigation)).assertIsDisplayed()
    }

    // ------------------- multimídia 1024x600 px a 240 dpi (hdpi) = ~683x400 dp, paisagem

    /** [inner] inteiro dentro de [outer] (nenhum pedaço do botão cortado pela região). */
    private fun assertWithin(label: String, inner: DpRect, outer: DpRect, outerName: String) {
        assertTrue(
            "$label $inner não cabe inteiro em $outerName $outer",
            inner.left >= outer.left && inner.right <= outer.right &&
                inner.top >= outer.top && inner.bottom <= outer.bottom
        )
    }

    @Test
    @Config(qualifiers = "w683dp-h400dp-land-hdpi")
    fun multimidia_hdpi_tamanho_da_tela() {
        setArHud(navigating(ViewMode.AR), ready)
        val metrics = context.resources.displayMetrics
        assertEquals(1024f, metrics.widthPixels.toFloat(), 2f)
        assertEquals(1.5f, metrics.density, 0.01f)
        val root = rule.onRoot().getBoundsInRoot()
        assertEquals(683f, root.right.value, 1f)
        assertTrue("paisagem esperada: $root", root.right > root.bottom)
    }

    @Test
    @Config(qualifiers = "w683dp-h400dp-land-hdpi")
    fun multimidia_hdpi_ar_navegando_botao_parar_inteiro_na_regiao_inferior() {
        setArHud(navigating(ViewMode.AR), ready)
        assertRegionsDisjointAndInside()
        val stop = rule.onNodeWithContentDescription(text(R.string.home_stop_navigation_cd))
        stop.assertIsDisplayed()
        val stopBounds = stop.getBoundsInRoot()
        assertWithin("botão parar", stopBounds, bounds(HudTags.BOTTOM), "região inferior")
        assertInsideRoot("botão parar", stopBounds)
        // Velocímetro, ETA e FAB continuam sem se cobrir.
        val speed = rule.onNodeWithText("29 km/h").getBoundsInRoot()
        assertTrue("velocímetro $speed sobre o botão parar $stopBounds", !overlaps(speed, stopBounds))
        val fab = rule.onNodeWithContentDescription(text(R.string.home_view_map_cd)).getBoundsInRoot()
        assertTrue("FAB $fab sobre o botão parar $stopBounds", !overlaps(fab, stopBounds))
    }

    @Test
    @Config(qualifiers = "w683dp-h400dp-land-hdpi")
    fun multimidia_hdpi_ar_previa_botao_iniciar_inteiro_na_regiao_inferior() {
        setArHud(preview(ViewMode.AR), ready)
        assertRegionsDisjointAndInside()
        val start = rule.onNodeWithText(text(R.string.home_start_navigation))
        start.assertIsDisplayed()
        val startBounds = start.getBoundsInRoot()
        assertWithin("botão iniciar", startBounds, bounds(HudTags.BOTTOM), "região inferior")
        assertInsideRoot("botão iniciar", startBounds)
        val fab = rule.onNodeWithContentDescription(text(R.string.home_view_map_cd)).getBoundsInRoot()
        assertTrue("FAB $fab sobre o botão iniciar $startBounds", !overlaps(fab, startBounds))
    }

    @Test
    @Config(qualifiers = "w683dp-h400dp-land-hdpi")
    fun multimidia_hdpi_mapa_navegando_botao_parar_inteiro_na_regiao_inferior() {
        setMapHud(navigating())
        assertRegionsDisjointAndInside()
        val stopBounds = rule.onNodeWithContentDescription(text(R.string.home_stop_navigation_cd))
            .getBoundsInRoot()
        assertWithin("botão parar", stopBounds, bounds(HudTags.BOTTOM), "região inferior")
        assertInsideRoot("botão parar", stopBounds)
    }

    @Test
    @Config(qualifiers = "w683dp-h400dp-land-hdpi")
    fun multimidia_hdpi_mapa_previa_botao_iniciar_inteiro_na_regiao_inferior() {
        setMapHud(preview())
        assertRegionsDisjointAndInside()
        val startBounds = rule.onNodeWithText(text(R.string.home_start_navigation)).getBoundsInRoot()
        assertWithin("botão iniciar", startBounds, bounds(HudTags.BOTTOM), "região inferior")
        assertInsideRoot("botão iniciar", startBounds)
    }

    // ------------------------------------------------------------------- esqueleto

    @Test
    @Config(qualifiers = "w360dp-h790dp-port-xxhdpi")
    fun esqueleto_retrato_regioes_nao_se_sobrepoem() {
        rule.setContent {
            MaterialTheme {
                HomeHudLayout(
                    top = { Box(Modifier.fillMaxWidth().height(72.dp)) },
                    bottom = { Box(Modifier.fillMaxWidth().height(200.dp)) },
                    rail = { Box(Modifier.testTag("fab").size(56.dp)) }
                )
            }
        }
        assertRegionsDisjointAndInside()
    }
}
