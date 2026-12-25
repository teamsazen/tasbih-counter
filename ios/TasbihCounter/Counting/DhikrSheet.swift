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

    @State private var path: [DhikrDraft] = []
    @State private var detent = PresentationDetent.medium

    var body: some View {
        let others = store.tasbihs.filter { tasbih in !Phrases.all.contains { tasbih.counts($0) } }
        NavigationStack(path: $path) {
            List {
                Section("Phrases") {
                    ForEach(Phrases.all, id: \.latin) { phrase in
                        DhikrRow(name: phrase.latin, arabic: phrase.arabic, isOn: current.counts(phrase)) { choose(phrase) }
                    }
                }
                Section {
                    ForEach(others) { tasbih in
                        DhikrRow(name: tasbih.name, detail: tasbih.targetLabel, isOn: tasbih.id == current.id) { choose(tasbih) }
                            .swipeActions {
                                Button("Remove", systemImage: "trash", role: .destructive) { remove(tasbih) }
                                    .disabled(!store.canRemove)
                                Button("Edit", systemImage: "pencil") { edit(DhikrDraft(tasbih)) }
                                    .tint(.gray)
                            }
                            .contextMenu {
                                Button("Edit", systemImage: "pencil") { edit(DhikrDraft(tasbih)) }
                                Button("Remove", systemImage: "trash", role: .destructive) { remove(tasbih) }
                                    .disabled(!store.canRemove)
                            }
                    }
                } header: {
                    Text("Tasbihs")
                } footer: {
                    Text("Swipe left to edit or remove.")
                }
            }
            .scrollContentBackground(.hidden)
            .background(palette.ground)
            .navigationTitle("Dhikr")
            .navigationBarTitleDisplayMode(.inline)
            .navigationDestination(for: DhikrDraft.self) { EditView(draft: $0, onSave: save) }
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Close", systemImage: "xmark") { dismiss() }
                }
                ToolbarItem(placement: .primaryAction) {
                    Button("New Dhikr", systemImage: "plus") { edit(DhikrDraft()) }
                }
            }
        }
        .foregroundStyle(palette.ink)
        .presentationDetents([.medium, .large], selection: $detent)
    }

    private func choose(_ phrase: Phase) {
        finish(store.choose(phrase))
    }

    private func choose(_ tasbih: Tasbih) {
        store.choose(tasbih.id)
        finish(tasbih.id)
    }

    private func edit(_ draft: DhikrDraft) {
        detent = .large
        path = [draft]
    }

    private func save(_ draft: DhikrDraft) {
        if let id = draft.id {
            store.edit(id, name: draft.finalName, phases: draft.phases)
            hand.haptics.play(Touch.confirm)
            path = []
        } else {
            finish(store.add(name: draft.finalName, phases: draft.phases))
        }
    }

    private func remove(_ tasbih: Tasbih) {
        withAnimation { store.remove(tasbih.id) }
        hand.haptics.play(Touch.undo)
        if tasbih.id == current.id { onChoose(store.current.id) }
    }

    private func finish(_ id: Int) {
        hand.haptics.play(Touch.select)
        onChoose(id)
        dismiss()
    }
}
