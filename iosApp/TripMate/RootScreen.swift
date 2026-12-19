import SwiftUI
struct RootScreen: View {
    @EnvironmentObject var model: TripModel
    var body: some View {
        if !model.state.onboarded { WelcomeScreen() }
        else {
            TabView {
                NavigationStack { TripsScreen() }.tabItem { Label("Trips", systemImage: "map") }
                NavigationStack { SettingsScreen() }.tabItem { Label("Settings", systemImage: "gearshape") }
            }
        }
    }
}
