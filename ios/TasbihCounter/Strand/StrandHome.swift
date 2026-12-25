import SwiftUI

/// Tasbihs hanging side by side.
struct StrandHome: View {
    let isCovered: Bool
    let words: Namespace.ID
    let onOpen: (Int) -> Void

    @Environment(TasbihStore.self) private var store
    @Environment(Hand.self) private var hand
    @Environment(\.palette) private var palette
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @Environment(\.scenePhase) private var scenePhase

    @State private var page: Int?
    @State private var sway = SwayMotion()
    @State private var isChoosing = false

    private var current: Tasbih { page.flatMap(store.tasbih) ?? store.current }

    var body: some View {
        let current = current
        ScrollView(.horizontal) {
            LazyHStack(spacing: 0) {
                ForEach(store.tasbihs) { tasbih in
                    StrandPage(tasbih: tasbih, sway: sway, words: words, hidesWords: isCovered && tasbih.id == current.id) {
                        isChoosing = true
                    }
                    .containerRelativeFrame([.horizontal, .vertical])
                }
            }
            .scrollTargetLayout()
        }
        .scrollTargetBehavior(.paging)
        .scrollIndicators(.hidden)
        .scrollPosition(id: $page)
        .onScrollGeometryChange(for: Double.self) { geometry in
            geometry.contentOffset.x / max(geometry.containerSize.width, 1)
        } action: { old, new in
            // Moving the rail throws the beads the other way.
            if abs(new - old) < 0.5 { sway.push((new - old) * 40) }
        }
        .ignoresSafeArea()
        .safeAreaInset(edge: .top) {
            TopBar(today: store.today)
        }
        .safeAreaInset(edge: .bottom) {
            Button(action: open) {
                Text(current.isInProgress ? "Continue" : "Begin")
                    .font(.headline)
                    .foregroundStyle(palette.onAccent)
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(.glassProminent)
            .controlSize(.extraLarge)
            .padding(.horizontal, Style.margin)
            .padding(.bottom, 8)
        }
        .onAppear { page = store.current.id }
        .onChange(of: page) { old, _ in
            if old != nil { hand.haptics.play(Touch.detent) }
        }
        .onChange(of: isResting, initial: true, rest)
        .sheet(isPresented: $isChoosing) {
            DhikrSheet(current: current, onChoose: go)
        }
    }

    /// Nobody can see the beads, so they don't have to move.
    private var isResting: Bool { isCovered || reduceMotion || scenePhase != .active }

    private func rest() {
        sway.isCalm = reduceMotion
        if isResting { sway.stop() } else { sway.start() }
    }

    private func open() {
        onOpen(current.id)
    }

    private func go(to id: Int) {
        withAnimation(Style.smooth) { page = id }
    }
}
