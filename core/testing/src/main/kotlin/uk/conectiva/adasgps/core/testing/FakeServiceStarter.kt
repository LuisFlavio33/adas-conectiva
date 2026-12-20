package uk.conectiva.adasgps.core.testing

import android.app.Service
import uk.conectiva.adasgps.core.common.ServiceStarter

class FakeServiceStarter : ServiceStarter {
    var startedClass: Class<out Service>? = null
    var stoppedClass: Class<out Service>? = null

    override fun startForeground(serviceClass: Class<out Service>) {
        startedClass = serviceClass
    }

    override fun stop(serviceClass: Class<out Service>) {
        stoppedClass = serviceClass
    }
}
