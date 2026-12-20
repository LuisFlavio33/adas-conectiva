package uk.conectiva.adasgps.core.mapbox

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MapStyleProviderTest {

    @Test
    fun `styleFor returns night style when dark`() {
        assertEquals(MapStyleProvider.NAVIGATION_NIGHT, MapStyleProvider.styleFor(isDark = true))
    }

    @Test
    fun `styleFor returns day style when light`() {
        assertEquals(MapStyleProvider.NAVIGATION_DAY, MapStyleProvider.styleFor(isDark = false))
    }

    @Test
    fun `style URLs are well-formed mapbox URIs`() {
        assertTrue(MapStyleProvider.NAVIGATION_DAY.startsWith("mapbox://styles/"))
        assertTrue(MapStyleProvider.NAVIGATION_NIGHT.startsWith("mapbox://styles/"))
    }
}
