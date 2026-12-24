package com.patbaumgartner.android.diceroller.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.patbaumgartner.android.diceroller.domain.algorithm.ShakeAlgorithm

/**
 * Thin wrapper around [ShakeAlgorithm] that adapts sensor events to the pure algorithm.
 * Shake detection is opt-in (default off) and guarded by a 500ms cooldown.
 */
class ShakeDetector(
    context: Context,
    private val onShake: () -> Unit,
) : SensorEventListener {

    private val sensorManager: SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val algorithm = ShakeAlgorithm()

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        algorithm.reset()
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val timestampMs = event.timestamp / 1_000_000
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        if (algorithm.update(timestampMs, x, y, z)) {
            onShake()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
}