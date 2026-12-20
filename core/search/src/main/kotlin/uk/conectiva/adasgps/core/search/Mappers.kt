package uk.conectiva.adasgps.core.search

import com.mapbox.search.result.SearchResult
import com.mapbox.search.result.SearchSuggestion as SdkSuggestion
import uk.conectiva.adasgps.domain.location.Location
import uk.conectiva.adasgps.domain.search.Place
import uk.conectiva.adasgps.domain.search.SearchSuggestion

internal fun SdkSuggestion.toDomain(): SearchSuggestion = SearchSuggestion(
    id = id,
    primaryText = name,
    secondaryText = descriptionText ?: fullAddress,
    featureType = null,
    distanceMeters = distanceMeters
)

internal fun SearchResult.toDomainPlace(): Place {
    val point = coordinate
    return Place(
        id = id,
        name = name,
        address = fullAddress,
        coordinates = Location(
            latitude = point.latitude(),
            longitude = point.longitude(),
            altitudeMeters = null,
            accuracyMeters = null,
            speedMps = null,
            bearingDegrees = null,
            timestampMs = System.currentTimeMillis()
        ),
        featureType = types.firstOrNull()?.name
    )
}
