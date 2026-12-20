package id.or.ciko.muhammadiyah.muh1bahagia.helper

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Build
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class LocationCheckResult(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val distanceMeters: Double = Double.MAX_VALUE,
    val isInsideRadius: Boolean = false,
    val isMockLocation: Boolean = false,
    val errorMessage: String? = null
)

class LocationHelper(context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context.applicationContext)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? {
        return suspendCancellableCoroutine { cont ->
            val tokenSource = CancellationTokenSource()
            cont.invokeOnCancellation { tokenSource.cancel() }

            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        cont.resume(loc)
                    } else {
                        fusedClient.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    fusedClient.lastLocation
                        .addOnSuccessListener { last -> cont.resume(last) }
                        .addOnFailureListener { cont.resume(null) }
                }
        }
    }

    @Suppress("DEPRECATION")
    fun isMockLocation(location: Location): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            location.isMock
        } else {
            location.isFromMockProvider
        }
    }

    fun calculateDistanceMeters(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val earthRadius = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }

    fun checkAgainstSchool(
        location: Location,
        schoolLat: Double,
        schoolLon: Double,
        radiusMeters: Double
    ): LocationCheckResult {
        val mock = isMockLocation(location)
        val distance = calculateDistanceMeters(
            location.latitude,
            location.longitude,
            schoolLat,
            schoolLon
        )
        return LocationCheckResult(
            latitude = location.latitude,
            longitude = location.longitude,
            distanceMeters = distance,
            isInsideRadius = !mock && distance <= radiusMeters,
            isMockLocation = mock,
            errorMessage = if (mock) "Fake GPS terdeteksi! Nonaktifkan aplikasi lokasi palsu untuk absen." else null
        )
    }
}
