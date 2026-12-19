import SwiftUI
import Shared
struct TripsScreen: View {
    @EnvironmentObject var model: TripModel
    @State private var query = ""
    @State private var adding = false
    var body: some View {
        Page {
            Banner()
            PrimaryButton(title: "+ New trip") { adding = true }
            Text("Saved trips · \(model.state.trips.count)").font(.title2.bold())
            let trips = model.store.search(query: query)
            if trips.isEmpty { Panel { Text("No trips found").font(.headline); Text("Create an adventure or try a different search.").foregroundColor(.secondary) } }
            ForEach(trips, id: \.id) { trip in
                NavigationLink { DetailScreen(id: trip.id) } label: {
                    Panel {
                        Label(trip.destination, systemImage: "mappin.and.ellipse").font(.subheadline.weight(.semibold)).foregroundColor(.pine)
                        HStack { Text(trip.title).font(.title2.bold()); Spacer(); Image(systemName: "chevron.right").foregroundColor(.secondary) }
                        Text("\(trip.start) → \(trip.end)").font(.subheadline).foregroundColor(.secondary)
                        Text("\(trip.itinerary.count) activities • \(trip.packedCount)/\(trip.packing.count) packed").font(.subheadline)
                        Text(model.money(trip.remainingCents, trip.currency) + " remaining").foregroundColor(.pine).font(.headline)
                    }.foregroundColor(.primary)
                }.buttonStyle(.plain)
            }
        }
        .navigationTitle("Your adventures")
        .searchable(text: $query, prompt: "Search trips or cities")
        .sheet(isPresented: $adding) { NavigationStack { TripEditorScreen(trip: nil) } }
    }
}
