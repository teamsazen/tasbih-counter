import SwiftUI

/// Turns the light down and keeps the screen on while it is shown.
struct DimScreen: ViewModifier {
    @Environment(TasbihStore.self) private var store
    @Environment(\.scenePhase) private var scenePhase
    @State private var before: Double?

    func body(content: Content) -> some View {
        content
            .onChange(of: scenePhase, initial: true) {
                if scenePhase == .active { dim() } else { restore() }
            }
            .onDisappear(perform: restore)
    }

    /// SwiftUI has no way to set the brightness.
    private var screen: UIScreen? {
        UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }.first?.screen
    }

    private func dim() {
        guard before == nil, let screen else { return }
        before = Double(screen.brightness)
        screen.brightness = 0.01
        UIApplication.shared.isIdleTimerDisabled = true
    }

    private func restore() {
        guard let before else { return }
        screen?.brightness = before
        self.before = nil
        UIApplication.shared.isIdleTimerDisabled = store.settings.keepAwake
    }
}
