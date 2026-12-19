package com.rmztech.tripmate.ui
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import com.rmztech.tripmate.domain.Trip
import com.rmztech.tripmate.presentation.TripStore
@Composable fun ItineraryScreen(t:Trip,store:TripStore,back:()->Unit) {
    var id by remember { mutableStateOf("") }; var title by remember{mutableStateOf("")}
    var day by remember{mutableStateOf(t.start)};var time by remember{mutableStateOf("10:00")};var note by remember{mutableStateOf("")}
    Page("Itinerary",back) {
        Text(t.title)
        Panel {
            Text(if(id.isEmpty())"Add activity" else "Edit activity",style=MaterialTheme.typography.titleLarge)
            Field(title,{title=it},"Activity");Field(day,{day=it},"Date (YYYY-MM-DD)");Field(time,{time=it},"Time (HH:MM)");Field(note,{note=it},"Notes")
            Primary("Save activity"){if(store.saveActivity(t.id,id,title,day,time,note)){id="";title="";note=""}}
        }
        if(t.itinerary.isEmpty())Text("No activities yet.")
        t.itinerary.forEach { a -> Panel {
            Text(a.day+"  •  "+a.time,color=MaterialTheme.colorScheme.primary)
            Text(a.title,style=MaterialTheme.typography.titleLarge);if(a.note.isNotBlank())Text(a.note)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                TextButton({id=a.id;title=a.title;day=a.day;time=a.time;note=a.note}){Text("Edit")}
                TextButton({store.removeActivity(t.id,a.id);if(id==a.id){id="";title="";note=""}}){Text("Remove")}
            }
        } }
    }
}
