package com.rmztech.tripmate.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlightTakeoff
import com.rmztech.tripmate.presentation.TripStore

@Composable fun WelcomeScreen(store:TripStore) {
    val state by store.state.collectAsState()
    Page("TripMate") {
        Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.padding(28.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
                Icon(Icons.Default.FlightTakeoff,null,Modifier.size(64.dp))
                Text("The world is waiting.",style=MaterialTheme.typography.displaySmall,fontWeight=FontWeight.Bold)
                Text("Plan the days, pack the essentials and keep your spending in view — even offline.")
            }
        }
        Primary("Explore with demo trips"){store.finishWelcome(true)}
        OutlinedButton({store.finishWelcome(false)},Modifier.fillMaxWidth()){Text("Start from scratch")}
        state.error?.let { Text(it,color=MaterialTheme.colorScheme.error) }
        Text("Your plans stay on this device. Weather uses an online public API.",style=MaterialTheme.typography.bodySmall)
    }
}
