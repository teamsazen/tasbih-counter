import AppIntents
import SwiftUI
import WidgetKit

/// The count, with a bead to press. The rest opens the app.
struct SmallWidget: View {
    let tasbih: Tasbih
    let palette: Palette
    let beads: BeadSet?

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(alignment: .top) {
                Text(tasbih.position.count, format: .number.grouping(.never))
                    .font(Style.number(60))
                    .contentTransition(.numericText(value: Double(tasbih.position.count)))
                    .minimumScaleFactor(0.5)
                    .lineLimit(1)
                Spacer(minLength: 4)
                Button(intent: CountIntent()) {
                    if let image = beads?.images[BeadSet.variant(at: tasbih.total, of: beads?.images.count ?? 1)] {
                        Image(decorative: image, scale: 1)
                            .resizable()
                            .widgetAccentedRenderingMode(.desaturated)
                            .frame(width: 58, height: 58)
                            .shadow(color: .black.opacity(0.3), radius: 6, x: 3, y: 5)
                            .id(tasbih.total)
                            .transition(.push(from: .trailing))
                    } else {
                        Circle()
                            .fill(palette.bead)
                            .frame(width: 58, height: 58)
                    }
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Count")
            }
            Spacer(minLength: 0)
            Text(tasbih.phase.latin)
                .font(.headline)
                .lineLimit(2)
                .minimumScaleFactor(0.8)
            Text(tasbih.status)
                .font(.footnote)
                .foregroundStyle(palette.mute)
                .lineLimit(1)
        }
        .foregroundStyle(palette.ink)
        .padding(16)
    }
}
