package uk.conectiva.adasgps.domain.search

import uk.conectiva.adasgps.domain.location.Location

data class Place(
    val id: String,
    val name: String,
    val address: String?,
    val coordinates: Location,
    val featureType: String?
)
