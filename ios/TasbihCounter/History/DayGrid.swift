import SwiftUI
import TasbihCore

/// Five weeks of days. Each week is a cord, and its beads grow with the count.
/// Slide a finger across and each day clicks as it is passed.
struct DayGrid: View {
    private static let weeks = 5

    let days: [Int: [Int: Int]]
    let today: Int
    @Binding var selection: Int

    @Environment(Hand.self) private var hand
    @Environment(\.palette) private var palette
    @Environment(\.beads) private var beads
    @Environment(\.calendar) private var calendar

    /// The first day shown, always at the start of a week.
    private var first: Int {
        let weekday = calendar.component(.weekday, from: DayNumber.date(today, in: calendar))
        let passed = (weekday - calendar.firstWeekday + 7) % 7
        return today - passed - (Self.weeks - 1) * 7
    }

    var body: some View {
        let first = first
        let counts = days.mapValues { $0.values.reduce(0, +) }
        let most = Double(max(33, (first...today).map { counts[$0] ?? 0 }.max() ?? 0))
        VStack(spacing: 8) {
            HStack(spacing: 0) {
                ForEach(0..<7, id: \.self) { column in
                    Text(calendar.veryShortStandaloneWeekdaySymbols[(calendar.firstWeekday - 1 + column) % 7])
                        .font(.subheadline)
                        .foregroundStyle(palette.mute)
                        .frame(maxWidth: .infinity)
                }
            }
            .accessibilityHidden(true)
            GeometryReader { proxy in
                Canvas { context, size in
                    let brush = BeadBrush(beads, palette: palette, context: context)
                    let cell = size.width / 7
                    let line = size.height / Double(Self.weeks)
                    for week in 0..<Self.weeks {
                        let base = line * (Double(week) + 0.42)
                        func point(_ x: Double) -> CGPoint { CGPoint(x: x, y: base + 7 * sin(x / size.width * .pi)) }
                        var cord = Path()
                        cord.addLines((0...28).map { point(size.width * Double($0) / 28) })
                        context.stroke(cord, with: .color(palette.ink.opacity(0.4)), lineWidth: 2)
                        for column in 0..<7 {
                            let day = first + week * 7 + column
                            guard day <= today else { continue }
                            let center = point(cell * (Double(column) + 0.5))
                            let count = Double(counts[day] ?? 0)
                            if count == 0 {
                                context.fill(circle(center, 4), with: .color(palette.ink.opacity(0.55)))
                            } else {
                                brush.bead(day, at: center, diameter: 18 + 18 * min(1, (count / most).squareRoot()), in: context)
                            }
                            if day == selection { context.stroke(circle(center, 21), with: .color(palette.ink), lineWidth: 2) }
                        }
                    }
                }
                .contentShape(.rect)
                .gesture(
                    DragGesture(minimumDistance: 0)
                        .onChanged { pick($0.location, in: proxy.size, first: first) }
                )
            }
            .frame(height: 48 * Double(Self.weeks))
            .accessibilityElement()
            .accessibilityLabel("Calendar")
            .accessibilityValue("\(DayName(day: selection, today: today).text), \(counts[selection] ?? 0) counted")
            .accessibilityAdjustableAction { direction in
                switch direction {
                case .increment: selection = min(today, selection + 1)
                case .decrement: selection = max(first, selection - 1)
                @unknown default: break
                }
            }
        }
    }

    private func circle(_ center: CGPoint, _ radius: Double) -> Path {
        Path(ellipseIn: CGRect(x: center.x - radius, y: center.y - radius, width: radius * 2, height: radius * 2))
    }

    private func pick(_ point: CGPoint, in size: CGSize, first: Int) {
        let column = min(max(Int(point.x / size.width * 7), 0), 6)
        let row = min(max(Int(point.y / size.height * Double(Self.weeks)), 0), Self.weeks - 1)
        let day = min(first + row * 7 + column, today)
        guard day != selection else { return }
        hand.haptics.play(Touch.detent)
        selection = day
    }
}
