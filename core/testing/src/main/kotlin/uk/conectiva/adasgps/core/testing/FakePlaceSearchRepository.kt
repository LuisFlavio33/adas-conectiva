package uk.conectiva.adasgps.core.testing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.search.Place
import uk.conectiva.adasgps.domain.search.PlaceSearchRepository
import uk.conectiva.adasgps.domain.search.SearchSuggestion

class FakePlaceSearchRepository(
    var suggestionsResult: Result<List<SearchSuggestion>> = Result.success(emptyList()),
    var retrieveResult: Result<Place> = Result.failure(IllegalStateException("not configured"))
) : PlaceSearchRepository {

    val suggestCalls = mutableListOf<Pair<String, Location?>>()
    val suggestLanguages = mutableListOf<String?>()
    val retrieveCalls = mutableListOf<String>()

    override fun suggest(
        query: String,
        proximity: Location?,
        languageTag: String?
    ): Flow<List<SearchSuggestion>> = flow {
        suggestCalls.add(query to proximity)
        suggestLanguages.add(languageTag)
        emit(suggestionsResult.getOrThrow())
    }

    override suspend fun retrieve(suggestionId: String): Result<Place> {
        retrieveCalls.add(suggestionId)
        return retrieveResult
    }
}
