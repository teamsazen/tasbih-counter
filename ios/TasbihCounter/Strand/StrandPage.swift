import SwiftUI

/// One hanging tasbih with its words in the middle and its name below.
struct StrandPage: View {
    let tasbih: Tasbih
    let sway: SwayMotion
    let words: Namespace.ID
    let hidesWords: Bool
    let onChange: () -> Void

    @Environment(Hand.self) private var hand
    @Environment(\.palette) private var palette

    var body: some View {
        GeometryReader { proxy in
            let size = proxy.size
            HangingLoop(sway: sway)
                .contentShape(.rect)
                .onTapGesture { push(at: $0, in: size) }
                .accessibilityHidden(true)

            Button(action: onChange) {
                VStack(spacing: 8) {
                    if hidesWords {
                        Color.clear.frame(height: 60)
                    } else {
                        Text(tasbih.phase.arabic)
                            .font(Style.arabic(36))
                            .multilineTextAlignment(.center)
                            .lineLimit(3)
                            .minimumScaleFactor(0.6)
                            .matchedGeometryEffect(id: tasbih.id, in: words, properties: .position, anchor: .topLeading)
                    }
                    Image(systemName: "chevron.down")
                        .bold()
                        .foregroundStyle(palette.mute)
                }
                .padding(.vertical, 24)
                .frame(width: size.width * 0.5)
                .contentShape(.rect)
            }
            .buttonStyle(PressStyle())
            .accessibilityLabel("Change dhikr")
            .accessibilityValue(tasbih.phase.latin)
            .position(x: size.width / 2, y: size.height * (HangingLoop.middle - 0.01))

            VStack(spacing: 4) {
                Text(tasbih.name)
                    .font(Style.title)
                Text(tasbih.status)
                    .foregroundStyle(palette.mute)
            }
            .multilineTextAlignment(.center)
            .padding(.horizontal, Style.margin)
            .frame(maxWidth: .infinity)
            .accessibilityElement(children: .combine)
            .position(x: size.width / 2, y: size.height * 0.785)
        }
    }

    private func push(at point: CGPoint, in size: CGSize) {
        hand.haptics.play(Touch.land)
        sway.push(point.x < size.width / 2 ? -22 : 22)
    }
}
