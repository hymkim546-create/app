package com.example.speedguard.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.speedguard.SpeedViewModel

private val PERMISSIONS = arrayOf(
    Manifest.permission.CAMERA,
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

@Composable
fun AppRoot(vm: SpeedViewModel = viewModel()) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        })
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { res ->
        granted = res[Manifest.permission.CAMERA] == true &&
            res[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }
    LaunchedEffect(Unit) { if (!granted) launcher.launch(PERMISSIONS) }

    if (!granted) {
        PermissionScreen { launcher.launch(PERMISSIONS) }
    } else {
        LaunchedEffect(Unit) { vm.startLocation() }
        var screen by rememberSaveable { mutableStateOf("main") }
        val state by vm.state.collectAsStateWithLifecycle()
        val trips by vm.trips.collectAsStateWithLifecycle()

        BackHandler(enabled = screen == "history") { screen = "main" }
        when (screen) {
            "history" -> HistoryScreen(trips, onBack = { screen = "main" }, onDelete = vm::deleteTrip)
            else -> MainScreen(
                state = state,
                onSignDetected = vm::onSignDetected,
                onManualLimit = vm::setManualLimit,
                onToggleTrip = vm::toggleTrip,
                onOpenHistory = { screen = "history" },
            )
        }
    }
}

@Composable
private fun PermissionScreen(onRequest: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "កម្មវិធីត្រូវការសិទ្ធិប្រើ កាមេរ៉ា (ចាប់ស្លាកល្បឿន) និង ទីតាំង GPS (វាស់ល្បឿន)",
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRequest) { Text("អនុញ្ញាត") }
    }
}
