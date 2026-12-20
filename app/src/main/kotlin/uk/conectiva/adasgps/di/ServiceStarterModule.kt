package uk.conectiva.adasgps.di

import android.app.Service
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import uk.conectiva.adasgps.core.common.ServiceStarter
import javax.inject.Singleton

class AndroidServiceStarter(
    private val context: Context
) : ServiceStarter {
    override fun startForeground(serviceClass: Class<out Service>) {
        val intent = Intent(context, serviceClass)
        ContextCompat.startForegroundService(context, intent)
    }

    override fun stop(serviceClass: Class<out Service>) {
        context.stopService(Intent(context, serviceClass))
    }
}

@Module
@InstallIn(SingletonComponent::class)
object ServiceStarterModule {
    @Provides
    @Singleton
    fun provideServiceStarter(@ApplicationContext context: Context): ServiceStarter =
        AndroidServiceStarter(context)
}
