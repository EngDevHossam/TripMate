import SwiftUI
import Shared
struct ExpensesScreen: View {
    @EnvironmentObject var model: TripModel
    let id: String
    @State private var itemId = ""
    @State private var title = ""
    @State private var amount = ""
    @State private var category = "Transport"
    var body: some View {
        if let t = model.trip(id) {
            Page {
                Panel {
                    Text("Spent").foregroundColor(.secondary)
                    Text(model.money(t.spentCents, t.currency)).font(.largeTitle.bold())
                    Text("Remaining: " + model.money(t.remainingCents, t.currency)).foregroundColor(.pine)
                    ForEach(model.store.categories(), id: \.self) { c in
                        let sum = t.expenses.filter { $0.category == c }.reduce(Int64(0)) { $0 + $1.cents }
                        if sum > 0 { HStack { Text(c); Spacer(); Text(model.money(sum, t.currency)) } }
                    }
                }
                Panel {
                    Text(itemId.isEmpty ? "Add expense" : "Edit expense").font(.headline)
                    TextField("Expense", text: $title); TextField("Amount", text: $amount).keyboardType(.decimalPad)
                    Picker("Category", selection: $category) { ForEach(model.store.categories(), id: \.self) { Text($0).tag($0) } }
                    PrimaryButton(title: "Save expense") {
                        if model.store.saveExpense(tripId: id, itemId: itemId, title: title, category: category, amount: amount) { reset() }
                    }
                    if !itemId.isEmpty { Button("Cancel edit") { reset() } }
                }.textFieldStyle(.roundedBorder)
                ForEach(t.expenses, id: \.id) { x in
                    Panel {
                        HStack { Text(x.title).font(.headline); Spacer(); Text(model.money(x.cents, t.currency)) }
                        Text(x.category).foregroundColor(.secondary)
                        HStack {
                            Button("Edit") { itemId = x.id; title = x.title; amount = model.store.amount(cents: x.cents); category = x.category }
                            Spacer()
                            Button("Remove", role: .destructive) { _ = model.store.removeExpense(tripId: id, itemId: x.id); if itemId == x.id { reset() } }
                        }
                    }
                }
            }.navigationTitle("Expenses")
        }
    }
    private func reset() { itemId = ""; title = ""; amount = "" }
}
