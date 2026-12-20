package uk.conectiva.adasgps.domain.preferences.usecase

import kotlinx.coroutines.flow.Flow
import uk.conectiva.adasgps.domain.preferences.UserPreferences
import uk.conectiva.adasgps.domain.preferences.UserPreferencesRepository
import javax.inject.Inject

class ObserveUserPreferencesUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> = repository.preferences
}
