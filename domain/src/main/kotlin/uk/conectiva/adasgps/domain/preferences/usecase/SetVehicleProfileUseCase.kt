package uk.conectiva.adasgps.domain.preferences.usecase

import uk.conectiva.adasgps.domain.preferences.UserPreferencesRepository
import uk.conectiva.adasgps.domain.preferences.VehicleProfile
import javax.inject.Inject

class SetVehicleProfileUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(profile: VehicleProfile) = repository.setVehicleProfile(profile)
}
