package uk.conectiva.adasgps.core.navigation

import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import uk.conectiva.adasgps.domain.navigation.NavigationEngine
import javax.inject.Inject

@AndroidEntryPoint
class NavigationForegroundService : Service() {

    @Inject lateinit var engine: NavigationEngine

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        NavigationNotifications.ensureChannel(this)
        startForeground(
            NavigationNotifications.NOTIF_ID,
            NavigationNotifications.build(
                context = this,
                title = getString(R.string.nav_notification_title),
                body = getString(R.string.nav_notification_body),
                subText = null,
                contentIntent = null
            )
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        engine.tripProgress
            .onEach { progress ->
                val nm = getSystemService(NotificationManager::class.java) ?: return@onEach
                val body = progress.nextManeuver?.instructionText
                    ?: getString(R.string.nav_notification_body)
                val sub = "${NavigationNotifications.formatEta(progress.etaEpochMs)} · " +
                        "${(progress.durationRemainingSeconds / 60).toInt()} min"
                nm.notify(
                    NavigationNotifications.NOTIF_ID,
                    NavigationNotifications.build(
                        context = this,
                        title = getString(R.string.nav_notification_title),
                        body = body,
                        subText = sub,
                        contentIntent = null
                    )
                )
            }
            .launchIn(scope)
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
