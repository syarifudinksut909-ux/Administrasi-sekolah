package id.or.ciko.muhammadiyah.muh1bahagia.helper

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

data class QiblaReading(
    val azimuthDegrees: Float = 0f,
    val qiblaBearingDegrees: Float = 295.1f,
    val needleRotationDegrees: Float = 0f,
    val accuracyLabel: String = "Sedang",
    val isSensorAvailable: Boolean = true
)

class QiblaCompassHelper(
    context: Context,
    private val onReadingChanged: (QiblaReading) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val accelValues = FloatArray(3)
    private val magValues = FloatArray(3)
    private var hasAccel = false
    private var hasMag = false

    private var smoothedAzimuth = 0f
    private var accuracyLabel = "Baik"

    // Default Kota Cirebon coordinates -> Ka'bah (21.4225, 39.8262)
    private var currentQiblaBearing = calculateQiblaBearing(-6.716102, 108.556718)

    fun updateLocation(lat: Double, lon: Double) {
        currentQiblaBearing = calculateQiblaBearing(lat, lon)
        emitReading(smoothedAzimuth)
    }

    fun start() {
        when {
            rotationVector != null -> {
                sensorManager.registerListener(this, rotationVector, SensorManager.SENSOR_DELAY_UI)
            }
            accelerometer != null && magnetometer != null -> {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI)
            }
            else -> {
                onReadingChanged(
                    QiblaReading(
                        azimuthDegrees = 0f,
                        qiblaBearingDegrees = currentQiblaBearing,
                        needleRotationDegrees = currentQiblaBearing,
                        accuracyLabel = "Sensor Kompas Tidak Tersedia",
                        isSensorAvailable = false
                    )
                )
            }
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        var azimuthDeg: Float? = null

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                val rotMatrix = FloatArray(9)
                SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                val orient = FloatArray(3)
                SensorManager.getOrientation(rotMatrix, orient)
                azimuthDeg = Math.toDegrees(orient[0].toDouble()).toFloat()
            }
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, accelValues, 0, 3)
                hasAccel = true
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, magValues, 0, 3)
                hasMag = true
            }
        }

        if (azimuthDeg == null && hasAccel && hasMag) {
            val r = FloatArray(9)
            val i = FloatArray(9)
            if (SensorManager.getRotationMatrix(r, i, accelValues, magValues)) {
                val orient = FloatArray(3)
                SensorManager.getOrientation(r, orient)
                azimuthDeg = Math.toDegrees(orient[0].toDouble()).toFloat()
            }
        }

        if (azimuthDeg != null) {
            val normalized = (azimuthDeg + 360f) % 360f
            // Low-pass smoothing across 0/360 boundary
            var delta = normalized - smoothedAzimuth
            if (delta > 180f) delta -= 360f
            if (delta < -180f) delta += 360f
            smoothedAzimuth = (smoothedAzimuth + delta * 0.15f + 360f) % 360f
            emitReading(smoothedAzimuth)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        accuracyLabel = when (accuracy) {
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "Tinggi"
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Sedang"
            SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Rendah (Kalibrasi angka 8)"
            else -> "Perlu Kalibrasi"
        }
    }

    private fun emitReading(azimuth: Float) {
        val needle = (currentQiblaBearing - azimuth + 360f) % 360f
        onReadingChanged(
            QiblaReading(
                azimuthDegrees = azimuth,
                qiblaBearingDegrees = currentQiblaBearing,
                needleRotationDegrees = needle,
                accuracyLabel = accuracyLabel,
                isSensorAvailable = true
            )
        )
    }

    companion object {
        private const val KAABA_LAT = 21.4225
        private const val KAABA_LON = 39.8262

        fun calculateQiblaBearing(userLat: Double, userLon: Double): Float {
            val phiK = Math.toRadians(KAABA_LAT)
            val lambdaK = Math.toRadians(KAABA_LON)
            val phi = Math.toRadians(userLat)
            val lambda = Math.toRadians(userLon)
            val psi = Math.toDegrees(
                atan2(
                    sin(lambdaK - lambda),
                    cos(phi) * tan(phiK) - sin(phi) * cos(lambdaK - lambda)
                )
            )
            return ((psi + 360.0) % 360.0).toFloat()
        }
    }
}
