package com.example.speedguard.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * GPS វាស់ល្បឿន — ប្រើ Android Location API (LocationManager) ផ្ទាល់
 * ដូច្នេះដំណើរការបានទោះគ្មាន Google Play Services ឬអ៊ីនធឺណិត។
 */
class LocationTracker(context: Context) {
    private val lm = context.getSystemService(LocationManager::class.java)

    @SuppressLint("MissingPermission") // ពិនិត្យ permission រួចហើយនៅ AppRoot
    fun updates(intervalMs: Long = 1000L): Flow<Location> = callbackFlow {
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) { trySend(location) }
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
            @Deprecated("Deprecated in API 29")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }
        lm.requestLocationUpdates(
            LocationManager.GPS_PROVIDER, intervalMs, 0f, listener, Looper.getMainLooper()
        )
        awaitClose { lm.removeUpdates(listener) }
    }
}

/** m/s → km/h */
fun Location.speedKmh(): Float = if (hasSpeed()) speed * 3.6f else 0f
