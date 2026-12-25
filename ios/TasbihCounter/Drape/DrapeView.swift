import SwiftUI

/// The second design: there is no home. The app opens on the dhikr used last, with
/// the cord hanging between two hands, ready to count.
struct DrapeView: View {
    @Environment(TasbihStore.self) private var store
    @Environment(Hand.self) private var hand
    @Environment(\.palette) private var palette

    @State private var session: CountSession?

    var body: some View {
        ZStack {
            palette.ground.ignoresSafeArea()
            if let session {
                DrapeCounter(session: session, onChoose: show)
                    .id(session.id)
                    .transition(CoverTransition())
            }
        }
        .onAppear { show(store.current.id) }
    }

    private func show(_ id: Int) {
        guard session?.id != id else { return }
        withAnimation(Style.smooth) {
            session = CountSession(id: id, store: store, hand: hand)
        }
    }
}
