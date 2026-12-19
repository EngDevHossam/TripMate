import SwiftUI
import Shared

@main struct TripMateApp: App {
    @StateObject private var model = TripModel()
    var body: some Scene {
        WindowGroup {
            RootScreen()
                .environmentObject(model)
                .preferredColorScheme(model.state.theme == "Dark" ? .dark : model.state.theme == "Light" ? .light : nil)
                .tint(.pine)
                .alert("TripMate", isPresented: Binding(get: { model.state.error != nil }, set: { if !$0 { model.store.clearError() } })) {
                    Button("OK") { model.store.clearError() }
                } message: { Text(model.state.error ?? "") }
        }
    }
}
