package com.example.speedguard.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.speedguard.UiState

@Composable
fun MainScreen(
    state: UiState,
    onSignDetected: (Int) -> Unit,
    onManualLimit: (Int?) -> Unit,
    onToggleTrip: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        // ផែនទី + កាមេរ៉ាតូចនៅជ្រុង
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (com.example.speedguard.BuildConfig.HAS_MAPS_KEY)
                GoogleMapView(state.position, state.path, Modifier.fillMaxSize())
            else
                OsmMap(state.position, state.path, Modifier.fillMaxSize())
            CameraPreview(
                onLimitDetected = onSignDetected,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(width = 130.dp, height = 180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, Color.White, RoundedCornerShape(12.dp)),
            )
        }
        SpeedPanel(state, onManualLimit)
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = onToggleTrip,
                modifier = Modifier.weight(1f),
                colors = if (state.tripActive)
                    ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)) else ButtonDefaults.buttonColors(),
            ) { Text(if (state.tripActive) "បញ្ចប់ដំណើរ" else "ចាប់ផ្តើមដំណើរ") }
            OutlinedButton(onClick = onOpenHistory, modifier = Modifier.weight(1f)) { Text("ប្រវត្តិដំណើរ") }
        }
    }
}

@Composable
private fun SpeedPanel(state: UiState, onManualLimit: (Int?) -> Unit) {
    val bg by animateColorAsState(if (state.overLimit) Color(0xFFD32F2F) else Color(0xFF1E1E1E), label = "bg")
    Row(
        Modifier.fillMaxWidth().background(bg).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("%.0f".format(state.speedKmh), color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Bold)
            Text("km/h", color = Color.White.copy(alpha = 0.8f), fontSize = 18.sp)
            Text(
                when {
                    state.position == null -> "កំពុងស្វែងរក GPS..."
                    state.overLimit -> "⚠ លឿនហួសកំណត់!"
                    else -> "GPS ±%.0f m".format(state.gpsAccuracy ?: 0f)
                },
                color = Color.White, fontSize = 14.sp,
            )
            Text("v${com.example.speedguard.BuildConfig.VERSION_NAME}", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
        }
        SpeedLimitSign(state.speedLimit, onManualLimit)
    }
}

/** ស្លាកល្បឿនរាងមូលព័ទ្ធក្រហម — ចុចដើម្បីកំណត់ដោយដៃ */
@Composable
private fun SpeedLimitSign(limit: Int?, onManualLimit: (Int?) -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { menu = true },
            shape = CircleShape,
            modifier = Modifier.size(96.dp),
            border = androidx.compose.foundation.BorderStroke(10.dp, Color(0xFFE53935)),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        ) {
            Text(limit?.toString() ?: "--", color = Color.Black, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            listOf(30, 40, 50, 60, 80, 90, 100, 120).forEach { v ->
                DropdownMenuItem(text = { Text("$v km/h") }, onClick = { onManualLimit(v); menu = false })
            }
            DropdownMenuItem(text = { Text("លុបចោល") }, onClick = { onManualLimit(null); menu = false })
        }
    }
}
