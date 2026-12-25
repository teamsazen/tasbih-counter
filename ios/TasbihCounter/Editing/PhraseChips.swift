import SwiftUI
import TasbihCore

/// The ready phrases, to start from.
struct PhraseChips: View {
    @Binding var draft: DhikrDraft

    @Environment(\.palette) private var palette

    var body: some View {
        ScrollView(.horizontal) {
            HStack(spacing: 8) {
                ForEach(Phrases.all, id: \.latin) { phrase in
                    let isOn = draft.arabic == phrase.arabic
                    Button(phrase.latin) { draft.use(phrase) }
                        .buttonStyle(.plain)
                        .font(.subheadline)
                        .foregroundStyle(isOn ? palette.onAccent : palette.ink)
                        .padding(.horizontal, 16)
                        .frame(minHeight: 44)
                        .background(isOn ? palette.accent : palette.ground, in: .capsule)
                        .accessibilityAddTraits(isOn ? .isSelected : [])
                }
            }
            .padding(.horizontal, 20)
        }
        .scrollIndicators(.hidden)
        .listRowInsets(EdgeInsets(top: 12, leading: 0, bottom: 12, trailing: 0))
    }
}
