package ru.yandex.buggyweatherapp.repository

import android.location.Geocoder
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import ru.yandex.buggyweatherapp.WeatherApplication
import ru.yandex.buggyweatherapp.model.Location
import java.util.Locale

class LocationRepository {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(WeatherApplication.appContext)

    private var currentLocation: Location? = null

    private var locationCallback: ((Location?) -> Unit)? = null

    fun getCurrentLocation(callback: (Location?) -> Unit) {
        try {
            locationCallback = callback
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) {
                        currentLocation = Location(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                        callback(currentLocation)
                    } else {
                        requestLocationUpdates(callback)
                    }
                }
                .addOnFailureListener { e ->
                    callback(null)
                }
        } catch (e: SecurityException) {
            callback(null)
        }
    }

    private fun requestLocationUpdates(callback: (Location?) -> Unit) {
        try {
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
                .setWaitForAccurateLocation(false)
                .setMinUpdateIntervalMillis(5000)
                .build()
            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    locationResult.lastLocation?.let { location ->
                        currentLocation = Location(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                        callback(currentLocation)
                    }
                }
            }
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            callback(null)
        }
    }

    fun getCityNameFromLocation(location: Location): String? {
        try {
            val geocoder = Geocoder(WeatherApplication.appContext, Locale.getDefault())

            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            return if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                if (address.locality != null) {
                    address.locality
                } else if (address.subAdminArea != null) {
                    address.subAdminArea
                } else {
                    address.adminArea
                }
            } else {
                null
            }
        } catch (e: Exception) {
            return null
        }
    }
}