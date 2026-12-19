package com.rmztech.tripmate.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import com.rmztech.tripmate.presentation.TripStore

val Pine = Color(0xFF15564E)
val Sand = Color(0xFFF7F6F1)
@Composable fun TripMateApp(store: TripStore) {
    val state by store.state.collectAsStateWithLifecycle()
    val dark = state.theme == "Dark" || (state.theme == "System" && isSystemInDarkTheme())
    MaterialTheme(colorScheme = if(dark) darkColorScheme(primary=Color(0xFF83D5C5)) else lightColorScheme(primary=Pine, background=Sand, surface=Sand, primaryContainer=Color(0xFFD7EBE5))) {
        if (!state.onboarded) WelcomeScreen(store) else {
            val nav = rememberNavController()
            val entry by nav.currentBackStackEntryAsState()
            val route = entry?.destination?.route
            val snack = remember { SnackbarHostState() }
            LaunchedEffect(state.error) { state.error?.let { snack.showSnackbar(it); store.clearError() } }
            Scaffold(snackbarHost={ SnackbarHost(snack) }, bottomBar={
                if (route == "trips" || route == "settings") NavigationBar {
                    NavigationBarItem(route=="trips", { nav.navigate("trips") { popUpTo("trips"); launchSingleTop=true } }, { Icon(Icons.Default.Map, null) }, label={Text("Trips")})
                    NavigationBarItem(route=="settings", { nav.navigate("settings"){ launchSingleTop=true } }, { Icon(Icons.Default.Settings,null) }, label={Text("Settings")})
                }
            }) { padding ->
                NavHost(nav, "trips", Modifier.padding(padding)) {
                    composable("trips") { TripsScreen(state.trips, store, {nav.navigate("editor/new")}, {nav.navigate("trip/$it")}) }
                    composable("settings") { SettingsScreen(state, store) }
                    composable("editor/{id}") { e ->
                        val id=e.arguments?.getString("id").orEmpty()
                        TripEditorScreen(state.trips.find{it.id==id}, store) { nav.popBackStack() }
                    }
                    composable("trip/{id}") { e ->
                        val trip=state.trips.find{it.id==e.arguments?.getString("id")}
                        if(trip != null) DetailScreen(trip,state,store,{nav.popBackStack()},{nav.navigate("editor/${trip.id}")},{nav.navigate("$it/${trip.id}")})
                        else Text("Trip unavailable", Modifier.padding(24.dp))
                    }
                    listOf("itinerary","packing","expenses").forEach { page ->
                        composable("$page/{id}") { e ->
                            val trip=state.trips.find{it.id==e.arguments?.getString("id")}
                            if(trip!=null) when(page) {
                                "itinerary" -> ItineraryScreen(trip,store){nav.popBackStack()}
                                "packing" -> PackingScreen(trip,store){nav.popBackStack()}
                                else -> ExpensesScreen(trip,store){nav.popBackStack()}
                            }
                        }
                    }
                }
            }
        }
    }
}
