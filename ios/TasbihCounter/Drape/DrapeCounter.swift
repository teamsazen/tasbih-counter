import SwiftUI

/// Beads come along the cord from the right, pass the thumb at its lowest point
/// and rest on the left. The number sits in the bowl of the cord.
struct DrapeCounter: View {
    let session: CountSession
    let onChoose: (Int) -> Void
    let onPocket: () -> Void

    @Environment(TasbihStore.self) private var store
    @Environment(\.palette) private var palette
    @State private var motion: CordMotion
    @State private var isChoosing = false

    init(session: CountSession, onChoose: @escaping (Int) -> Void, onPocket: @escaping () -> Void) {
        self.session = session
        self.onChoose = onChoose
        self.onPocket = onPocket
        _motion = State(initialValue: CordMotion(total: session.tasbih.total))
    }

    var body: some View {
        let tasbih = session.tasbih
        let slot = CountSlot(tasbih)
        ZStack {
            ZStack {
                Flood(motion: motion, center: DrapeCord.thumb)
                DrapeCord(dhikr: tasbih.dhikr, motion: motion)
                CountSurface(session: session, motion: motion)
            }
            .ignoresSafeArea()

            VStack(spacing: 0) {
                TopBar(today: store.today)
                Button { isChoosing = true } label: {
                    VStack(spacing: 8) {
                        PhraseWords(phrase: tasbih.phase)
                        Image(systemName: "chevron.down")
                            .bold()
                            .foregroundStyle(palette.mute)
                            .accessibilityHidden(true)
                    }
                    .padding(.horizontal, Style.margin)
                    .contentShape(.rect)
                }
                .buttonStyle(PressStyle())
                .accessibilityHint("Changes the dhikr")
                .accessibilityIdentifier("change-dhikr")
                .padding(.top, 12)
                VStack(spacing: 0) {
                    CountNumber(slot: slot, size: 168)
                        .frame(maxWidth: .infinity)
                    TargetLine(tasbih: tasbih)
                }
                .containerRelativeFrame(.horizontal) { width, _ in width * 0.7 }
                .allowsHitTesting(false)
                .padding(.top, 8)
                Spacer()
                PhaseBars(tasbih: tasbih)
                    .containerRelativeFrame(.horizontal) { width, _ in width * 0.5 }
                    .allowsHitTesting(false)
                CountControls(session: session, onPocket: onPocket)
                    .padding(.top, 24)
                    .padding(.bottom, 8)
            }
        }
        .modifier(CordReaction(session: session, motion: motion))
        .sheet(isPresented: $isChoosing) {
            DhikrSheet(current: tasbih, onChoose: onChoose)
        }
    }
}
