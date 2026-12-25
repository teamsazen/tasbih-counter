import SwiftUI
import TasbihCore

/// A cord hanging across the screen. The beads at the thumb are close, the ones
/// at the sides further away and smaller.
struct DrapeCord: View {
    static let thumb = UnitPoint(x: 0.5, y: 0.7)
    static let diameter = 78.0
    private static let gap = diameter * 1.5
    /// How many beads it takes to get noticeably smaller.
    private static let depth = 7.0

    let dhikr: Dhikr
    let motion: CordMotion

    @Environment(\.palette) private var palette
    @Environment(\.beads) private var beads

    var body: some View {
        let value = motion.value
        let swing = motion.swing
        let entered = motion.entered
        Canvas { context, size in
            // On the way in the cord is let down from above and settles into its curve.
            let drop = 1 - Self.settle(entered)
            let curve = DrapeCurve(
                low: CGPoint(x: size.width * Self.thumb.x + swing * 5, y: size.height * Self.thumb.y - size.height * 0.5 * drop + abs(swing) * 5),
                half: size.width * 0.56,
                sag: size.height * 0.19 * (1 - 0.6 * drop) + abs(swing) * 5
            )
            let brush = BeadBrush(beads, palette: palette, context: context)

            var cord = Path()
            cord.addLines(stride(from: -curve.length, through: curve.length, by: curve.length / 40).map(curve.point))
            context.stroke(cord, with: .color(palette.ink.opacity(0.55)), lineWidth: 2.5)

            // Far beads first, so the near ones lie over them.
            let reach = 9
            let nearest = Int(value.rounded())
            let indices = (max(0, nearest - reach)...(nearest + reach)).sorted { abs(Double($0) + 0.5 - value) > abs(Double($1) + 0.5 - value) }
            for index in indices {
                let distance = Double(index) - value
                let along = Self.offset(distance)
                guard abs(along) < curve.length + Self.diameter else { continue }
                let bead = Self.diameter * Self.scale(distance)
                brush.bead(index, at: curve.point(at: along), diameter: bead, in: context)

                let signal = Counter.signal(for: dhikr, at: index + 1)
                guard signal != .tick else { continue }
                let width = bead * (signal == .complete ? 0.86 : 0.62)
                for ring in 0..<(signal == .complete ? 2 : 1) {
                    let spot = along + bead / 2 + Double(ring) * bead * 0.12
                    brush.collar(
                        at: curve.point(at: spot), width: ring == 0 ? width : width * 0.6, height: bead * 0.11,
                        angle: .radians(curve.angle(at: spot) + .pi / 2), in: context
                    )
                }
            }
        }
        .accessibilityHidden(true)
    }

    private static func scale(_ distance: Double) -> Double {
        exp(-max(0, distance, -distance - 1) / depth)
    }

    /// Length along the cord from the thumb to a bead `distance` beads away from being counted.
    private static func offset(_ distance: Double) -> Double {
        // Adds up the shrinking beads in between.
        func length(_ beads: Double) -> Double { diameter * depth * (1 - exp(-beads / depth)) }
        if distance >= 0 { return gap / 2 + length(distance) }
        if distance <= -1 { return -gap / 2 - length(-distance - 1) }
        let t = -distance
        return gap / 2 - gap * t * t * (3 - 2 * t)
    }

    private static func settle(_ t: Double) -> Double {
        t >= 1 ? 1 : 1 - exp(-6 * t) * cos(7 * t) * (1 - t * t * t)
    }
}
