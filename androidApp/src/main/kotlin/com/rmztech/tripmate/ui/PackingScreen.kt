package com.rmztech.tripmate.ui
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import com.rmztech.tripmate.domain.Trip
import com.rmztech.tripmate.presentation.TripStore
@Composable fun PackingScreen(t:Trip,store:TripStore,back:()->Unit) {
    var title by remember{mutableStateOf("")}
    Page("Packing list",back) {
        Panel{
            Text("${t.packedCount} of ${t.packing.size} packed",style=MaterialTheme.typography.titleLarge)
            LinearProgressIndicator(progress=if(t.packing.isEmpty())0f else t.packedCount.toFloat()/t.packing.size,modifier=Modifier.fillMaxWidth())
        }
        Field(title,{title=it},"Item")
        Primary("Add item"){if(store.addPacking(t.id,title))title=""}
        t.packing.forEach { item -> Panel {
            Row(verticalAlignment=Alignment.CenterVertically){
                Checkbox(item.packed,{store.togglePacking(t.id,item.id)})
                Text(item.title,Modifier.weight(1f))
                TextButton({store.removePacking(t.id,item.id)}){Text("Remove")}
            }
        } }
    }
}
