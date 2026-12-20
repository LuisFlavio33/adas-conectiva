package uk.conectiva.adasgps.feature.home.internal.hud

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.core.ar.ArCameraState
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.feature.home.HomeUiState
import uk.conectiva.adasgps.feature.home.HomeViewModel
import uk.conectiva.adasgps.feature.home.R
import uk.conectiva.adasgps.feature.home.internal.BottomEtaCard
import uk.conectiva.adasgps.feature.home.internal.ManeuverBanner
import uk.conectiva.adasgps.feature.home.internal.MapControlsOverlay
import uk.conectiva.adasgps.feature.home.internal.RoutePreviewCard
import uk.conectiva.adasgps.feature.home.internal.SearchBarOverlay
import uk.conectiva.adasgps.feature.home.internal.SearchResultsList
import uk.conectiva.adasgps.feature.home.internal.ar.CameraErrorPanel
import uk.conectiva.adasgps.feature.home.internal.ar.SpeedometerOverlay
import uk.conectiva.adasgps.feature.home.internal.ar.ViewModeToggleFab
import uk.conectiva.adasgps.feature.home.resolve

/** Ações da tela inicial usadas pelo HUD (o ViewModel as fornece; os testes usam lambdas). */
internal class HomeActions(
    val onSearchFocused: () -> Unit = {},
    val onQueryChanged: (String) -> Unit = {},
    val onCancelSearch: () -> Unit = {},
    val onSuggestionSelected: (String) -> Unit = {},
    val onCancelPreview: () -> Unit = {},
    val onStopNavigation: () -> Unit = {},
    val onToggleViewMode: () -> Unit = {},
    val onRecenter: () -> Unit = {},
    val onToggle2D3D: () -> Unit = {}
)

internal fun HomeViewModel.toActions() = HomeActions(
    onSearchFocused = ::onSearchFocused,
    onQueryChanged = ::onQueryChanged,
    onCancelSearch = ::onCancelSearch,
    onSuggestionSelected = ::onSuggestionSelected,
    onCancelPreview = ::onCancelPreview,
    onStopNavigation = ::onStopNavigation,
    onToggleViewMode = ::onToggleViewMode,
    onRecenter = ::onRecenter,
    onToggle2D3D = ::onToggle2D3D
)

/** HUD do modo mapa: busca/banner em cima, cartões embaixo e botões flutuantes na coluna lateral. */
@Composable
internal fun MapHud(
    state: HomeUiState,
    actions: HomeActions,
    onOpenSettings: () -> Unit,
    onStartNavigation: () -> Unit,
    compactCards: Boolean,
    modifier: Modifier = Modifier,
    onMetrics: (HudMetrics) -> Unit = {},
    snackbar: @Composable () -> Unit = {}
) {
    HomeHudLayout(
        modifier = modifier,
        onMetrics = onMetrics,
        top = { MapTopContent(state, actions, onOpenSettings) },
        bottom = { MapBottomContent(state, actions, onStartNavigation, compactCards) },
        rail = {
            if (state is HomeUiState.Idle) {
                MapControlsOverlay(
                    cameraMode = state.cameraMode,
                    onRecenter = actions.onRecenter,
                    onToggle2D3D = actions.onToggle2D3D
                )
            }
            if (state !is HomeUiState.Searching) {
                ViewModeToggleFab(viewMode = state.viewMode, onToggle = actions.onToggleViewMode)
            }
        },
        snackbar = snackbar
    )
}

