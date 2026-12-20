package uk.conectiva.adasgps.domain.preferences.usecase

import uk.conectiva.adasgps.domain.preferences.Units
import uk.conectiva.adasgps.domain.preferences.UserPreferencesRepository
import javax.inject.Inject

class SetUnitsUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(units: Units) = repository.setUnits(units)
}
