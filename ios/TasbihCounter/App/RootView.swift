import SwiftUI
import WidgetKit

struct RootView: View {
    @Environment(TasbihStore.self) private var store
    @Environment(Hand.self) private var hand
    @Environment(\.scenePhase) private var scenePhase

    var body: some View {
        ThemedView(material: store.settings.beads) {
            ZStack {
                if store.settings.hasSeenWelcome {
                    DrapeView()
                        .transition(CoverTransition())
                } else {
                    WelcomeView()
                        .transition(CoverTransition())
                }
            }
            .animation(Style.smooth, value: store.settings.hasSeenWelcome)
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
        case .active:
            hand.haptics.start()
            Task { await store.reload() }
        case .background:
            hand.haptics.stop()
            Task {
                await store.finishSaving()
                WidgetCenter.shared.reloadAllTimelines()
            }
        default: break
        }
    }
}
