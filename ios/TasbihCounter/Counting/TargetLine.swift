import SwiftUI

/// What the number is counting towards, and the rounds behind it.
struct TargetLine: View {
    let tasbih: Tasbih

    @Environment(\.palette) private var palette

    var body: some View {
        let position = tasbih.position
        HStack(spacing: 8) {
            if let target = position.target {
                Text("of \(target)")
            } else {
                Text("Free count")
            }
            if position.rounds > 0 {
                Text("·")
                Text(position.isComplete ? "Round complete" : "\(position.rounds) \(position.rounds == 1 ? "round" : "rounds")")
            }
        }
        .font(.headline)
        .foregroundStyle(palette.mute)
        .contentTransition(.opacity)
        .animation(Style.smooth, value: position.isComplete)
        .accessibilityElement(children: .combine)
    }
}
