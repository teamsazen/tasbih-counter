/// Counts one from outside the app's screen. The app and the widget each bring their own way.
nonisolated final class QuickCount: Sendable {
    let count: @MainActor @Sendable () async -> Void

    init(count: @escaping @MainActor @Sendable () async -> Void) {
        self.count = count
    }
}
