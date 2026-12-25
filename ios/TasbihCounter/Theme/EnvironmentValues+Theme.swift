import SwiftUI

extension EnvironmentValues {
    @Entry var palette = Palette(material: .onyx, isDark: false)
    /// Nil for the moment it takes to shade them.
    @Entry var beads: BeadSet?
}
