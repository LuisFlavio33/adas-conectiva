package uk.conectiva.adasgps.core.ar

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import uk.conectiva.adasgps.domain.ar.DeviceOrientation
import uk.conectiva.adasgps.domain.ar.OrientationProvider
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SensorOrientationProvider @Inject constructor(
    @ApplicationContext private val context: Context
) : OrientationProvider {

    private val sensorManager: SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val rotationVectorSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    override val orientation: Flow<DeviceOrientation> = callbackFlow {
        val sensor = rotationVectorSensor
        if (sensor == null) {
            trySend(DeviceOrientation.Zero)
            awaitClose { }
            return@callbackFlow
        }

        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)
        var smoothed = DeviceOrientation.Zero
        val alpha = 0.2f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_Y,
                    SensorManager.AXIS_MINUS_X,
                    remappedMatrix
                )
                SensorManager.getOrientation(remappedMatrix, orientationAngles)
                val rawYaw = orientationAngles[0]
                val rawPitch = orientationAngles[1]
                val rawRoll = orientationAngles[2]

                val newYaw = alpha * rawYaw + (1 - alpha) * smoothed.yawRad
                val newPitch = alpha * rawPitch + (1 - alpha) * smoothed.pitchRad
                val newRoll = alpha * rawRoll + (1 - alpha) * smoothed.rollRad
                smoothed = DeviceOrientation(
                    pitchRad = newPitch,
                    rollRad = newRoll,
                    yawRad = newYaw
                )
                trySend(smoothed)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
        }

        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        awaitClose { sensorManager.unregisterListener(listener) }
    }.conflate()
}
