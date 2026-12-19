import SwiftUI
struct WelcomeScreen: View {
    @EnvironmentObject var model: TripModel
    var body: some View {
        Page {
            Text("tripmate.").font(.system(size: 46, weight: .heavy)).foregroundColor(.pine)
            Banner()
            Panel {
                Label("Day-by-day itineraries", systemImage: "calendar")
                Label("Packing checklists", systemImage: "checklist")
                Label("Travel budgets and expenses", systemImage: "wallet.pass")
            }
            PrimaryButton(title: "Explore with demo trips") { _ = model.store.finishWelcome(demo: true) }
            Button("Start from scratch") { _ = model.store.finishWelcome(demo: false) }.frame(maxWidth: .infinity)
            Text("Plans are stored on your device. Weather requires internet.").font(.footnote).foregroundColor(.secondary)
        }
    }
}
