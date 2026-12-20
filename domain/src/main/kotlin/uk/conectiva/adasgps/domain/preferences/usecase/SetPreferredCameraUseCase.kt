package uk.conectiva.adasgps.domain.preferences.usecase

import uk.conectiva.adasgps.domain.preferences.UserPreferencesRepository
import javax.inject.Inject

class SetPreferredCameraUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    /** [id] null volta ao modo automático. */
    suspend operator fun invoke(id: String?) = repository.setPreferredCameraId(id)
}
