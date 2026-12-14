package com.example.speedguard.ui

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

/** Map បង្ហាញទីតាំង — OpenStreetMap តាម osmdroid (tile ត្រូវ cache ទុកសម្រាប់ offline) */
@Composable
fun OsmMap(position: GeoPoint?, path: List<GeoPoint>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK) // user agent ផ្ទាល់ខ្លួនកំណត់នៅ MainActivity
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(17.0)
            controller.setCenter(GeoPoint(11.5564, 104.9282)) // ភ្នំពេញ (មុនពេលមាន GPS)
        }
    }
    val route = remember {
        Polyline(mapView).apply {
            outlinePaint.color = Color.rgb(25, 118, 210)
            outlinePaint.strokeWidth = 12f
        }
    }
    val marker = remember {
        Marker(mapView).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            title = "ទីតាំងរបស់អ្នក"
        }
    }

    DisposableEffect(lifecycleOwner) {
        mapView.overlays.add(CopyrightOverlay(context)) // "© OpenStreetMap contributors"
        mapView.overlays.add(route)
        mapView.overlays.add(marker)
        val observer = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.overlays.clear()
            mapView.onDetach()
        }
    }

    AndroidView(factory = { mapView }, modifier = modifier) { mv ->
        route.setPoints(path)
        if (position != null) {
            marker.position = position
            mv.controller.animateTo(position)
        }
        mv.invalidate()
    }
}
