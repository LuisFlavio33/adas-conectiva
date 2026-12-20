package uk.conectiva.adasgps.feature.home

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import uk.conectiva.adasgps.core.ar.ArCameraState
import uk.conectiva.adasgps.core.ar.ArHost
import uk.conectiva.adasgps.domain.ar.CameraIntrinsics
import uk.conectiva.adasgps.domain.ar.DeviceOrientation
import uk.conectiva.adasgps.domain.ar.OrientationProvider
import uk.conectiva.adasgps.domain.ar.ViewMode
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.feature.home.internal.LocationDeniedOverlay
import uk.conectiva.adasgps.feature.home.internal.MapHost
import uk.conectiva.adasgps.feature.home.internal.NavigationPolyline
import uk.conectiva.adasgps.feature.home.internal.ar.CameraDeniedOverlay
import uk.conectiva.adasgps.feature.home.internal.ar.HorizonLine
import uk.conectiva.adasgps.feature.home.internal.ar.ManeuverArrow3D
import uk.conectiva.adasgps.feature.home.internal.ar.RotateDeviceHint
import uk.conectiva.adasgps.feature.home.internal.ar.RouteRibbon
import uk.conectiva.adasgps.feature.home.internal.fitToRoute
import uk.conectiva.adasgps.feature.home.internal.hud.ArHud
import uk.conectiva.adasgps.feature.home.internal.hud.MapHud
import uk.conectiva.adasgps.feature.home.internal.hud.HudMetrics
import uk.conectiva.adasgps.feature.home.internal.hud.computeOrnamentMargins
import uk.conectiva.adasgps.feature.home.internal.hud.computeRouteFitPadding
import uk.conectiva.adasgps.feature.home.internal.hud.toActions
import javax.inject.Inject

/** Folga entre os ornamentos do mapa (escala, logo...) e as bordas do HUD. */
private val OrnamentGap = 8.dp

/** Folga entre a rota enquadrada e as bordas livres do mapa. */
private val RouteFitGap = 24.dp

