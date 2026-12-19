package com.rmztech.tripmate.ui
import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import com.rmztech.tripmate.domain.TripState
import com.rmztech.tripmate.presentation.TripStore
@Composable fun SettingsScreen(state:TripState,store:TripStore) {
    Page("Settings") {
        Panel { Choice("Appearance",listOf("System","Light","Dark"),state.theme){store.setTheme(it)} }
        Panel { Text("Privacy",style=MaterialTheme.typography.titleLarge);Text("Trip data is stored locally. Only destination names and coordinates are sent to Open-Meteo when weather is requested. No account or cloud sync.") }
        Panel { Text("TripMate 1.0",style=MaterialTheme.typography.titleLarge);Text("Native Android and iOS interfaces with shared Kotlin business logic. Weather data: Open-Meteo.") }
    }
}
