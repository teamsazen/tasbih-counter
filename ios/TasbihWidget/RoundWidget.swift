import AppIntents
import SwiftUI
import WidgetKit

/// The Lock Screen one. Touching it counts.
struct RoundWidget: View {
    let tasbih: Tasbih

    var body: some View {
        Button(intent: CountIntent()) {
            Gauge(value: tasbih.position.progress) {
                Text(tasbih.phase.latin)
            } currentValueLabel: {
                Text(tasbih.position.count, format: .number.grouping(.never))
            }
            .gaugeStyle(.accessoryCircularCapacity)
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Count \(tasbih.phase.latin)")
        .accessibilityValue(Text(tasbih.position.count, format: .number))
    }
}
