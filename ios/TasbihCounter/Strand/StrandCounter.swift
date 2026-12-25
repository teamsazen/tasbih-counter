import SwiftUI

/// The counter as a cord of beads. Tap anywhere, or put a thumb down and pull
/// beads through one after another.
struct StrandCounter: View {
    let session: CountSession
    let words: Namespace.ID
    let onBack: () -> Void

    @Environment(\.palette) private var palette
    @State private var motion: CordMotion

    init(session: CountSession, words: Namespace.ID, onBack: @escaping () -> Void) {
        self.session = session
        self.words = words
        self.onBack = onBack
        _motion = State(initialValue: CordMotion(total: session.tasbih.total))
    }

    var body: some View {
        let tasbih = session.tasbih
        let slot = CountSlot(tasbih)
        let isWide = max(slot.target ?? 100, slot.count) >= 100
        ZStack(alignment: .leading) {
            ZStack {
                palette.ground
                Flood(motion: motion, center: StrandCord.thumb)
                StrandCord(dhikr: tasbih.dhikr, motion: motion)
                // Beads fade before they reach the clock and the battery.
                LinearGradient(stops: [.init(color: palette.ground, location: 0.4), .init(color: palette.ground.opacity(0), location: 1)], startPoint: .top, endPoint: .bottom)
                    .frame(height: 130)
                    .frame(maxHeight: .infinity, alignment: .top)
                    .allowsHitTesting(false)
                CountSurface(session: session, motion: motion, travel: CGVector(dx: 0, dy: StrandCord.pitch), leadingEdge: BackEdge.width)
            }
            .ignoresSafeArea()

            VStack(alignment: .leading, spacing: 0) {
                Button("Back", systemImage: "chevron.left", action: onBack)
                    .labelStyle(.iconOnly)
                    .buttonStyle(.glass)
                    .buttonBorderShape(.circle)
                    .controlSize(.large)
                    .font(.headline)
                PhraseWords(phrase: tasbih.phase, alignment: .leading)
                    .matchedGeometryEffect(id: tasbih.id, in: words, properties: .position, anchor: .topLeading)
                    .containerRelativeFrame(.horizontal, alignment: .leading) { width, _ in width * 0.58 }
                    .padding(.top, 28)
                    .allowsHitTesting(false)
                Spacer()
                Group {
                    CountNumber(slot: slot, size: isWide ? 150 : 200)
                        .containerRelativeFrame(.horizontal, alignment: .leading) { width, _ in width * 0.6 }
                    TargetLine(tasbih: tasbih)
                    PhaseBars(tasbih: tasbih)
                        .containerRelativeFrame(.horizontal, alignment: .leading) { width, _ in width * 0.5 }
                        .padding(.top, 20)
                }
                .allowsHitTesting(false)
                CountControls(session: session)
                    .padding(.top, 32)
            }
            .padding(.horizontal, Style.margin)
            .padding(.vertical, 8)
        }
        .modifier(CordReaction(session: session, motion: motion))
    }
}
