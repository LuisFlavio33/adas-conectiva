package uk.conectiva.adasgps.core.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.preferences.UserPreferences
import uk.conectiva.adasgps.domain.preferences.VehicleProfile

internal object PreferencesKeys {
    val LANGUAGE = stringPreferencesKey("language")
    val UNITS = stringPreferencesKey("units")
    val VEHICLE_PROFILE = stringPreferencesKey("vehicle_profile")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val PREFERRED_CAMERA_ID = stringPreferencesKey("preferred_camera_id")
}

internal fun Preferences.toDomainModel(): UserPreferences = UserPreferences(
    language = Language.fromTag(this[PreferencesKeys.LANGUAGE]),
    units = unitsFromString(this[PreferencesKeys.UNITS]),
    vehicleProfile = vehicleProfileFromString(this[PreferencesKeys.VEHICLE_PROFILE]),
    onboardingCompleted = this[PreferencesKeys.ONBOARDING_COMPLETED] ?: false,
    preferredCameraId = this[PreferencesKeys.PREFERRED_CAMERA_ID]?.takeIf { it.isNotBlank() }
)

private fun unitsFromString(s: String?): Units = when (s) {
    "imperial" -> Units.IMPERIAL
    else -> Units.METRIC
}

internal fun Units.toStringValue(): String = when (this) {
    Units.METRIC -> "metric"
    Units.IMPERIAL -> "imperial"
}

private fun vehicleProfileFromString(s: String?): VehicleProfile = when (s) {
    "motorcycle" -> VehicleProfile.MOTORCYCLE
    "truck" -> VehicleProfile.TRUCK
    "bicycle" -> VehicleProfile.BICYCLE
    else -> VehicleProfile.CAR
}

internal fun VehicleProfile.toStringValue(): String = when (this) {
    VehicleProfile.CAR -> "car"
    VehicleProfile.MOTORCYCLE -> "motorcycle"
    VehicleProfile.TRUCK -> "truck"
    VehicleProfile.BICYCLE -> "bicycle"
}
