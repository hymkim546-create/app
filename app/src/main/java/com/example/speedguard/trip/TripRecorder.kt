package com.example.speedguard.trip

import android.location.Location
import com.example.speedguard.data.TripEntity
import org.osmdroid.util.GeoPoint

/** ប្រមូលទិន្នន័យក្នុងពេលធ្វើដំណើរ រួចបម្លែងជា TripEntity ពេលបញ្ចប់ */
class TripRecorder(private val startTime: Long = System.currentTimeMillis()) {
    val points = mutableListOf<GeoPoint>()
    private var last: Location? = null
    private var distance = 0f
    private var maxSpeed = 0f
    private var speedSum = 0f
    private var speedSamples = 0
    private var overSpeedCount = 0
    private var wasOver = false

    fun add(loc: Location, speedKmh: Float, isOver: Boolean) {
        // រំលងចំណុចដែល GPS មិនច្បាស់ (ខុសលើស 30m)
        if (loc.hasAccuracy() && loc.accuracy > 30f) return
        last?.let { distance += it.distanceTo(loc) }
        last = loc
        points += GeoPoint(loc.latitude, loc.longitude)
        maxSpeed = maxOf(maxSpeed, speedKmh)
        speedSum += speedKmh; speedSamples++
        if (isOver && !wasOver) overSpeedCount++ // រាប់តែពេលចាប់ផ្តើមលើស
        wasOver = isOver
    }

    fun finish() = TripEntity(
        startTime = startTime,
        endTime = System.currentTimeMillis(),
        distanceMeters = distance,
        maxSpeedKmh = maxSpeed,
        avgSpeedKmh = if (speedSamples > 0) speedSum / speedSamples else 0f,
        overSpeedCount = overSpeedCount,
        path = points.joinToString(";") { "%.6f,%.6f".format(it.latitude, it.longitude) },
    )
}
