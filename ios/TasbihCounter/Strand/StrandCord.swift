import SwiftUI
import TasbihCore

/// The cord seen up close: beads waiting above the thumb, counted ones resting below.
struct StrandCord: View {
    static let thumb = UnitPoint(x: 0.78, y: 0.56)
    static let diameter = 64.0
    static let pitch = diameter * 1.015
    private static let gap = diameter * 1.55

    let dhikr: Dhikr
    let motion: CordMotion

    @Environment(\.palette) private var palette
    @Environment(\.beads) private var beads

    var body: some View {
        let value = motion.value
        let sway = motion.swing * 22
        let entered = motion.entered
        let thumb = Self.thumb
        Canvas { context, size in
            let anchor = size.height * thumb.y
            let brush = BeadBrush(beads, palette: palette, context: context)

            func cordX(_ y: Double) -> Double {
                let t = min(max(y / size.height, -0.2), 1.2) * .pi
                return size.width * thumb.x + 9 * sin(t * 1.5 + 0.5) + sway * sin(t)
            }

            var cord = Path()
            cord.addLines(stride(from: -20, through: size.height + 24, by: 16).map { CGPoint(x: cordX($0), y: $0) })
            context.stroke(cord, with: .color(palette.ink.opacity(0.55)), lineWidth: 2.5)

            let first = max(0, Int(value - (size.height - anchor) / Self.pitch - 2))
            let last = Int(value + anchor / Self.pitch + 2)
            for index in (first...last).reversed() {
                let distance = Double(index) - value
                let y = anchor + Self.offset(distance) + fall(distance, entered: entered, height: size.height)
                guard y > -Self.diameter * 1.2, y < size.height + Self.diameter * 1.2 else { continue }
                let center = CGPoint(x: cordX(y), y: y)
                brush.bead(index, at: center, diameter: Self.diameter, in: context)

                let signal = Counter.signal(for: dhikr, at: index + 1)
                guard signal != .tick else { continue }
                let width = Self.diameter * (signal == .complete ? 0.86 : 0.62)
                let top = CGPoint(x: center.x, y: center.y - Self.diameter / 2)
                brush.collar(at: top, width: width, height: 7, in: context)
                if signal == .complete {
                    brush.collar(at: CGPoint(x: top.x, y: top.y - 7.7), width: width * 0.6, height: 7, in: context)
                }
            }
        }
        .accessibilityHidden(true)
    }

    /// From the thumb to a bead that is `distance` beads away from being counted.
    private static func offset(_ distance: Double) -> Double {
        if distance >= 0 { return -gap / 2 - distance * pitch }
        if distance <= -1 { return gap / 2 + (-distance - 1) * pitch }
        let t = -distance
        return -gap / 2 + gap * t * t * (3 - 2 * t)
    }

    /// Waiting beads drop in from above, the lowest one first.
    private func fall(_ distance: Double, entered: Double, height: Double) -> Double {
        guard entered < 1 else { return 0 }
        guard distance >= -1 else { return height * 0.4 * (1 - landing(entered)) }
        let order = min(max((distance + 1) / 9, 0), 1) * 0.45
        return -height * 0.8 * (1 - landing((entered - order) / 0.55))
    }

    /// Falls, bumps the bead below and comes to rest at exactly 1.
    private func landing(_ t: Double) -> Double {
        if t <= 0 { return 0 }
        if t >= 1 { return 1 }
        return 1 - exp(-6.5 * t) * cos(8.5 * t) * (1 - t * t * t)
    }
}
