import SwiftUI

/// A vibration drawn the way it feels. A light runs along it while it plays.
@Animatable
struct SignalShape: View {
    @AnimatableIgnored let pulses: [Pulse]
    /// How much of it has been played, from 0 to 1.
    var played: Double

    @AnimatableIgnored @Environment(\.palette) private var palette

    var body: some View {
        Canvas { context, size in
            // Every shape shares one time scale, so long really looks long.
            let scale = size.width / 1.33
            let bar = 3.0
            let total = pulses.reduce(0) { $0 + $1.duration }
            for x in stride(from: 0, to: size.width - bar, by: bar * 1.8) {
                let time = x / scale
                var end = 0.0
                let level = pulses.first {
                    end += $0.duration
                    return time < end
                }?.level ?? 0
                let isLit = level > 0 && (played >= 1 || time <= played * total)
                let height = level > 0 ? size.height * (0.25 + 0.75 * level) : bar
                context.fill(
                    Path(roundedRect: CGRect(x: x, y: (size.height - height) / 2, width: bar, height: height), cornerRadius: bar / 2),
                    with: .color(isLit ? palette.accent : palette.line)
                )
            }
        }
        .accessibilityHidden(true)
    }
}
