package uk.conectiva.adasgps.core.common

import android.app.Service

interface ServiceStarter {
    fun startForeground(serviceClass: Class<out Service>)
    fun stop(serviceClass: Class<out Service>)
}
