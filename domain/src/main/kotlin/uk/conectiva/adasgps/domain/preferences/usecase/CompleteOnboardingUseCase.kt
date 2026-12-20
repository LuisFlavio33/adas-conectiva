package uk.conectiva.adasgps.domain.preferences.usecase

import uk.conectiva.adasgps.domain.preferences.UserPreferencesRepository
import javax.inject.Inject

class CompleteOnboardingUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke() = repository.setOnboardingCompleted(true)
}
