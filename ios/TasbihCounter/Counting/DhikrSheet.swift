import SwiftUI
import TasbihCore

/// Every dhikr one tap away: the common phrases first, then the other tasbihs.
struct DhikrSheet: View {
    let current: Tasbih
    let onChoose: (Int) -> Void

    @Environment(TasbihStore.self) private var store
    @Environment(Hand.self) private var hand
    @Environment(\.dismiss) private var dismiss
    @Environment(\.palette) private var palette

    var body: some View {
        let others = store.tasbihs.filter { tasbih in !Phrases.all.contains { tasbih.counts($0) } }
        NavigationStack {
            List {
                Section("Phrases") {
                    ForEach(Phrases.all, id: \.latin) { phrase in
                        DhikrRow(name: phrase.latin, arabic: phrase.arabic, isOn: current.counts(phrase)) { choose(phrase) }
                    }
                }
                Section("Tasbihs") {
                    ForEach(others) { tasbih in
                        DhikrRow(name: tasbih.name, detail: tasbih.targetLabel, isOn: tasbih.id == current.id) { choose(tasbih) }
                    }
                }
            }
            .scrollContentBackground(.hidden)
            .background(palette.ground)
            .navigationTitle("Dhikr")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Close", systemImage: "xmark") { dismiss() }
                }
            }
        }
        .foregroundStyle(palette.ink)
        .presentationDetents([.medium, .large])
    }

    private func choose(_ phrase: Phase) {
        finish(store.choose(phrase))
    }

    private func choose(_ tasbih: Tasbih) {
        store.choose(tasbih.id)
        finish(tasbih.id)
    }

    private func finish(_ id: Int) {
        hand.haptics.play(Touch.select)
        onChoose(id)
        dismiss()
    }
}