@Composable
private fun MapTopContent(
    state: HomeUiState,
    actions: HomeActions,
    onOpenSettings: () -> Unit
) {
    when (val s = state) {
        is HomeUiState.Idle -> SearchBarOverlay(
            query = "", expanded = false,
            placeholder = stringResource(R.string.home_search_placeholder),
            onQueryChange = {}, onFocus = actions.onSearchFocused, onClear = {}, onBack = {},
            trailingContent = {
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = stringResource(R.string.home_settings_cd)
                    )
                }
            }
        )
        is HomeUiState.Searching -> Column {
            SearchBarOverlay(
                query = s.query, expanded = true,
                placeholder = stringResource(R.string.home_search_placeholder),
                onQueryChange = actions.onQueryChanged,
                onFocus = {}, onClear = { actions.onQueryChanged("") },
                onBack = actions.onCancelSearch
            )
            SearchResultsList(
                suggestions = s.suggestions, isLoading = s.isLoading,
                error = s.error?.resolve(LocalContext.current),
                onSelect = { actions.onSuggestionSelected(it.id) }
            )
        }
        is HomeUiState.RoutePreview -> SearchBarOverlay(
            query = s.destination.name, expanded = false,
            placeholder = stringResource(R.string.home_destination_placeholder),
            onQueryChange = {}, onFocus = actions.onSearchFocused, onClear = {}, onBack = {}
        )
        is HomeUiState.Navigating -> ManeuverBanner(
            maneuver = s.progress?.nextManeuver ?: s.route.maneuvers.firstOrNull(),
            distanceToManeuverMeters = s.progress?.distanceRemainingMeters,
            isRecalculating = s.isOffRoute
        )
    }
}

@Composable
private fun MapBottomContent(
    state: HomeUiState,
    actions: HomeActions,
    onStartNavigation: () -> Unit,
    compactCards: Boolean
) {
    when (val s = state) {
        is HomeUiState.RoutePreview -> RoutePreviewCard(
            destination = s.destination, route = s.route,
            onStart = onStartNavigation,
            onCancel = actions.onCancelPreview,
            compact = compactCards
        )
        is HomeUiState.Navigating -> BottomEtaCard(
            progress = s.progress,
            onStop = actions.onStopNavigation
        )
        else -> Unit
    }
}

/**
 * HUD do modo AR (sempre em paisagem). É composto em qualquer estado da câmera, para que parar a
 * navegação nunca dependa de a câmera ter aberto; o aviso de erro ocupa a região do meio.
 */
@Composable
internal fun ArHud(
    state: HomeUiState,
    cameraState: ArCameraState,
    units: Units,
    speedMps: Float?,
    actions: HomeActions,
    onRetryCamera: () -> Unit,
    onChooseCamera: () -> Unit,
    onStartNavigation: () -> Unit,
    modifier: Modifier = Modifier,
    snackbar: @Composable () -> Unit = {}
) {
    HomeHudLayout(
        modifier = modifier,
        top = {
            if (state is HomeUiState.Navigating) {
                ManeuverBanner(
                    maneuver = state.progress?.nextManeuver ?: state.route.maneuvers.firstOrNull(),
                    distanceToManeuverMeters = state.progress?.distanceRemainingMeters,
                    isRecalculating = state.isOffRoute
                )
            }
        },
        middle = {
            if (cameraState is ArCameraState.Failed) {
                CameraErrorPanel(
                    error = cameraState.error,
                    detail = cameraState.detail,
                    onRetry = onRetryCamera,
                    onChooseCamera = onChooseCamera,
                    onBackToMap = actions.onToggleViewMode,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        },
        bottom = {
            Column {
                SpeedometerOverlay(speedMps = speedMps, units = units)
                when (state) {
                    is HomeUiState.Navigating -> BottomEtaCard(
                        progress = state.progress,
                        onStop = actions.onStopNavigation
                    )
                    is HomeUiState.RoutePreview -> RoutePreviewCard(
                        destination = state.destination, route = state.route,
                        onStart = onStartNavigation,
                        onCancel = actions.onCancelPreview,
                        compact = true
                    )
                    else -> Unit
                }
            }
        },
        rail = {
            ViewModeToggleFab(viewMode = state.viewMode, onToggle = actions.onToggleViewMode)
        },
        snackbar = snackbar
    )
}
