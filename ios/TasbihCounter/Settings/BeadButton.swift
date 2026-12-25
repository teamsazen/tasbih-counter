import SwiftUI

struct BeadButton: View {
    let material: BeadMaterial
    let isDark: Bool
    let isOn: Bool
    let action: () -> Void

    @Environment(\.palette) private var palette
    @State private var beads: BeadSet?

    var body: some View {
        Button(action: action) {
            Canvas { context, size in
                BeadBrush(beads, palette: Palette(material: material, isDark: isDark), context: context)
                    .bead(0, at: CGPoint(x: size.width / 2, y: size.height / 2), diameter: 44, in: context)
            }
            .frame(width: 64, height: 64)
            .overlay {
                Circle()
                    .strokeBorder(palette.accent, lineWidth: 3)
                    .opacity(isOn ? 1 : 0)
                    .scaleEffect(isOn ? 1 : 0.8)
            }
            .animation(Style.smooth, value: isOn)
        }
        .buttonStyle(PressStyle())
        .accessibilityLabel(material.label)
        .accessibilityAddTraits(isOn ? .isSelected : [])
        .task(id: isDark) { beads = await BeadPainter.paint(material, isDark: isDark) }
    }
}
