import AppIntents
import SwiftUI
import WidgetKit

@main
struct TasbihCounterApp: App {
    @State private var store: TasbihStore
    @State private var hand: Hand

    init() {
        let store = Self.makeStore()
        let hand = Hand(store: store)
        _store = State(initialValue: store)
        _hand = State(initialValue: hand)
        AppDependencyManager.shared.add(dependency: QuickCount {
            await store.reload()
            let id = store.current.id
            _ = hand.count(id)
            await store.finishSaving()
            WidgetCenter.shared.reloadAllTimelines()
        })
        TasbihShortcuts.updateAppShortcutParameters()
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
        let arguments = ProcessInfo.processInfo.arguments
        guard arguments.contains("-\(name)"), let defaults = UserDefaults(suiteName: name) else { return TasbihStore() }
        defaults.removePersistentDomain(forName: name)
        let store = TasbihStore(url: .temporaryDirectory.appending(path: "\(UUID().uuidString).json"), defaults: defaults)
        store.settings.hasSeenWelcome = !arguments.contains("-welcome")
        return store
    }
}
