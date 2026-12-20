package uk.conectiva.adasgps.core.search

import com.mapbox.geojson.Point
import com.mapbox.search.ApiType
import com.mapbox.search.ResponseInfo
import com.mapbox.search.SearchEngine
import com.mapbox.search.SearchEngineSettings
import com.mapbox.search.SearchOptions
import com.mapbox.search.SearchSelectionCallback
import com.mapbox.search.SearchSuggestionsCallback
import com.mapbox.search.common.IsoLanguageCode
import com.mapbox.search.result.SearchResult
import com.mapbox.search.result.SearchSuggestion as SdkSuggestion
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.preferences.isoLanguageCode
import uk.conectiva.adasgps.domain.search.Place
import uk.conectiva.adasgps.domain.search.PlaceSearchRepository
import uk.conectiva.adasgps.domain.search.SearchSuggestion
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class MapboxPlaceSearchRepository @Inject constructor() : PlaceSearchRepository {

    private val engine: SearchEngine by lazy {
        SearchEngine.createSearchEngineWithBuiltInDataProviders(
            apiType = ApiType.SEARCH_BOX,
            settings = SearchEngineSettings()
        )
    }

    private val suggestionCache = ConcurrentHashMap<String, SdkSuggestion>()

    override fun suggest(
        query: String,
        proximity: Location?,
        languageTag: String?
    ): Flow<List<SearchSuggestion>> =
        callbackFlow {
            if (query.isBlank()) {
                trySend(emptyList())
                awaitClose { }
                return@callbackFlow
            }
            val options = SearchOptions(
                proximity = proximity?.let { Point.fromLngLat(it.longitude, it.latitude) },
                languages = languageTag
                    ?.let { listOf(IsoLanguageCode(isoLanguageCode(it))) }
                    ?: emptyList(),
                limit = 10
            )
            val callback = object : SearchSuggestionsCallback {
                override fun onSuggestions(
                    suggestions: List<SdkSuggestion>,
                    responseInfo: ResponseInfo
                ) {
                    suggestions.forEach { suggestionCache[it.id] = it }
                    val deduped = suggestions
                        .map { it.toDomain() }
                        .distinctBy { it.id }
                    trySend(deduped)
                }

                override fun onError(e: Exception) {
                    close(e)
                }
            }
            val task = engine.search(query, options, callback)
            awaitClose { task.cancel() }
        }

    override suspend fun retrieve(suggestionId: String): Result<Place> {
        val sdkSuggestion = suggestionCache[suggestionId]
            ?: return Result.failure(
                IllegalStateException("Suggestion $suggestionId not in cache; call suggest() first")
            )
        return suspendCancellableCoroutine { cont ->
            val callback = object : SearchSelectionCallback {
                override fun onResult(
                    suggestion: SdkSuggestion,
                    result: SearchResult,
                    responseInfo: ResponseInfo
                ) {
                    if (cont.isActive) cont.resume(Result.success(result.toDomainPlace()))
                }

                override fun onResults(
                    suggestion: SdkSuggestion,
                    results: List<SearchResult>,
                    responseInfo: ResponseInfo
                ) {
                    val first = results.firstOrNull()
                    if (cont.isActive) {
                        cont.resume(
                            if (first != null) Result.success(first.toDomainPlace())
                            else Result.failure(IllegalStateException("Empty category results"))
                        )
                    }
                }

                override fun onSuggestions(
                    suggestions: List<SdkSuggestion>,
                    responseInfo: ResponseInfo
                ) {
                    if (cont.isActive) cont.resume(
                        Result.failure(IllegalStateException("Selected suggestion is itself a query; not supported in MVP"))
                    )
                }

                override fun onError(e: Exception) {
                    if (cont.isActive) cont.resume(Result.failure(e))
                }
            }
            val task = engine.select(sdkSuggestion, callback)
            cont.invokeOnCancellation { task.cancel() }
        }
    }
}
