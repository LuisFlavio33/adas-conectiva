package uk.conectiva.adasgps.domain.search

data class SearchSuggestion(
    val id: String,
    val primaryText: String,
    val secondaryText: String?,
    val featureType: String?,
    val distanceMeters: Double?
)
