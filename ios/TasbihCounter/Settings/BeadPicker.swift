import SwiftUI

/// The materials as beads to pick up. The whole app changes with them.
struct BeadPicker: View {
    @Binding var selection: BeadMaterial

    @Environment(\.colorScheme) private var colorScheme

    var body: some View {
        LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 4), spacing: 12) {
            ForEach(BeadMaterial.allCases) { material in
                BeadButton(material: material, isDark: colorScheme == .dark, isOn: material == selection) {
                    selection = material
                }
            }
        }
        .padding(.vertical, 8)
    }
}
