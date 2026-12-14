package com.example.speedguard

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.speedguard.data.AppDatabase
import com.example.speedguard.data.TripEntity
import com.example.speedguard.location.LocationTracker
import com.example.speedguard.location.speedKmh
import com.example.speedguard.trip.TripRecorder
import com.example.speedguard.voice.VoiceAlert
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint

data class UiState(
    val speedKmh: Float = 0f,
    val position: GeoPoint? = null,
    val gpsAccuracy: Float? = null,
    val speedLimit: Int? = null,
    val tripActive: Boolean = false,
    val path: List<GeoPoint> = emptyList(),
) {
    val overLimit: Boolean get() = speedLimit != null && speedKmh > speedLimit + TOLERANCE_KMH

    companion object { const val TOLERANCE_KMH = 3f }
}

class SpeedViewModel(app: Application) : AndroidViewModel(app) {
    private val tracker = LocationTracker(app)
    private val voice = VoiceAlert(app)
    private val dao = AppDatabase.get(app).tripDao()

    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()

    val trips = dao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var locationJob: Job? = null
    private var recorder: TripRecorder? = null

    fun startLocation() {
        if (locationJob != null) return
        locationJob = viewModelScope.launch { tracker.updates().collect(::onLocation) }
    }

    private fun onLocation(loc: Location) {
        val kmh = loc.speedKmh()
        _state.update {
            it.copy(
                speedKmh = kmh,
                position = GeoPoint(loc.latitude, loc.longitude),
                gpsAccuracy = if (loc.hasAccuracy()) loc.accuracy else null,
            )
        }
        val s = _state.value
        recorder?.let { r ->
            r.add(loc, kmh, s.overLimit)
            _state.update { it.copy(path = r.points.toList()) }
        }
        // Speed Limit Warning + Voice Alert
        if (s.overLimit) voice.warnOverSpeed(s.speedLimit!!)
    }

    /** ហៅពី AI Camera (thread ផ្សេង) ពេលស្គាល់ស្លាកល្បឿន */
    fun onSignDetected(limit: Int) {
        if (_state.value.speedLimit == limit) return
        _state.update { it.copy(speedLimit = limit) }
        voice.announceLimit(limit)
    }

    /** កំណត់ល្បឿនដោយដៃ (ពេល AI មិនទាន់ឃើញស្លាក) */
    fun setManualLimit(limit: Int?) = _state.update { it.copy(speedLimit = limit) }

    fun toggleTrip() {
        val r = recorder
        if (r == null) {
            recorder = TripRecorder()
            _state.update { it.copy(tripActive = true, path = emptyList()) }
        } else {
            recorder = null
            _state.update { it.copy(tripActive = false) }
            if (r.points.size >= 2) viewModelScope.launch { dao.insert(r.finish()) }
        }
    }

    fun deleteTrip(trip: TripEntity) = viewModelScope.launch { dao.delete(trip) }

    override fun onCleared() = voice.shutdown()
}
