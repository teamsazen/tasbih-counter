import SwiftUI
import WidgetKit

struct CountWidget: Widget {
    var body: some WidgetConfiguration {
        AppIntentConfiguration(kind: "count", intent: CountWidgetIntent.self, provider: CountProvider()) { entry in
            CountWidgetView(entry: entry)
        }
        .configurationDisplayName("Tasbih")
        .description("Count from your Home Screen, in the colour of your beads.")
        .supportedFamilies([.systemSmall, .accessoryCircular])
        .contentMarginsDisabled()
    }
}
