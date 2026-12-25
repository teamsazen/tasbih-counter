import SwiftUI
import TasbihCore

/// Makes the cord answer to what was counted.
struct CordReaction: ViewModifier {
    let session: CountSession
    let motion: CordMotion

    @Environment(Hand.self) private var hand
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    func body(content: Content) -> some View {
        content
            .onChange(of: reduceMotion, initial: true) { motion.isCalm = reduceMotion }
            .onChange(of: session.tasbih.total) { motion.follow(session.tasbih.total) }
            .onChange(of: session.beats, react)
            .onAppear(perform: motion.start)
            .onDisappear(perform: motion.stop)
            .task(landing)
    }

    /// Feel the beads arrive.
    private func landing() async {
        try? await Task.sleep(for: .milliseconds(300))
        if !Task.isCancelled { hand.haptics.play(Touch.land) }
    }

    private func react() {
        motion.nudge(session.beats.isMultiple(of: 2) ? 0.7 : -0.7)
        switch session.lastSignal {
        case .tick: break
        case .set:
            motion.nudge(1.6)
            motion.shine(for: 0.75)
        case .complete:
            motion.nudge(3)
            motion.shine(for: 1.3)
        }
    }
}
