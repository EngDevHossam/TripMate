import SwiftUI
import Shared
struct PackingScreen: View {
    @EnvironmentObject var model: TripModel
    let id: String
    @State private var title = ""
    var body: some View {
        if let t = model.trip(id) {
            Page {
                Panel {
                    Text("\(t.packedCount) of \(t.packing.count) packed").font(.title.bold())
                    ProgressView(value: t.packing.isEmpty ? 0 : Double(t.packedCount) / Double(t.packing.count))
                }
                Panel {
                    TextField("Item", text: $title).textFieldStyle(.roundedBorder)
                    PrimaryButton(title: "Add item") { if model.store.addPacking(tripId: id, title: title) { title = "" } }
                }
                ForEach(t.packing, id: \.id) { item in
                    Panel {
                        HStack {
                            Button { _ = model.store.togglePacking(tripId: id, itemId: item.id) } label: {
                                Label(item.title, systemImage: item.packed ? "checkmark.circle.fill" : "circle").strikethrough(item.packed)
                            }.buttonStyle(.plain)
                            Spacer()
                            Button(role: .destructive) { _ = model.store.removePacking(tripId: id, itemId: item.id) } label: { Image(systemName: "trash") }.accessibilityLabel("Remove \(item.title)")
                        }
                    }
                }
            }.navigationTitle("Packing list")
        }
    }
}
