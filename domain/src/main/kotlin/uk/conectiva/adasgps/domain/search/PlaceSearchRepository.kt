package uk.conectiva.adasgps.domain.search

import kotlinx.coroutines.flow.Flow
import uk.conectiva.adasgps.domain.location.Location

interface PlaceSearchRepository {
    /** [languageTag]: idioma desejado para os resultados (ex.: "pt"); null deixa o padrão do serviço. */
    fun suggest(query: String, proximity: Location?, languageTag: String? = null): Flow<List<SearchSuggestion>>
    suspend fun retrieve(suggestionId: String): Result<Place>
}
