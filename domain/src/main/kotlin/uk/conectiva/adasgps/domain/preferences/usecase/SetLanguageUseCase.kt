package uk.conectiva.adasgps.domain.preferences.usecase

import uk.conectiva.adasgps.domain.preferences.Language
import uk.conectiva.adasgps.domain.preferences.UserPreferencesRepository
import javax.inject.Inject

class SetLanguageUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(language: Language) = repository.setLanguage(language)
}
