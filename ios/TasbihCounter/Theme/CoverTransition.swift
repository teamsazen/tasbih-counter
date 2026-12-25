import SwiftUI

/// A fade that lets touches through while it leaves, so what is behind can be used right away.
struct CoverTransition: Transition {
    func body(content: Content, phase: TransitionPhase) -> some View {
        content
            .opacity(phase.isIdentity ? 1 : 0)
            .allowsHitTesting(phase != .didDisappear)
    }
}
