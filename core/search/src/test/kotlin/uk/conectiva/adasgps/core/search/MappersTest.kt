package uk.conectiva.adasgps.core.search

import com.mapbox.geojson.Point
import com.mapbox.search.result.SearchResult
import com.mapbox.search.result.SearchSuggestion as SdkSuggestion
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test

class MappersTest {

    @Test
    fun `SearchSuggestion maps id and name to primaryText`() {
        val sdk = mockk<SdkSuggestion>(relaxed = true)
        every { sdk.id } returns "abc-123"
        every { sdk.name } returns "Calle Mayor"
        every { sdk.descriptionText } returns "Madrid, España"
        every { sdk.fullAddress } returns null
        every { sdk.distanceMeters } returns 1234.0

        val domain = sdk.toDomain()

        assertEquals("abc-123", domain.id)
        assertEquals("Calle Mayor", domain.primaryText)
        assertEquals("Madrid, España", domain.secondaryText)
        assertEquals(1234.0, domain.distanceMeters)
    }

    @Test
    fun `SearchSuggestion falls back to fullAddress when descriptionText is null`() {
        val sdk = mockk<SdkSuggestion>(relaxed = true)
        every { sdk.id } returns "x"
        every { sdk.name } returns "Plaza"
        every { sdk.descriptionText } returns null
        every { sdk.fullAddress } returns "Plaza Mayor, Madrid"
        every { sdk.distanceMeters } returns null

        val domain = sdk.toDomain()

        assertEquals("Plaza Mayor, Madrid", domain.secondaryText)
    }

    @Test
    fun `SearchResult maps coordinate to domain Location`() {
        val sdk = mockk<SearchResult>(relaxed = true)
        every { sdk.id } returns "res-1"
        every { sdk.name } returns "Café Gijón"
        every { sdk.fullAddress } returns "Paseo de Recoletos, Madrid"
        every { sdk.coordinate } returns Point.fromLngLat(-3.6907, 40.4231)
        every { sdk.types } returns emptyList()

        val place = sdk.toDomainPlace()

        assertEquals("res-1", place.id)
        assertEquals("Café Gijón", place.name)
        assertEquals(-3.6907, place.coordinates.longitude)
        assertEquals(40.4231, place.coordinates.latitude)
        assertNotNull(place.coordinates.timestampMs)
    }
}
