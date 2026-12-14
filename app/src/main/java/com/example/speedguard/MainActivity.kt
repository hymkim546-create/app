package com.example.speedguard

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.speedguard.ui.AppRoot
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // osmdroid: ត្រូវការ user agent និងកន្លែងរក្សា cache tile
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        // OSM blocks generic agents such as "com.example..." — use a unique app name
        Configuration.getInstance().userAgentValue =
            "SpeedGuardKH/${BuildConfig.VERSION_NAME} (+https://github.com/hymkim546-create/app)"

        // កុំឲ្យអេក្រង់បិទពេលកំពុងបើកបរ
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent { MaterialTheme { AppRoot() } }
    }
}
