package uk.conectiva.adasgps.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import uk.conectiva.adasgps.core.designsystem.R
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.preferences.VehicleProfile

/** Rótulos compartilhados das preferências (onboarding e ajustes), vindos dos recursos de string. */

@StringRes
fun Language.labelRes(): Int = when (this) {
    Language.SYSTEM -> R.string.ds_language_system
    Language.SPANISH -> R.string.ds_language_spanish
    Language.ENGLISH -> R.string.ds_language_english
    Language.PORTUGUESE -> R.string.ds_language_portuguese
}

@StringRes
fun Units.labelRes(): Int = when (this) {
    Units.METRIC -> R.string.ds_units_metric
    Units.IMPERIAL -> R.string.ds_units_imperial
}

@StringRes
fun VehicleProfile.labelRes(): Int = when (this) {
    VehicleProfile.CAR -> R.string.ds_vehicle_car
    VehicleProfile.MOTORCYCLE -> R.string.ds_vehicle_motorcycle
    VehicleProfile.TRUCK -> R.string.ds_vehicle_truck
    VehicleProfile.BICYCLE -> R.string.ds_vehicle_bicycle
}

@Composable
fun Language.label(): String = stringResource(labelRes())

@Composable
fun Units.label(): String = stringResource(labelRes())

@Composable
fun VehicleProfile.label(): String = stringResource(labelRes())
