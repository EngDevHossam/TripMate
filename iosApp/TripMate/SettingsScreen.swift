import SwiftUI
struct SettingsScreen: View {
    @EnvironmentObject var model: TripModel
    var body: some View {
        Form {
            Section("Preferences") {
                Picker("Appearance", selection: Binding(get: { model.state.theme }, set: { _ = model.store.setTheme(theme: $0) })) {
                    ForEach(["System", "Light", "Dark"], id: \.self) { Text($0).tag($0) }
                }
            }
            Section("Privacy") { Text("Trip data stays on this device. Only destination names and coordinates are shared with Open-Meteo when weather is requested. No account or cloud sync.") }
            Section("About") { Text("TripMate 1.0"); Text("Kotlin Multiplatform with native SwiftUI and Jetpack Compose. Weather by Open-Meteo.") }
        }.navigationTitle("Settings")
    }
}
