package uk.conectiva.adasgps.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.conectiva.adasgps.core.designsystem.component.DangerActionRow
import uk.conectiva.adasgps.core.designsystem.component.InfoRow
import uk.conectiva.adasgps.core.designsystem.component.PreferenceRow
import uk.conectiva.adasgps.core.designsystem.component.PreferenceSection
import uk.conectiva.adasgps.feature.settings.internal.CameraDialog
import uk.conectiva.adasgps.feature.settings.internal.LanguageDialog
import uk.conectiva.adasgps.feature.settings.internal.preferredCameraValue
import uk.conectiva.adasgps.feature.settings.internal.UnitsDialog
import uk.conectiva.adasgps.feature.settings.internal.VehicleDialog
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.core.designsystem.component.label
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onResetOnboarding: () -> Unit,
    isDebugBuild: Boolean,
    versionName: String,
    buildLabel: String,
    applicationId: String,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val cameras by viewModel.cameras.collectAsStateWithLifecycle()
    val cameraRestartNeeded by viewModel.cameraRestartNeeded.collectAsStateWithLifecycle()

    var openLanguage by remember { mutableStateOf(false) }
    var openUnits by remember { mutableStateOf(false) }
    var openVehicle by remember { mutableStateOf(false) }
    var openCamera by remember { mutableStateOf(false) }

    // Camera USB pode ser plugada com o app aberto; a lista do CameraX nao muda ate reiniciar o app,
    // entao a consulta tambem compara com o sistema para avisar que e preciso reiniciar.
    LaunchedEffect(Unit) { viewModel.refreshCameras() }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.settings_back_cd))
                    }
                }
            )
        }
    ) { padding ->
        when (val s = state) {
            SettingsUiState.Loading -> {
                Text(stringResource(R.string.settings_loading), modifier = Modifier.padding(padding))
            }
            is SettingsUiState.Loaded -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    PreferenceSection(title = stringResource(R.string.settings_section_preferences)) {
                        PreferenceRow(
                            title = stringResource(R.string.settings_row_language),
                            value = s.preferences.language.label(),
                            onClick = { openLanguage = true }
                        )
                        PreferenceRow(
                            title = stringResource(R.string.settings_row_units),
                            value = s.preferences.units.label(),
                            onClick = { openUnits = true }
                        )
                        PreferenceRow(
                            title = stringResource(R.string.settings_row_vehicle),
                            value = s.preferences.vehicleProfile.label(),
                            onClick = { openVehicle = true }
                        )
                        PreferenceRow(
                            title = stringResource(R.string.settings_row_camera),
                            value = preferredCameraValue(s.preferences.preferredCameraId, cameras),
                            onClick = {
                                viewModel.refreshCameras()
                                openCamera = true
                            }
                        )
                    }
                    PreferenceSection(title = stringResource(R.string.settings_section_about)) {
                        InfoRow(stringResource(R.string.settings_about_version), versionName)
                        InfoRow(stringResource(R.string.settings_about_build), buildLabel)
                        InfoRow(stringResource(R.string.settings_about_package), applicationId)
                    }
                    if (isDebugBuild) {
                        PreferenceSection(title = stringResource(R.string.settings_section_dev)) {
                            DangerActionRow(
                                title = stringResource(R.string.settings_reset_onboarding),
                                description = stringResource(R.string.settings_reset_onboarding_description),
                                onConfirm = {
                                    viewModel.onResetOnboarding(onResetOnboarding)
                                }
                            )
                        }
                    }
                }

                if (openLanguage) {
                    LanguageDialog(
                        current = s.preferences.language,
                        onConfirm = {
                            viewModel.onLanguageSelected(it)
                            openLanguage = false
                        },
                        onDismiss = { openLanguage = false }
                    )
                }
                if (openUnits) {
                    UnitsDialog(
                        current = s.preferences.units,
                        onConfirm = {
                            viewModel.onUnitsSelected(it)
                            openUnits = false
                        },
                        onDismiss = { openUnits = false }
                    )
                }
                if (openCamera) {
                    CameraDialog(
                        current = s.preferences.preferredCameraId,
                        cameras = cameras,
                        restartNeeded = cameraRestartNeeded,
                        onConfirm = {
                            viewModel.onCameraSelected(it)
                            openCamera = false
                        },
                        onDismiss = { openCamera = false }
                    )
                }
                if (openVehicle) {
                    VehicleDialog(
                        current = s.preferences.vehicleProfile,
                        onConfirm = {
                            viewModel.onVehicleProfileSelected(it)
                            openVehicle = false
                        },
                        onDismiss = { openVehicle = false }
                    )
                }
            }
        }
    }
}
