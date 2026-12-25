import SwiftUI

/// Gives everything inside it the colours of the beads, and the beads themselves.
struct ThemedView<Content: View>: View {
    let material: BeadMaterial
    @ViewBuilder let content: Content

    @Environment(\.colorScheme) private var colorScheme
    @State private var beads: BeadSet?

    private var palette: Palette { Palette(material: material, isDark: colorScheme == .dark) }

    var body: some View {
        let palette = palette
        content
            .environment(\.palette, palette)
            .environment(\.beads, beads)
            .foregroundStyle(palette.ink)
            .tint(palette.accent)
            .animation(Style.smooth, value: palette)
            .task(id: palette, loadBeads)
    }

    private func loadBeads() async {
        let painted = await BeadPainter.paint(material, isDark: colorScheme == .dark)
        if !Task.isCancelled { beads = painted }
    }
}
