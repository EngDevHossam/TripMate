package com.rmztech.tripmate.ui
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Text
import com.rmztech.tripmate.domain.Trip
import com.rmztech.tripmate.presentation.TripStore
@Composable fun TripEditorScreen(trip:Trip?,store:TripStore,back:()->Unit) {
    var title by rememberSaveable { mutableStateOf(trip?.title.orEmpty()) }
    var dest by rememberSaveable { mutableStateOf(trip?.destination.orEmpty()) }
    var start by rememberSaveable { mutableStateOf(trip?.start ?: store.today()) }
    var end by rememberSaveable { mutableStateOf(trip?.end ?: store.today()) }
    var budget by rememberSaveable { mutableStateOf(trip?.let{store.amount(it.budgetCents)} ?: "0") }
    var currency by rememberSaveable { mutableStateOf(trip?.currency ?: "USD") }
    var note by rememberSaveable { mutableStateOf(trip?.note.orEmpty()) }
    Page(if(trip==null)"New trip" else "Edit trip",back) {
        Field(title,{title=it},"Trip name");Field(dest,{dest=it},"Destination (city)")
        Field(start,{start=it},"Start (YYYY-MM-DD)");Field(end,{end=it},"End (YYYY-MM-DD)")
        Field(budget,{budget=it},"Budget");Choice("Currency",store.currencies(),currency){currency=it}
        Field(note,{note=it},"Notes")
        Primary("Save trip"){if(store.saveTrip(trip?.id.orEmpty(),title,dest,start,end,budget,currency,note))back()}
    }
}
