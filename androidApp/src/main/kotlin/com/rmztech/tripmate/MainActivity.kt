package com.rmztech.tripmate

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.AndroidViewModel
import com.rmztech.tripmate.ui.TripMateApp

class TripViewModel(app: Application): AndroidViewModel(app) {
    val store = createAndroidStore(app)
    override fun onCleared() { store.close() }
}
class MainActivity: ComponentActivity() {
    private val vm: TripViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TripMateApp(vm.store) }
    }
}
