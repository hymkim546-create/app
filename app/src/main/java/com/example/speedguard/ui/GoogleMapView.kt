package com.example.speedguard.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import org.osmdroid.util.GeoPoint

/** Map បង្ហាញទីតាំង — Google Maps (ប្រើពេលមាន MAPS_API_KEY) */
@Composable
fun GoogleMapView(pos: GeoPoint?, path: List<GeoPoint>, modifier: Modifier = Modifier) {
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(11.5564, 104.9282), 17f) // ភ្នំពេញ
    }
    LaunchedEffect(pos) {
        pos?.let { camera.animate(CameraUpdateFactory.newLatLng(LatLng(it.latitude, it.longitude)), 800) }
    }
    GoogleMap(
        modifier = modifier,
        cameraPositionState = camera,
        properties = MapProperties(isMyLocationEnabled = true), // ចំណុចពណ៌ខៀវ
        uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false),
    ) {
        if (path.size >= 2) {
            Polyline(points = path.map { LatLng(it.latitude, it.longitude) }, color = androidx.compose.ui.graphics.Color(0xFF1976D2), width = 12f)
        }
    }
}
