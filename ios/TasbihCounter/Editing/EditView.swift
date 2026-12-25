import SwiftUI

/// Makes or changes a dhikr.
struct EditView: View {
    let onSave: (DhikrDraft) -> Void

    @State private var draft: DhikrDraft
    @Environment(\.palette) private var palette

    init(draft: DhikrDraft, onSave: @escaping (DhikrDraft) -> Void) {
        self.onSave = onSave
        _draft = State(initialValue: draft)
    }

    var body: some View {
        Form {
            Group {
                if draft.fixedPhases == nil {
                    Section("Words") {
                        PhraseChips(draft: $draft)
                        TextField("Arabic", text: $draft.arabic, axis: .vertical)
                            .font(Style.arabic(26))
                        TextField("Transliteration", text: $draft.latin)
                        TextField("Meaning, if you like", text: $draft.meaning, axis: .vertical)
                    }
                    GoalSection(draft: $draft)
                }
                Section("Name") {
                    TextField(draft.latin.isEmpty ? "After Fajr" : draft.latin, text: $draft.name)
                }
            }
            .listRowBackground(palette.surface)
        }
        .scrollContentBackground(.hidden)
        .scrollDismissesKeyboard(.interactively)
        .background(palette.ground)
        .animation(Style.smooth, value: draft.goal)
        .navigationTitle(draft.id == nil ? "New Dhikr" : "Edit")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .confirmationAction) {
                Button("Save", action: save)
                    .disabled(!draft.isValid)
            }
        }
    }

    private func save() {
        onSave(draft)
    }
}
