import SwiftUI

/// The swipe back from the left edge. The screen stays under the finger, and where
/// the swipe was heading decides if it goes or comes back.
struct BackEdge: View {
    static let width = 24.0

    @Binding var pull: Double
    let onBack: () -> Void

    var body: some View {
        Color.clear
            .frame(width: Self.width)
            .contentShape(.rect)
            .gesture(
                DragGesture(minimumDistance: 8, coordinateSpace: .global)
                    .onChanged { pull = max(0, $0.translation.width) }
                    .onEnded(finish)
            )
            .accessibilityHidden(true)
    }

    private func finish(_ value: DragGesture.Value) {
        if value.predictedEndTranslation.width > 180 {
            withAnimation(Style.smooth) { pull = 480 }
            onBack()
        } else {
            withAnimation(Style.smooth) { pull = 0 }
        }
    }
}
