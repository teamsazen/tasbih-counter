import SwiftUI

struct StatCard: View {
    let value: Int
    let label: String

    @Environment(\.palette) private var palette

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(value, format: .number)
                .font(Style.title)
            Text(label)
                .font(.subheadline)
                .foregroundStyle(palette.mute)
        }
        .modifier(CardStyle())
        .accessibilityElement(children: .combine)
    }
}
