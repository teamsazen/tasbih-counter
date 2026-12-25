import SwiftUI

/// One bar per phrase, so you can see which of the three you are on. A free count has none.
struct PhaseBars: View {
    let tasbih: Tasbih

    @Environment(\.palette) private var palette

    var body: some View {
        let position = tasbih.position
        HStack(spacing: 6) {
            ForEach(0..<tasbih.dhikr.phases.count, id: \.self) { index in
                let part = index < position.phase ? 1 : index == position.phase ? position.progress : 0
                Capsule()
                    .fill(palette.line)
                    .overlay {
                        Capsule()
                            .fill(palette.accent)
                            .scaleEffect(x: part, anchor: .leading)
                    }
                    .clipShape(.capsule)
            }
        }
        .frame(height: 6)
        .opacity(tasbih.dhikr.round == nil ? 0 : 1)
        .animation(Style.smooth, value: position)
        .accessibilityHidden(true)
    }
}
