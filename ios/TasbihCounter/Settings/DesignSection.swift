import SwiftUI

struct DesignSection: View {
    @Binding var design: Design

    @Environment(\.palette) private var palette

    var body: some View {
        Section("Design") {
            Picker("Design", selection: $design) {
                ForEach(Design.allCases) { design in
                    VStack(alignment: .leading, spacing: 2) {
                        Text(design.label)
                            .font(.headline)
                        Text(design.detail)
                            .font(.subheadline)
                            .foregroundStyle(palette.mute)
                    }
                }
            }
            .pickerStyle(.inline)
            .labelsHidden()
        }
    }
}
