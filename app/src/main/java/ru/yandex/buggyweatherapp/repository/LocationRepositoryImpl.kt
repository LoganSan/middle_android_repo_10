package ru.yandex.buggyweatherapp.repository

import android.Manifest
import android.location.Geocoder
import android.util.Log
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.yandex.buggyweatherapp.model.Location
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class LocationRepositoryImpl @Inject constructor(
    private val locationProvider: FusedLocationProviderClient,
    private val geocoder: Geocoder
): LocationRepository {
    @RequiresPermission(allOf = [
        Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    override suspend fun getCurrentLocation(): Location? = withContext(Dispatchers.IO) {
        try {
            locationProvider.run {
                requestLastLocation() ?: requestCurrentLocation(Priority.PRIORITY_LOW_POWER)
            }
                ?.let { location ->
                    Location(
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                }
        } catch (e: Exception) {
            Log.e(TAG, "Exception: ${e.localizedMessage}", e)
            null
        }
    }

    override suspend fun getCityNameFromLocation(
        location: Location
    ): String? = withContext(Dispatchers.IO) {
        try {
            return@withContext geocoder.getFromLocation(
                location.latitude,
                location.longitude,
                MAX_GEOCODER_RESULTS
            ).orEmpty().firstOrNull()?.run { locality ?: subAdminArea ?: adminArea }
        } catch (e: Exception) {
            Log.e(TAG, "Exception: ${e.localizedMessage}", e)
            return@withContext null
        }
    }

    @RequiresPermission(
        allOf = [
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ]
    )
    suspend fun FusedLocationProviderClient.requestLastLocation(): Location? =
        suspendCoroutine { continuation ->
            lastLocation
                .addOnSuccessListener { location ->
                    continuation.resume(Location(
                        latitude = location.latitude,
                        longitude = location.longitude
                    ))
                }
                .addOnFailureListener(continuation::resumeWithException)
        }

    @RequiresPermission(
        allOf = [
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ]
    )
    suspend fun FusedLocationProviderClient.requestCurrentLocation(priority: Int): Location? =
        suspendCoroutine { continuation ->
            getCurrentLocation(priority, null)
                .addOnSuccessListener { location ->
                    continuation.resume(Location(
                        latitude = location.latitude,
                        longitude = location.longitude
                    ))
                }
                .addOnFailureListener(continuation::resumeWithException)
        }

    companion object {
        private const val TAG = "LocationRepositoryImpl"
        private const val MAX_GEOCODER_RESULTS = 1
    }
}