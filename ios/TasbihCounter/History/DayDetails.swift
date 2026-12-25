import SwiftUI

/// What was counted on one day, the most first.
struct DayDetails: View {
    let counts: [Int: Int]
    let isToday: Bool

    @Environment(TasbihStore.self) private var store
    @Environment(\.palette) private var palette

    var body: some View {
        let ids = counts.filter { $0.value > 0 }.sorted { ($0.value, $1.key) > ($1.value, $0.key) }.map(\.key)
        VStack(alignment: .leading, spacing: 12) {
            if ids.isEmpty {
                Text(isToday ? "Nothing yet today. One is enough to begin." : "Nothing counted this day.")
                    .foregroundStyle(palette.mute)
            }
            ForEach(ids, id: \.self) { id in
                LabeledContent(store.tasbih(id)?.name ?? "Removed") {
                    Text(counts[id] ?? 0, format: .number)
                        .font(.headline)
                        .foregroundStyle(palette.ink)
                }
            }
        }
        .modifier(CardStyle())
    }
}
