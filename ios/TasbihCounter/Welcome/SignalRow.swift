import SwiftUI
import TasbihCore

struct SignalRow: View {
    let signal: Signal

    @Environment(Hand.self) private var hand
    @State private var played = 1.0

    var body: some View {
        Button(action: play) {
            HStack(spacing: 12) {
                Text(signal.label)
                    .frame(width: 128, alignment: .leading)
                SignalShape(pulses: signal.pulses, played: played)
                    .frame(height: 32)
            }
            .frame(minHeight: 44)
            .contentShape(.rect)
        }
        .buttonStyle(PressStyle())
        .accessibilityHint("Plays the vibration")
    }

    private func play() {
        hand.preview(signal)
        let length = signal.pulses.reduce(0) { $0 + $1.duration }
        played = 0
        withAnimation(.linear(duration: max(length, 0.16))) { played = 1 }
    }
}
