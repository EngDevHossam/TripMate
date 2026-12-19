import SwiftUI
import Shared
struct DetailScreen: View {
    @EnvironmentObject var model: TripModel
    @Environment(\.dismiss) private var dismiss
    let id: String
    @State private var editing = false
    @State private var deleting = false
    var body: some View {
        if let t = model.trip(id) {
            Page {
                Label(t.destination, systemImage: "mappin.circle.fill").font(.title2.bold()).foregroundColor(.pine)
                Text("\(t.start) → \(t.end)").foregroundColor(.secondary)
                VStack(alignment: .leading, spacing: 12) {
                    Text("Remaining budget").foregroundColor(.white.opacity(0.8))
                    Text(model.money(t.remainingCents, t.currency)).font(.largeTitle.bold())
                    ProgressView(value: t.budgetCents > 0 ? min(1, Double(t.spentCents) / Double(t.budgetCents)) : 0).tint(.mint)
                    Text("of " + model.money(t.budgetCents, t.currency))
                }.foregroundColor(.white).frame(maxWidth: .infinity, alignment: .leading).padding(20).background(Color.pine, in: RoundedRectangle(cornerRadius: 22))
                Panel {
                    NavigationLink { ItineraryScreen(id: id) } label: { Label("Itinerary · \(t.itinerary.count)", systemImage: "calendar") }
                    Divider()
                    NavigationLink { PackingScreen(id: id) } label: { Label("Packing · \(t.packedCount)/\(t.packing.count)", systemImage: "checklist") }
                    Divider()
                    NavigationLink { ExpensesScreen(id: id) } label: { Label("Expenses · \(t.expenses.count)", systemImage: "creditcard") }
                }.font(.headline)
                Panel {
                    Label("Current destination weather", systemImage: "cloud.sun").font(.headline)
                    if let w = t.weather {
                        Text("\(w.temperature, specifier: "%.1f")°C · \(w.condition)").font(.title2.bold())
                        Text("\(w.place) • Wind \(w.wind, specifier: "%.1f") km/h")
                        Text("Observed: \(w.observedAt) (cached)").font(.caption)
                    }
                    if model.state.weatherLoadingId == id { ProgressView() }
                    else { Button("Refresh weather") { model.store.loadWeather(tripId: id) }.disabled(model.state.weatherLoadingId != nil) }
                    Text("Current conditions, not a trip-date forecast. Open-Meteo.").font(.caption).foregroundColor(.secondary)
                }
                if !t.note.isEmpty { Panel { Text("Notes").font(.headline); Text(t.note) } }
                Button("Edit trip") { editing = true }
                ShareLink(item: model.store.summary(id: id)) { Label("Share itinerary", systemImage: "square.and.arrow.up") }
                Button("Delete trip", role: .destructive) { deleting = true }
            }
            .navigationTitle(t.title).navigationBarTitleDisplayMode(.inline)
            .sheet(isPresented: $editing) { NavigationStack { TripEditorScreen(trip: t) } }
            .confirmationDialog("Delete this trip and all its records?", isPresented: $deleting, titleVisibility: .visible) {
                Button("Delete", role: .destructive) { if model.store.deleteTrip(id: id) { dismiss() } }
                Button("Cancel", role: .cancel) {}
            }
        } else { Text("Trip unavailable") }
    }
}
