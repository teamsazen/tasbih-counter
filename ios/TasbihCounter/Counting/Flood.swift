import SwiftUI

/// A set sends one ring of light out from the thumb.
struct Flood: View {
    let motion: CordMotion
    let center: UnitPoint

    @Environment(\.palette) private var palette

    var body: some View {
        let t = motion.flood
        Canvas { context, size in
            guard t < 1 else { return }
            let radius = size.height * 0.95 * (1 - (1 - t) * (1 - t))
            let middle = CGPoint(x: size.width * center.x, y: size.height * center.y)
            context.opacity = 0.22 * (1 - t)
            context.fill(
                Path(ellipseIn: CGRect(x: middle.x - radius, y: middle.y - radius, width: radius * 2, height: radius * 2)),
                with: .color(palette.accent)
            )
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }
}
