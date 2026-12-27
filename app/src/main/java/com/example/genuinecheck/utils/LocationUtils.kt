package com.example.genuinecheck.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

data class ScanLocationData(
    val locationName: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)

object LocationUtils {
    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): ScanLocationData {
        if (!hasLocationPermission(context)) {
            return ScanLocationData(locationName = "Location Not Recorded")
        }

        return suspendCancellableCoroutine { continuation ->
            try {
                val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                fusedClient.lastLocation.addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        val name = getCityStateName(context, location.latitude, location.longitude)
                        if (continuation.isActive) {
                            continuation.resume(
                                ScanLocationData(
                                    locationName = name,
                                    latitude = location.latitude,
                                    longitude = location.longitude
                                )
                            )
                        }
                    } else {
                        if (continuation.isActive) {
                            continuation.resume(ScanLocationData(locationName = "Location Unavailable"))
                        }
                    }
                }.addOnFailureListener {
                    if (continuation.isActive) {
                        continuation.resume(ScanLocationData(locationName = "Location Unavailable"))
                    }
                }
            } catch (_: Exception) {
                if (continuation.isActive) {
                    continuation.resume(ScanLocationData(locationName = "Location Not Recorded"))
                }
            }
        }
    }

    private fun getCityStateName(context: Context, lat: Double, lng: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: ""
                val state = addr.adminArea ?: ""
                if (city.isNotEmpty() && state.isNotEmpty()) {
                    "$city, $state"
                } else if (city.isNotEmpty()) {
                    city
                } else if (state.isNotEmpty()) {
                    state
                } else {
                    "Lat: %.2f, Lng: %.2f".format(lat, lng)
                }
            } else {
                "Lat: %.2f, Lng: %.2f".format(lat, lng)
            }
        } catch (_: Exception) {
            "Lat: %.2f, Lng: %.2f".format(lat, lng)
        }
    }
}
