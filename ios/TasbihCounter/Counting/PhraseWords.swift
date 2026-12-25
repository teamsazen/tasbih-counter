import SwiftUI
import TasbihCore

/// The words being said. They move up and out when the dhikr goes on to the next phrase.
struct PhraseWords: View {
    let phrase: Phase
    let alignment: HorizontalAlignment

    @Environment(\.palette) private var palette
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        ZStack(alignment: Alignment(horizontal: alignment, vertical: .top)) {
            VStack(alignment: alignment, spacing: 4) {
                Text(phrase.arabic)
                    .font(Style.arabic(36))
                Text(phrase.latin)
                    .font(.headline)
                if !phrase.meaning.isEmpty {
                    Text(phrase.meaning)
                        .font(.subheadline)
                        .foregroundStyle(palette.mute)
                }
            }
            .multilineTextAlignment(alignment == .leading ? .leading : .center)
            .fixedSize(horizontal: false, vertical: true)
            .id(phrase)
            .transition(reduceMotion ? .opacity : .asymmetric(
                insertion: .offset(y: 24).combined(with: .opacity),
                removal: .offset(y: -24).combined(with: .opacity)
            ))
        }
        .animation(Style.smooth, value: phrase)
        .accessibilityElement(children: .combine)
    }
}
