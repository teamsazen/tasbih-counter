import SwiftUI

struct RootView: View {
    @Environment(TasbihStore.self) private var store
    @Environment(Hand.self) private var hand
    @Environment(\.scenePhase) private var scenePhase

    var body: some View {
        ThemedView(material: store.settings.beads) {
            switch store.settings.design {
            case .strand: StrandView()
            case .drape: DrapeView()
            }
        }
        .preferredColorScheme(store.settings.theme.colorScheme)
        .onChange(of: scenePhase, initial: true, followScene)
        .onChange(of: store.settings) { hand.applySettings() }
        .onChange(of: store.settings.keepAwake, initial: true) {
            UIApplication.shared.isIdleTimerDisabled = store.settings.keepAwake
        }
    }

    private func followScene() {
        switch scenePhase {
        case .active: hand.haptics.start()
        case .background: hand.haptics.stop()
        default: break
        }
    }
}
