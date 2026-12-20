package uk.conectiva.adasgps.core.mapbox

import com.mapbox.common.MapboxOptions

object MapboxInitializer {
    fun init(accessToken: String) {
        MapboxOptions.accessToken = accessToken
    }
}
