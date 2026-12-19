import SwiftUI
import Shared
struct ItineraryScreen: View {
    @EnvironmentObject var model: TripModel
    let id: String
    @State private var itemId = ""
    @State private var title = ""
    @State private var day = ""
    @State private var time = "10:00"
    @State private var note = ""
    var body: some View {
        if let t = model.trip(id) {
            Page {
                Text(t.title).foregroundColor(.secondary)
                Panel {
                    Text(itemId.isEmpty ? "Add activity" : "Edit activity").font(.headline)
                    TextField("Activity", text: $title)
                    TextField("Date YYYY-MM-DD", text: $day)
                    TextField("Time HH:MM", text: $time)
                    TextField("Notes", text: $note)
                    PrimaryButton(title: "Save activity") {
                        if model.store.saveActivity(tripId: id, itemId: itemId, title: title, day: day, time: time, note: note) { reset() }
                    }
                    if !itemId.isEmpty { Button("Cancel edit") { reset() } }
                }.textFieldStyle(.roundedBorder)
                if t.itinerary.isEmpty { Text("No activities yet.") }
                ForEach(t.itinerary, id: \.id) { a in
                    Panel {
                        Text("\(a.day) · \(a.time)").font(.subheadline.bold()).foregroundColor(.pine)
                        Text(a.title).font(.title2.bold())
                        if !a.note.isEmpty { Text(a.note) }
                        HStack {
                            Button("Edit") { itemId = a.id; title = a.title; day = a.day; time = a.time; note = a.note }
                            Spacer()
                            Button("Remove", role: .destructive) { _ = model.store.removeActivity(tripId: id, itemId: a.id); if itemId == a.id { reset() } }
                        }
                    }
                }
            }.navigationTitle("Itinerary").onAppear { if day.isEmpty { day = t.start } }
        }
    }
    private func reset() { title = ""; note = ""; itemId = "" }
}
