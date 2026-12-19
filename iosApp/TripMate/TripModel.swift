import Foundation
import Combine
import Shared

private final class StateListener: NSObject, TripObserver {
    var receive: ((TripState) -> Void)?
    func onState(state: TripState) { receive?(state) }
}
final class TripModel: ObservableObject {
    let store: TripStore
    @Published private(set) var state: TripState
    private let listener = StateListener()
    private var observation: TripSubscription?
    init() {
        let store = IosFactory().create()
        self.store = store
        self.state = store.snapshot()
        listener.receive = { [weak self] state in
            if Thread.isMainThread { self?.state = state }
            else { DispatchQueue.main.async { self?.state = state } }
        }
        observation = store.observe(observer: listener)
    }
    deinit { observation?.close(); store.close() }
    func trip(_ id: String) -> Trip? { state.trips.first { $0.id == id } }
    func money(_ cents: Int64, _ currency: String) -> String { store.format(cents: cents, currency: currency) }
}
