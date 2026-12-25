import WidgetKit

struct CountProvider: AppIntentTimelineProvider {
    func placeholder(in context: Context) -> CountEntry {
        CountEntry(date: .now, tasbih: Phrases.presets[0], material: .onyx, light: nil, dark: nil)
    }

    func snapshot(for configuration: CountWidgetIntent, in context: Context) async -> CountEntry {
        await entry()
    }

    func timeline(for configuration: CountWidgetIntent, in context: Context) async -> Timeline<CountEntry> {
        Timeline(entries: [await entry()], policy: .never)
    }

    private func entry() async -> CountEntry {
        let store = TasbihStore()
        let material = store.settings.beads
        // Only the onyx beads change with the theme.
        let light = await BeadPainter.paint(material, isDark: false)
        let dark = material == .onyx ? await BeadPainter.paint(material, isDark: true) : light
        return CountEntry(date: .now, tasbih: store.current, material: material, light: light, dark: dark)
    }
}
