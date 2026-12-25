import SwiftUI

/// A whole tasbih hanging from the top of the screen. It leans further at the
/// bottom than at the top, the way a loose cord does.
struct HangingLoop: View {
    /// The loop's place on screen, as a part of the height.
    static let middle = 0.36
    private static let half = 0.225

    let sway: SwayMotion

    @Environment(\.palette) private var palette
    @Environment(\.beads) private var beads

    var body: some View {
        let lean = sway.lean * .pi / 180
        Canvas { context, size in
            let unit = size.height * Self.half
            let middle = CGPoint(x: size.width / 2, y: size.height * Self.middle)
            let diameter = unit * 0.152
            let brush = BeadBrush(beads, palette: palette, context: context)

            func place(_ point: CGPoint) -> CGPoint {
                let down = point.y + 1
                let angle = lean * (0.35 + 0.375 * down)
                let x = point.x * cos(angle) - down * sin(angle)
                let y = point.x * sin(angle) + down * cos(angle)
                return CGPoint(x: middle.x + x * unit, y: middle.y + (y - 1) * unit)
            }

            let points = LoopShape.points.map(place)
            let knot = place(CGPoint(x: 0, y: 1.05))
            var cord = Path()
            cord.move(to: CGPoint(x: middle.x, y: 0))
            cord.addLine(to: CGPoint(x: middle.x, y: middle.y - unit))
            cord.addLines([knot] + points + [knot])
            context.stroke(cord, with: .color(palette.ink.opacity(0.5)), lineWidth: 2)

            tassel(from: knot, unit: unit, lean: lean, in: context)
            for (index, point) in points.enumerated() {
                brush.bead(index, at: point, diameter: diameter, in: context)
            }
            brush.bead(2, at: knot, diameter: diameter * 1.42, in: context)
            brush.collar(at: CGPoint(x: knot.x, y: knot.y + diameter * 0.76), width: diameter * 0.8, height: diameter * 0.24, in: context)
        }
    }

    private func tassel(from knot: CGPoint, unit: Double, lean: Double, in context: GraphicsContext) {
        let start = CGPoint(x: knot.x, y: knot.y + unit * 0.12)
        for thread in 0..<13 {
            let spread = Double(thread - 6) / 13
            let length = unit * (0.36 - 0.05 * abs(spread))
            var path = Path()
            path.move(to: CGPoint(x: start.x + spread * unit * 0.06, y: start.y))
            path.addLine(to: CGPoint(
                x: start.x + spread * unit * 0.2 - sin(lean * 1.6) * length,
                y: start.y + cos(lean * 1.6) * length
            ))
            let color = thread.isMultiple(of: 3) ? palette.ink : palette.bead
            context.stroke(path, with: .color(color.opacity(0.9)), style: StrokeStyle(lineWidth: 2.2, lineCap: .round))
        }
    }
}
