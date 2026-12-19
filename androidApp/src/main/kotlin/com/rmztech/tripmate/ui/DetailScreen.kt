package com.rmztech.tripmate.ui
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rmztech.tripmate.domain.*
import com.rmztech.tripmate.presentation.TripStore
@Composable fun DetailScreen(t:Trip,state:TripState,store:TripStore,back:()->Unit,edit:()->Unit,open:(String)->Unit) {
    val context=LocalContext.current
    var deleting by remember { mutableStateOf(false) }
    Page(t.title,back) {
        Text(t.destination+"  •  "+t.start+" → "+t.end,style=MaterialTheme.typography.titleMedium)
        Panel {
            Text("TRIP BUDGET",style=MaterialTheme.typography.labelMedium)
            Text(store.format(t.remainingCents,t.currency),style=MaterialTheme.typography.headlineLarge)
            Text("Remaining of "+store.format(t.budgetCents,t.currency))
            LinearProgressIndicator(progress=if(t.budgetCents>0) (t.spentCents.toFloat()/t.budgetCents).coerceIn(0f,1f) else 0f,modifier=Modifier.fillMaxWidth())
        }
        Primary("Itinerary · ${t.itinerary.size} activities"){open("itinerary")}
        Primary("Packing · ${t.packedCount}/${t.packing.size}"){open("packing")}
        Primary("Expenses · ${t.expenses.size} records"){open("expenses")}
        Panel {
            Text("Current destination weather",style=MaterialTheme.typography.titleLarge)
            t.weather?.let { Text("${it.temperature} °C · ${it.condition}");Text("${it.place} • Wind ${it.wind} km/h");Text("Observed: ${it.observedAt} (cached)") }
            if(state.weatherLoadingId==t.id) CircularProgressIndicator() else OutlinedButton({store.loadWeather(t.id)},enabled=state.weatherLoadingId==null){Text("Refresh weather")}
            Text("Current conditions, not a trip-date forecast. Open-Meteo.",style=MaterialTheme.typography.bodySmall)
        }
        if(t.note.isNotBlank()) Panel{Text("Notes");Text(t.note)}
        OutlinedButton(edit,Modifier.fillMaxWidth()){Text("Edit trip")}
        OutlinedButton({context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,store.summary(t.id))},"Share trip"))},Modifier.fillMaxWidth()){Text("Share itinerary")}
        TextButton({deleting=true}){Text("Delete trip",color=MaterialTheme.colorScheme.error)}
    }
    if(deleting) AlertDialog(onDismissRequest={deleting=false},title={Text("Delete trip?")},text={Text("This removes the trip and all its records.")},confirmButton={TextButton({if(store.deleteTrip(t.id))back();deleting=false}){Text("Delete")}},dismissButton={TextButton({deleting=false}){Text("Cancel")}})
}
