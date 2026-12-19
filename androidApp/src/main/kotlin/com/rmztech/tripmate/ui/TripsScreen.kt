package com.rmztech.tripmate.ui
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.rmztech.tripmate.domain.Trip
import com.rmztech.tripmate.domain.TripRules
import com.rmztech.tripmate.presentation.TripStore

@Composable fun TripsScreen(trips:List<Trip>,store:TripStore,add:()->Unit,open:(String)->Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered=TripRules.search(trips,query)
    Page("Your adventures") {
        Text("TRIPMATE  /  TRAVEL PLANNER",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary)
        Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                Icon(Icons.Default.Explore,null,Modifier.size(42.dp))
                Text("Make room for adventure",style=MaterialTheme.typography.headlineSmall)
                Text("${trips.size} saved trips • available offline")
                Primary("+ New trip",add)
            }
        }
        Field(query,{query=it},"Search trips or cities")
        if(filtered.isEmpty()) Text("No trips found. Create a new adventure!")
        filtered.forEach { t ->
            Card(Modifier.fillMaxWidth().clickable{open(t.id)}) {
                Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                    Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Icon(Icons.Default.Place,null,tint=MaterialTheme.colorScheme.primary);Text(t.destination,style=MaterialTheme.typography.labelLarge)}
                    Text(t.title,style=MaterialTheme.typography.headlineSmall)
                    Text("${t.start} → ${t.end}")
                    Text("${t.itinerary.size} activities • ${t.packedCount}/${t.packing.size} packed")
                    Text(store.format(t.remainingCents,t.currency)+" remaining",color=MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
