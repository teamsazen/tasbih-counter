import SwiftUI

@main
struct TasbihCounterApp: App {
    @State private var store: TasbihStore
    @State private var hand: Hand

    init() {
        let store = Self.makeStore()
        _store = State(initialValue: store)
        _hand = State(initialValue: Hand(store: store))
    }

    var body: some Scene {
        WindowGroup {
            RootView()
                .environment(store)
                .environment(hand)
        }
    }

    /// Tests start from nothing and stay away from the real counts.
    private static func makeStore() -> TasbihStore {
        let name = "ui-testing"
        guard ProcessInfo.processInfo.arguments.contains("-\(name)"), let defaults = UserDefaults(suiteName: name) else {
            return TasbihStore()
        }
        defaults.removePersistentDomain(forName: name)
        return TasbihStore(url: .temporaryDirectory.appending(path: "\(UUID().uuidString).json"), defaults: defaults)
    }
}
