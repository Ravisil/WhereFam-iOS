package com.wherefam.android

import android.content.Context
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class LocationManager(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onLocationUpdate: (Double, Double) -> Unit
) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            for (location in locationResult.locations) {
                onLocationUpdate(location.latitude, location.longitude)
            }
        }
    }

    fun startUpdatingLocation() {
        try {
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
                .setMinUpdateIntervalMillis(2000)
                .build()

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
            Log.d("LocationManager", "Location updates started")
        } catch (e: SecurityException) {
            Log.e("LocationManager", "Permission not granted: " + e.message)
        } catch (e: Exception) {
            Log.e("LocationManager", "Error starting location updates", e)
        }
    }

    fun stopUpdatingLocation() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}
