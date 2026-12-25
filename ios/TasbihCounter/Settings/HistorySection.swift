import SwiftUI

/// Removed dhikr, and a clean start.
struct HistorySection: View {
    @Environment(TasbihStore.self) private var store
    @Environment(Hand.self) private var hand
    @State private var isAsking = false

    var body: some View {
        let removed = store.all.filter(\.isRemoved)
        if !removed.isEmpty {
            Section("Removed dhikr") {
                ForEach(removed) { tasbih in
                    LabeledContent(tasbih.name) {
                        Button("Bring Back") { bringBack(tasbih) }
                            .buttonStyle(.borderless)
                    }
                }
            }
        }
        Section {
            Button("Clear History", role: .destructive) { isAsking = true }
                .confirmationDialog("Clear every day you have counted?", isPresented: $isAsking, titleVisibility: .visible) {
                    Button("Clear History", role: .destructive, action: clear)
                } message: {
                    Text("This cannot be undone.")
                }
        }
    }

    private func bringBack(_ tasbih: Tasbih) {
        withAnimation { store.bringBack(tasbih.id) }
        hand.haptics.play(Touch.confirm)
    }

    private func clear() {
        store.clearHistory()
        hand.haptics.play(Touch.confirm)
    }
}
