import SwiftUI

/// A black screen that counts. One finger counts, two undo, and holding leaves.
struct PocketView: View {
    private static let hold = 0.9

    let session: CountSession
    let onLeave: () -> Void

    @Environment(Hand.self) private var hand
    @State private var fingers: Set<SpatialEventCollection.Event.ID> = []
    @State private var most = 0
    @State private var isHolding = false
    @State private var holding: Task<Void, Never>?
    @State private var showsHints = true

    var body: some View {
        let tasbih = session.tasbih
        let drift = Double(tasbih.total)
        ZStack {
            Color.black
            // The dim number drifts a little so it never burns into the screen.
            CountNumber(slot: CountSlot(tasbih), size: 180)
                .opacity(0.34)
                .offset(x: sin(drift * 0.7) * 10, y: sin(drift * 0.43) * 18)
            Circle()
                .trim(from: 0, to: isHolding ? 1 : 0)
                .stroke(.white.opacity(0.5), style: StrokeStyle(lineWidth: 3, lineCap: .round))
                .rotationEffect(.degrees(-90))
                .frame(width: 280, height: 280)
                .animation(isHolding ? .linear(duration: Self.hold - 0.2).delay(0.2) : .easeOut(duration: 0.15), value: isHolding)
            VStack(spacing: 8) {
                Text("Tap anywhere to count")
                Text("Two fingers undo")
                Text("Hold to leave")
            }
            .foregroundStyle(.white.opacity(0.7))
            .opacity(showsHints ? 1 : 0)
            .frame(maxHeight: .infinity, alignment: .bottom)
            .padding(.bottom, 80)
        }
        .foregroundStyle(.white)
        .contentShape(.rect)
        .gesture(
            SpatialEventGesture()
                .onChanged(follow)
                .onEnded { _ in lift() }
        )
        .ignoresSafeArea()
        .statusBarHidden()
        .persistentSystemOverlays(.hidden)
        .modifier(DimScreen())
        .task(hideHints)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Pocket mode, \(tasbih.phase.latin)")
        .accessibilityValue(Text(tasbih.position.count, format: .number))
        .accessibilityAddTraits(.isButton)
        .accessibilityIdentifier("pocket")
        .accessibilityAction { session.count() }
        .accessibilityAction(named: "Undo") { session.undo() }
        .accessibilityAction(.escape, onLeave)
    }

    private func follow(_ events: SpatialEventCollection) {
        for event in events {
            if event.phase == .active {
                if fingers.insert(event.id).inserted { press() }
            } else {
                fingers.remove(event.id)
            }
        }
        if fingers.isEmpty { lift() }
    }

    private func press() {
        most = max(most, fingers.count)
        holding?.cancel()
        isHolding = fingers.count == 1
        guard isHolding else { return }
        holding = Task {
            try? await Task.sleep(for: .seconds(Self.hold))
            if !Task.isCancelled { leave() }
        }
    }

    /// Only the lift tells one finger from two, so that is when it counts.
    private func lift() {
        holding?.cancel()
        isHolding = false
        fingers = []
        switch most {
        case 0: break
        case 1: session.count()
        default: session.undo()
        }
        most = 0
    }

    private func leave() {
        most = 0
        isHolding = false
        hand.haptics.play(Touch.confirm)
        onLeave()
    }

    private func hideHints() async {
        try? await Task.sleep(for: .seconds(5))
        withAnimation(.easeOut(duration: 0.9)) { showsHints = false }
    }
}
