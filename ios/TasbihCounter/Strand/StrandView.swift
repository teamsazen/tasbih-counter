import SwiftUI

/// The first design: tasbihs hanging side by side, and a cord of beads to pull down.
struct StrandView: View {
    @Environment(TasbihStore.self) private var store
    @Environment(Hand.self) private var hand
    @Environment(\.palette) private var palette

    @State private var session: CountSession?
    @State private var pull = 0.0
    @Namespace private var words

    var body: some View {
        ZStack {
            StrandHome(isCovered: session != nil, words: words, onOpen: open)
                .accessibilityHidden(session != nil)
            if let session {
                StrandCounter(session: session, words: words, onBack: close)
                    .offset(x: pull)
                    .overlay(alignment: .leading) {
                        BackEdge(pull: $pull, onBack: close)
                    }
                    .transition(CoverTransition())
                    .zIndex(1)
            }
        }
        .background(palette.ground)
    }

    private func open(_ id: Int) {
        pull = 0
        hand.haptics.play(Touch.confirm)
        withAnimation(Style.smooth) {
            session = CountSession(id: id, store: store, hand: hand)
        }
    }

    private func close() {
        hand.haptics.play(Touch.select)
        withAnimation(Style.smooth) { session = nil }
    }
}
