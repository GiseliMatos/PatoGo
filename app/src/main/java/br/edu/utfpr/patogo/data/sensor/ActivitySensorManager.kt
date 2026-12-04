package br.edu.utfpr.patogo.data.sensor

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class SensorReading(
    val ax: Float, val ay: Float, val az: Float,
    val stepsIncrement: Int,
    val intensityScore: Float
)
class ActivitySensorManager(private val context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val stepDetector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)

    private fun canUseStepDetector() = stepDetector != null &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) ==
                    PackageManager.PERMISSION_GRANTED)

    fun sensorDataFlow(): Flow<SensorReading> = callbackFlow {
        val useHardware = canUseStepDetector()
        var latest = SensorReading(0f, 0f, 0f, 0, 0f)

        var filtered = 0f
        var armed = true
        var lastStepNanos = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                val (x, y, z) = event.values.let {
                    Triple(it[0], it.getOrElse(1) { 0f }, it.getOrElse(2) { 0f })
                }

                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        val net = kotlin.math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH
                        var step = 0

                        if (!useHardware) {
                            filtered += 0.4f * (net - filtered)
                            if (armed && filtered > 1.8f &&
                                event.timestamp - lastStepNanos > 300_000_000L
                            ) {
                                step = 1
                                armed = false
                                lastStepNanos = event.timestamp
                            } else if (filtered < 0.5f) {
                                armed = true
                            }
                        }

                        latest = latest.copy(
                            ax = x, ay = y, az = z,
                            intensityScore = (kotlin.math.abs(net) * 10).coerceIn(0f, 100f)
                        )
                        trySend(latest.copy(stepsIncrement = step))
                    }
                    Sensor.TYPE_STEP_DETECTOR -> trySend(latest.copy(stepsIncrement = 1))
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
        if (useHardware) {
            sensorManager.registerListener(listener, stepDetector, SensorManager.SENSOR_DELAY_NORMAL)
        }

        awaitClose { sensorManager.unregisterListener(listener) }
    }
}
