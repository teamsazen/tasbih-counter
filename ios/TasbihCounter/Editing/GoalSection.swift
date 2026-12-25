import SwiftUI

struct GoalSection: View {
    @Binding var draft: DhikrDraft

    @Environment(\.palette) private var palette

    var body: some View {
        Section("Count") {
            Picker("Count", selection: $draft.goal) {
                ForEach(Goal.allCases) { Text($0.rawValue) }
            }
            .pickerStyle(.segmented)
            switch draft.goal {
            case .own:
                Stepper(value: $draft.ownTarget, in: 1...DhikrDraft.largest) {
                    TextField("Count", value: $draft.ownTarget, format: .number.grouping(.never))
                        .keyboardType(.numberPad)
                        .font(.headline)
                }
            case .free:
                Text("No end. You feel a signal every 33.")
                    .foregroundStyle(palette.mute)
            default:
                EmptyView()
            }
        }
    }
}
