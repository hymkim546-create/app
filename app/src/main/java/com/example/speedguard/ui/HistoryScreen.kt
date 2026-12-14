package com.example.speedguard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.speedguard.data.TripEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(trips: List<TripEntity>, onBack: () -> Unit, onDelete: (TripEntity) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← ត្រឡប់") }
            Text("ប្រវត្តិដំណើរ", style = MaterialTheme.typography.titleLarge)
        }
        if (trips.isEmpty()) {
            Text("មិនទាន់មានដំណើរណាមួយទេ", Modifier.padding(top = 24.dp))
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(trips, key = { it.id }) { TripCard(it, onDelete) }
        }
    }
}

private val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

@Composable
private fun TripCard(t: TripEntity, onDelete: (TripEntity) -> Unit) {
    val minutes = (t.endTime - t.startTime) / 60_000
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text(dateFmt.format(Date(t.startTime)), style = MaterialTheme.typography.titleMedium)
            Text("ចម្ងាយ: %.2f km  •  រយៈពេល: %d នាទី".format(t.distanceMeters / 1000f, minutes))
            Text("ល្បឿនខ្ពស់បំផុត: %.0f km/h  •  មធ្យម: %.0f km/h".format(t.maxSpeedKmh, t.avgSpeedKmh))
            Text(
                "លឿនហួសកំណត់: ${t.overSpeedCount} ដង",
                color = if (t.overSpeedCount > 0) Color(0xFFC62828) else Color(0xFF2E7D32),
            )
            TextButton(onClick = { onDelete(t) }, modifier = Modifier.align(Alignment.End)) { Text("លុប") }
        }
    }
}
