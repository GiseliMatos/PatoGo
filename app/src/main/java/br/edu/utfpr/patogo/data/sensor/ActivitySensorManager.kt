package br.edu.utfpr.patogo.data.sensor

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
    val gx: Float, val gy: Float, val gz: Float,
    val stepsIncrement: Int,
    val intensityScore: Float
)

class ActivitySensorManager(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    fun sensorDataFlow(): Flow<SensorReading> = callbackFlow {
        var lastStepTimestamp = 0L

        val listener = object : SensorEventListener {
            var latestAx = 0f
            var latestAy = 0f
            var latestAz = 0f
            var latestGx = 0f
            var latestGy = 0f
            var latestGz = 0f

            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return

                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        latestAx = event.values[0]
                        latestAy = event.values[1]
                        latestAz = event.values[2]

                        // Cálculo simplificado de intensidade cinética (Magnitude vetorial - gravidade)
                        val totalAcceleration = kotlin.math.sqrt(
                            (latestAx * latestAx + latestAy * latestAy + latestAz * latestAz).toDouble()
                        ).toFloat()

                        val netAcceleration = kotlin.math.abs(totalAcceleration - SensorManager.GRAVITY_EARTH)
                        val intensityScore = (netAcceleration * 10).coerceIn(0f, 100f)

                        // Detecção básica de passos baseada em pico de aceleração
                        val currentTime = System.currentTimeMillis()
                        val isStep = netAcceleration > 3.5f && (currentTime - lastStepTimestamp > 300)
                        val stepDetected = if (isStep) {
                            lastStepTimestamp = currentTime
                            1
                        } else {
                            0
                        }

                        trySend(
                            SensorReading(
                                ax = latestAx, ay = latestAy, az = latestAz,
                                gx = latestGx, gy = latestGy, gz = latestGz,
                                stepsIncrement = stepDetected,
                                intensityScore = intensityScore
                            )
                        )
                    }
                    Sensor.TYPE_GYROSCOPE -> {
                        latestGx = event.values[0]
                        latestGy = event.values[1]
                        latestGz = event.values[2]
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        accelerometer?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }
        gyroscope?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}