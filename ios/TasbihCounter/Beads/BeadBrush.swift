import SwiftUI

/// Draws beads, collars and shadows into a canvas.
struct BeadBrush {
    private let beads: [GraphicsContext.ResolvedImage]
    private let shadow: GraphicsContext.ResolvedImage?
    private let palette: Palette

    private static let brass = RGB(0xC79A3E).color
    private static let brassLight = RGB(0xF3DC9A).color
    private static let brassDark = RGB(0x7D5A1B).color

    init(_ set: BeadSet?, palette: Palette, context: GraphicsContext) {
        self.palette = palette
        beads = set?.images.map { context.resolve(Image(decorative: $0, scale: 1)) } ?? []
        shadow = set.map { context.resolve(Image(decorative: $0.shadow, scale: 1)) }
    }

    func bead(_ index: Int, at center: CGPoint, diameter: Double, in context: GraphicsContext) {
        guard let shadow else {
            context.fill(Path(ellipseIn: square(center, diameter)), with: .color(palette.bead))
            return
        }
        var soft = context
        soft.opacity = palette.isDark ? 0.42 : 0.36
        soft.draw(shadow, in: square(CGPoint(x: center.x + diameter * 0.13, y: center.y + diameter * 0.2), diameter * 1.35))
        context.draw(beads[BeadSet.variant(at: index, of: beads.count)], in: square(center, diameter))
    }

    /// The brass collar that marks the end of a set, so the eye can find it too.
    func collar(at center: CGPoint, width: Double, height: Double, angle: Angle = .zero, in context: GraphicsContext) {
        var turned = context
        turned.translateBy(x: center.x, y: center.y)
        turned.rotate(by: angle)
        let body = CGRect(x: -width / 2, y: -height / 2, width: width, height: height)
        turned.fill(capsule(body.offsetBy(dx: 0, dy: height * 0.14)), with: .color(Self.brassDark))
        turned.fill(capsule(body), with: .color(Self.brass))
        turned.fill(capsule(CGRect(x: body.minX + width * 0.14, y: body.minY + height * 0.18, width: width * 0.4, height: height * 0.24)), with: .color(Self.brassLight))
    }

    private func capsule(_ rect: CGRect) -> Path {
        Path(roundedRect: rect, cornerRadius: rect.height / 2)
    }

    private func square(_ center: CGPoint, _ side: Double) -> CGRect {
        CGRect(x: center.x - side / 2, y: center.y - side / 2, width: side, height: side)
    }
}