/** Deslocamento padrão do Mapbox entre o logo e o texto de atribuição. */
private val MapboxLogoWidth = 88.dp

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
    orientationProviderEntry: OrientationProviderEntry = hiltViewModel<OrientationProviderEntry>()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isDark = isSystemInDarkTheme()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val units by viewModel.unitsFlow.collectAsStateWithLifecycle(initialValue = Units.METRIC)
    val preferredCameraId by viewModel.preferredCameraIdFlow.collectAsStateWithLifecycle(initialValue = null)

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshPermissionState() }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { viewModel.refreshPermissionState() }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    // Único ponto que pede a permissão da câmera: o resultado vai para o ViewModel, que abre o AR
    // sem pedir de novo.
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.onCameraPermissionResult(granted) }

    LaunchedEffect(Unit) {
        viewModel.effects.collectLatest { eff ->
            when (eff) {
                is HomeEffect.ShowMessage -> snackbarHostState.showSnackbar(eff.message.resolve(context))
                HomeEffect.RequestPostNotifications -> {
                    if (Build.VERSION.SDK_INT >= 33) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                HomeEffect.RequestCameraPermission -> {
                    cameraLauncher.launch(Manifest.permission.CAMERA)
                }
            }
        }
    }

    val openAppSettings = {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(intent)
    }
    val startNavigation = {
        if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        viewModel.onStartNavigation()
    }
    val snackbar: @Composable () -> Unit = { SnackbarHost(snackbarHostState) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight

        when {
            !state.hasLocationPermission -> LocationDeniedOverlay(
                onRequestPermission = { locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                onOpenSystemSettings = openAppSettings
            )
            state.viewMode == ViewMode.MAP -> MapModeContent(
                state = state,
                isDark = isDark,
                isLandscape = isLandscape,
                viewModel = viewModel,
                onOpenSettings = onOpenSettings,
                onStartNavigation = startNavigation,
                snackbar = snackbar
            )
            else -> ArModeContent(
                state = state,
                isLandscape = isLandscape,
                units = units,
                preferredCameraId = preferredCameraId,
                viewModel = viewModel,
                orientationProvider = orientationProviderEntry.orientationProvider,
                onRequestCamera = { cameraLauncher.launch(Manifest.permission.CAMERA) },
                onOpenAppSettings = openAppSettings,
                onOpenSettings = onOpenSettings,
                onStartNavigation = startNavigation,
                snackbar = snackbar
            )
        }
    }
}

// --------------------------------------------------------------------------- MAPA

@Composable
private fun MapModeContent(
    state: HomeUiState,
    isDark: Boolean,
    isLandscape: Boolean,
    viewModel: HomeViewModel,
    onOpenSettings: () -> Unit,
    onStartNavigation: () -> Unit,
    snackbar: @Composable () -> Unit
) {
    val actions = remember(viewModel) { viewModel.toActions() }
    val density = LocalDensity.current
    var hud by remember { mutableStateOf(HudMetrics()) }
    val ornamentMargins = remember(hud, density) {
        computeOrnamentMargins(
            metrics = hud,
            gapPx = with(density) { OrnamentGap.roundToPx() },
            logoWidthPx = with(density) { MapboxLogoWidth.roundToPx() }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MapHost(
            cameraMode = state.cameraMode,
            onUserGesturedMap = viewModel::onUserGesturedMap,
            isDarkTheme = isDark,
            ornamentMargins = ornamentMargins,
            overlays = { map ->
                when (val s = state) {
                    is HomeUiState.RoutePreview -> {
                        NavigationPolyline(map, s.route)
                        // Enquadra de novo quando o HUD é medido ou muda (ex.: girar a tela), para a
                        // rota ficar fora dos cartões; antes da primeira medida não há o que reservar.
                        LaunchedEffect(s.route.id, hud) {
                            if (hud.isMeasured) {
                                val gap = with(density) { RouteFitGap.roundToPx() }
                                fitToRoute(map, s.route, computeRouteFitPadding(hud, gap))
                            }
                        }
                    }
                    is HomeUiState.Navigating -> NavigationPolyline(map, s.route)
                    else -> NavigationPolyline(map, null)
                }
            }
        )
        MapHud(
            state = state,
            actions = actions,
            onOpenSettings = onOpenSettings,
            onStartNavigation = onStartNavigation,
            compactCards = isLandscape,
            onMetrics = { hud = it },
            snackbar = snackbar
        )
    }
}

// ----------------------------------------------------------------------------- AR

@Composable
private fun ArModeContent(
    state: HomeUiState,
    isLandscape: Boolean,
    units: Units,
    preferredCameraId: String?,
    viewModel: HomeViewModel,
    orientationProvider: OrientationProvider,
    onRequestCamera: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenSettings: () -> Unit,
    onStartNavigation: () -> Unit,
    snackbar: @Composable () -> Unit
) {
    when {
        // AR só em paisagem.
        !isLandscape -> RotateDeviceHint(onBackToMap = viewModel::onToggleViewMode)
        !state.hasCameraPermission -> CameraDeniedOverlay(
            onRequestPermission = onRequestCamera,
            onOpenSystemSettings = onOpenAppSettings,
            onBackToMap = viewModel::onToggleViewMode
        )
        else -> ArCameraContent(
            state = state,
            units = units,
            preferredCameraId = preferredCameraId,
            viewModel = viewModel,
            orientationProvider = orientationProvider,
            onOpenSettings = onOpenSettings,
            onStartNavigation = onStartNavigation,
            snackbar = snackbar
        )
    }
}

@Composable
private fun ArCameraContent(
    state: HomeUiState,
    units: Units,
    preferredCameraId: String?,
    viewModel: HomeViewModel,
    orientationProvider: OrientationProvider,
    onOpenSettings: () -> Unit,
    onStartNavigation: () -> Unit,
    snackbar: @Composable () -> Unit
) {
    val here by viewModel.lastKnownFlow.collectAsStateWithLifecycle(initialValue = null)
    val actions = remember(viewModel) { viewModel.toActions() }

    ArHost(preferredCameraId = preferredCameraId) { cameraState, retry ->
        // Sobreposições projetadas: só com a câmera aberta (precisam dos intrínsecos).
        if (cameraState is ArCameraState.Ready) {
            ArOverlays(
                state = state,
                here = here,
                intrinsics = cameraState.intrinsics,
                orientationProvider = orientationProvider
            )
        }

        // HUD: sempre visível, com ou sem câmera (inclui parar a navegação).
        ArHud(
            state = state,
            cameraState = cameraState,
            units = units,
            speedMps = here?.speedMps,
            actions = actions,
            onRetryCamera = retry,
            onChooseCamera = onOpenSettings,
            onStartNavigation = onStartNavigation,
            snackbar = snackbar
        )
    }
}

/** Horizonte, fita da rota e seta da manobra, projetados sobre a câmera. */
@Composable
private fun BoxScope.ArOverlays(
    state: HomeUiState,
    here: Location?,
    intrinsics: CameraIntrinsics,
    orientationProvider: OrientationProvider
) {
    // O sensor de orientação só é ligado enquanto o AR está na tela.
    val deviceOrientation by orientationProvider.orientation
        .collectAsStateWithLifecycle(initialValue = DeviceOrientation.Zero)
    val headingRad = here?.bearingDegrees?.let { Math.toRadians(it.toDouble()) } ?: 0.0

    HorizonLine(deviceOrientation, intrinsics)
    if ((here?.speedMps ?: 0f) < 0.8f || here == null) return
    when (val s = state) {
        is HomeUiState.RoutePreview -> {
            RouteRibbon(s.route, here, headingRad, deviceOrientation, intrinsics)
            s.route.maneuvers.firstOrNull()?.let {
                ManeuverArrow3D(it, here, headingRad, deviceOrientation, intrinsics)
            }
        }
        is HomeUiState.Navigating -> {
            RouteRibbon(s.route, here, headingRad, deviceOrientation, intrinsics)
            (s.progress?.nextManeuver ?: s.route.maneuvers.firstOrNull())?.let {
                ManeuverArrow3D(it, here, headingRad, deviceOrientation, intrinsics)
            }
        }
        else -> Unit
    }
}

@HiltViewModel
class OrientationProviderEntry @Inject constructor(
    val orientationProvider: OrientationProvider
) : androidx.lifecycle.ViewModel()
