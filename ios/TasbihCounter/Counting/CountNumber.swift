import SwiftUI

/// The big number. Between phrases the old one first reaches its target, then
/// leaves while a fresh zero arrives. It never holds up the next count.
struct CountNumber: View {
    let slot: CountSlot
    let size: Double

    @State private var shown: CountSlot
    @State private var arrival: Task<Void, Never>?

    init(slot: CountSlot, size: Double) {
        self.slot = slot
        self.size = size
        _shown = State(initialValue: slot)
    }

    var body: some View {
        ZStack {
            Text(shown.count, format: .number.grouping(.never))
                .contentTransition(.numericText(value: Double(shown.count)))
                .id(shown.stage)
                .transition(.blurReplace)
        }
        .font(Style.number(size))
        .monospacedDigit()
        .kerning(size * -0.02)
        .lineLimit(1)
        .minimumScaleFactor(0.4)
        .onChange(of: slot, move)
        .accessibilityHidden(true)
    }

    private func move(from old: CountSlot, to new: CountSlot) {
        arrival?.cancel()
        guard new.stage == old.stage + 1, let target = old.target, old.count < target else {
            withAnimation(.snappy(duration: 0.22)) { shown = new }
            return
        }
        withAnimation(.snappy(duration: 0.22)) { shown.count = target }
        arrival = Task {
            try? await Task.sleep(for: .milliseconds(420))
            if !Task.isCancelled { withAnimation(Style.smooth) { shown = new } }
        }
    }
}
