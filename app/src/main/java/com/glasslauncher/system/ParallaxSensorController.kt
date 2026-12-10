package com.glasslauncher.system

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Low-pass filtered gyroscope/rotation-vector controller.
 * Exposes Compose float states so wallpaper graphicsLayer and AGSL specular shader
 * read values exclusively during the draw phase (zero recompositions at 90Hz).
 */
@Stable
@Singleton
class ParallaxSensorController @Inject constructor(
    @ApplicationContext context: Context
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    private var baselinePitch: Float? = null
    private var baselineRoll: Float? = null

    var tiltX by mutableFloatStateOf(0f)
        private set
    var tiltY by mutableFloatStateOf(0f)
        private set

    private var isRegistered = false

    fun start() {
        if (isRegistered || rotationSensor == null) return
        baselinePitch = null
        baselineRoll = null
        sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_GAME)
        isRegistered = true
    }

    fun stop() {
        if (!isRegistered) return
        sensorManager.unregisterListener(this)
        isRegistered = false
        tiltX = 0f
        tiltY = 0f
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_GAME_ROTATION_VECTOR &&
            event.sensor.type != Sensor.TYPE_ROTATION_VECTOR
        ) return
        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
        SensorManager.getOrientation(rotationMatrix, orientationAngles)

        val pitch = orientationAngles[1]
        val roll = orientationAngles[2]

        if (baselinePitch == null || baselineRoll == null) {
            baselinePitch = pitch
            baselineRoll = roll
            return
        }

        // Gently recenter baseline so holding phone at a new angle doesn't pin parallax to an edge
        baselinePitch = baselinePitch!! + (pitch - baselinePitch!!) * 0.004f
        baselineRoll = baselineRoll!! + (roll - baselineRoll!!) * 0.004f

        val targetX = ((roll - baselineRoll!!) / 0.28f).coerceIn(-1f, 1f)
        val targetY = ((pitch - baselinePitch!!) / 0.28f).coerceIn(-1f, 1f)

        // Exponential low-pass filter for snappy, silky 90Hz 3D motion
        val alpha = 0.14f
        tiltX += (targetX - tiltX) * alpha
        tiltY += (targetY - tiltY) * alpha
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
