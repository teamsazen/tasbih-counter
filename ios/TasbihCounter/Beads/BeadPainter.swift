import CoreGraphics
import Foundation
import simd

/// Shades beads pixel by pixel: a lit sphere with a stone or wood pattern inside.
nonisolated enum BeadPainter {
    private static let size = 220
    private static let variants = 5

    // Light from the upper left, and the halfway vector towards the viewer.
    private static let light = SIMD3<Float>(-0.46, -0.62, 0.635)
    private static let half = SIMD3<Float>(-0.254, -0.343, 0.904)

    /// Runs away from the main thread and shades every bead at the same time.
    @concurrent
    static func paint(_ material: BeadMaterial, isDark: Bool) async -> BeadSet? {
        let stone = Stone.of(material, isDark: isDark)
        let offset = Float(BeadMaterial.allCases.firstIndex(of: material) ?? 0) * 31
        let images = await withTaskGroup(of: (Int, CGImage?).self) { group in
            for variant in 0..<variants {
                group.addTask { (variant, bead(stone, seed: 155 + offset + Float(variant) * 9.7)) }
            }
            return await group.reduce(into: [Int: CGImage]()) { $0[$1.0] = $1.1 }
        }
        guard images.count == variants, let shadow = shadow() else { return nil }
        return BeadSet(images: images.sorted { $0.key < $1.key }.map(\.value), shadow: shadow)
    }

    private static func bead(_ stone: Stone, seed: Float) -> CGImage? {
        let radius = Float(size) / 2 - 1.5
        let center = Float(size - 1) / 2
        return image { x, y in
            let nx = (Float(x) - center) / radius
            let ny = (Float(y) - center) / radius
            let distance = nx * nx + ny * ny
            let edge = min(max((1 - distance.squareRoot()) * radius + 0.5, 0), 1)
            guard edge > 0 else { return .zero }
            let normal = SIMD3(nx, ny, max(0, 1 - distance).squareRoot())

            let wrap = min(max(dot(normal, light) * 0.5 + 0.5, 0), 1)
            let rim = pow(1 - normal.z, 3)
            let flat = nx * light.x + ny * light.y
            let inside = pow(max(0, -flat), 1.6) * (0.35 + 0.65 * normal.z)
            let gloss = pow(max(0, dot(normal, half)), stone.gloss) * stone.shine
            // A soft window reflected on the upper left.
            let wx = nx * 0.8 - ny * 0.6 + 0.02
            let wy = nx * 0.6 + ny * 0.8 + 0.62
            let window = Noise.smooth(0.2, 0.12, abs(wx)) * Noise.smooth(0.13, 0.06, abs(wy)) * stone.shine * 0.35
            // The drilled hole, seen from the side.
            let hole = Noise.smooth(0.2, 0.05, abs(nx)) * Noise.smooth(0.86, 0.97, abs(ny)) * 0.5

            var color = stone.pattern(normal, seed).value * (0.26 + 0.92 * pow(wrap, 1.5)) * (1 - 0.42 * rim)
            color += stone.inner.value * stone.glow * inside
            color += rim * 0.10
            color = color * (1 - hole) + gloss + window
            return SIMD4(simd_clamp(color, .zero, .one) * edge, edge)
        }
    }

    private static func shadow() -> CGImage? {
        let center = Float(size - 1) / 2
        return image { x, y in
            let away = hypot(Float(x) - center, Float(y) - center) / center
            let a = min(max(1 - away, 0), 1)
            return SIMD4(0, 0, 0, a * a * (3 - 2 * a))
        }
    }

    /// Draws an image from premultiplied colours.
    private static func image(_ pixel: (Int, Int) -> SIMD4<Float>) -> CGImage? {
        var bytes = [UInt8](repeating: 0, count: size * size * 4)
        for y in 0..<size {
            for x in 0..<size {
                let color = pixel(x, y) * 255
                let start = (y * size + x) * 4
                for channel in 0..<4 { bytes[start + channel] = UInt8(color[channel]) }
            }
        }
        guard let provider = CGDataProvider(data: Data(bytes) as CFData), let space = CGColorSpace(name: CGColorSpace.sRGB) else { return nil }
        return CGImage(
            width: size, height: size, bitsPerComponent: 8, bitsPerPixel: 32, bytesPerRow: size * 4, space: space,
            bitmapInfo: CGBitmapInfo(rawValue: CGImageAlphaInfo.premultipliedLast.rawValue),
            provider: provider, decode: nil, shouldInterpolate: true, intent: .defaultIntent
        )
    }
}
