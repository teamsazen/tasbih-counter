import SwiftUI

/// There is no home. The app opens on the dhikr used last, with
/// the cord hanging between two hands, ready to count.
struct DrapeView: View {
    @Environment(TasbihStore.self) private var store
    @Environment(Hand.self) private var hand
    @Environment(\.palette) private var palette

    @State private var session: CountSession?
    @State private var isInPocket = false

    var body: some View {
        ZStack {
            palette.ground.ignoresSafeArea()
            if let session {
                DrapeCounter(session: session, onChoose: show, onPocket: enterPocket)
                    .id(session.id)
                    .transition(CoverTransition())
                    .accessibilityHidden(isInPocket)
                if isInPocket {
                    PocketView(session: session, onLeave: leavePocket)
                        .transition(CoverTransition())
                        .zIndex(1)
                }
            }
        }
        .onAppear { show(store.current.id) }
    }

    private func enterPocket() {
        hand.haptics.play(Touch.confirm)
        withAnimation(Style.smooth) { isInPocket = true }
    }

    private func leavePocket() {
        withAnimation(Style.smooth) { isInPocket = false }
    }

    private func show(_ id: Int) {
        guard session?.id != id else { return }
        withAnimation(Style.smooth) {
            session = CountSession(id: id, store: store, hand: hand)
        }
    }
}
