package uk.conectiva.adasgps

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import uk.conectiva.adasgps.core.mapbox.MapboxInitializer
import uk.conectiva.adasgps.core.navigation.NavigationNotifications

@HiltAndroidApp
class AdasGpsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        MapboxInitializer.init(BuildConfig.MAPBOX_ACCESS_TOKEN)
        NavigationNotifications.ensureChannel(this)
    }
}
