import SwiftUI

/// Teaches the three signals by hand before the first count.
struct WelcomeView: View {
    @Environment(TasbihStore.self) private var store
    @Environment(Hand.self) private var hand
    @Environment(\.palette) private var palette

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("A tasbih you don't have to look at")
                    .font(Style.title)
                Text("Your phone tells your hand where you are. Press each one and learn its feel.")
                    .foregroundStyle(palette.mute)
                VStack(spacing: 12) {
                    SignalList()
                }
                .modifier(CardStyle())
                .padding(.top, 16)
            }
            .padding(Style.margin)
            .padding(.top, 48)
        }
        .scrollBounceBehavior(.basedOnSize)
        .safeAreaInset(edge: .bottom) {
            Button(action: start) {
                Text("Start")
                    .font(.headline)
                    .foregroundStyle(palette.onAccent)
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(.glassProminent)
            .controlSize(.extraLarge)
            .padding(.horizontal, Style.margin)
            .padding(.bottom, 8)
        }
        .background(palette.ground)
    }

    private func start() {
        hand.haptics.play(Touch.confirm)
        store.settings.hasSeenWelcome = true
    }
}
