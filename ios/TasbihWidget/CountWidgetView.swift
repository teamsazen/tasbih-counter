import SwiftUI
import WidgetKit

struct CountWidgetView: View {
    let entry: CountEntry

    @Environment(\.widgetFamily) private var family
    @Environment(\.colorScheme) private var colorScheme

    var body: some View {
        let isDark = colorScheme == .dark
        let palette = Palette(material: entry.material, isDark: isDark)
        Group {
            if family == .accessoryCircular {
                RoundWidget(tasbih: entry.tasbih)
            } else {
                SmallWidget(tasbih: entry.tasbih, palette: palette, beads: isDark ? entry.dark : entry.light)
            }
        }
        .containerBackground(palette.ground, for: .widget)
    }
}
