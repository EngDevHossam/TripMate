import SwiftUI
import Shared
struct TripEditorScreen: View {
    @EnvironmentObject var model: TripModel
    @Environment(\.dismiss) private var dismiss
    let trip: Trip?
    @State private var title = ""
    @State private var dest = ""
    @State private var start = ""
    @State private var end = ""
    @State private var budget = "0"
    @State private var currency = "USD"
    @State private var note = ""
    @State private var initialized = false
    var body: some View {
        Form {
            Section("Destination") { TextField("Trip name", text: $title); TextField("City", text: $dest) }
            Section("Dates · YYYY-MM-DD") { TextField("Start", text: $start); TextField("End", text: $end) }
            Section("Budget") {
                TextField("Amount", text: $budget).keyboardType(.decimalPad)
                Picker("Currency", selection: $currency) { ForEach(model.store.currencies(), id: \.self) { Text($0).tag($0) } }
            }
            Section("Notes") { TextField("Trip notes", text: $note, axis: .vertical) }
            PrimaryButton(title: "Save trip") {
                if model.store.saveTrip(id: trip?.id ?? "", title: title, destination: dest, start: start, end: end, budget: budget, currency: currency, note: note) { dismiss() }
            }
        }
        .navigationTitle(trip == nil ? "New trip" : "Edit trip")
        .toolbar { ToolbarItem(placement: .cancellationAction) { Button("Cancel") { dismiss() } } }
        .onAppear {
            guard !initialized else { return }; initialized = true
            title = trip?.title ?? ""; dest = trip?.destination ?? ""; start = trip?.start ?? model.store.today(); end = trip?.end ?? model.store.today()
            budget = trip.map { model.store.amount(cents: $0.budgetCents) } ?? "0"
            currency = trip?.currency ?? "USD"; note = trip?.note ?? ""
        }
    }
}
