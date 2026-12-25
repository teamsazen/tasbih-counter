import Foundation
import simd

/// How a bead's material looks from inside: its pattern, glow and polish.
nonisolated struct Stone: Sendable {
    let glow: Float
    let inner: RGB
    let gloss: Float
    let shine: Float
    let pattern: @Sendable (_ p: SIMD3<Float>, _ seed: Float) -> RGB

    static func of(_ material: BeadMaterial, isDark: Bool) -> Stone {
        switch material {
        case .onyx:
            isDark ? onyx(RGB(0xEDEDF0), vein: RGB(0x26262C), shine: 0.5) : onyx(RGB(0x17171C), vein: RGB(0xD9D2C6), shine: 1)
        case .jade:
            Stone(glow: 0.42, inner: RGB(0x8FE3B4), gloss: 70, shine: 0.85) { p, s in
                RGB(0x1E7F55).mixed(with: RGB(0x79C79D), pow(Noise.layered(p * 1.7 + [s, 0, 0]), 1.4))
            }
        case .amber:
            Stone(glow: 0.95, inner: RGB(0xFFB43A), gloss: 90, shine: 0.95) { p, s in
                let cloud = Noise.layered(p * 1.5 + [s, 0, s])
                let fleck = Noise.smooth(0.70, 0.80, Noise.layered(p * 6 + [s, 0, 0]))
                return RGB(0xB24A05).mixed(with: RGB(0xF09A1E), cloud).mixed(with: RGB(0xFFE09A), fleck * 0.55)
            }
        case .carnelian:
            Stone(glow: 0.7, inner: RGB(0xFF6A3A), gloss: 90, shine: 0.9) { p, s in
                let band = 0.5 + 0.5 * sin((p.y * 1.2 + p.x * 0.5 + Noise.layered(p + [s, 0, 0]) * 1.6) * 7 + s)
                return RGB(0x97200E).mixed(with: RGB(0xD84A26), band * 0.75)
            }
        case .turquoise:
            Stone(glow: 0.08, inner: RGB(0x9AF0EA), gloss: 45, shine: 0.6) { p, s in
                let vein = Noise.smooth(0.035, 0.008, abs(Noise.layered(p * 1.9 + [s, 0, s]) - 0.5))
                let stone = RGB(0x139A9C).mixed(with: RGB(0x4CC7C2), Noise.layered(p * 2.4 + [0, s, 0]))
                return stone.mixed(with: RGB(0x3F2A1C), vein * 0.8)
            }
        case .olive:
            Stone(glow: 0, inner: RGB(0), gloss: 16, shine: 0.22) { p, s in
                let warp = Noise.layered(p * [1.1, 0.5, 1.1] + [s, 0, 0]) * 1.3
                let ring = 0.5 + 0.5 * sin((hypot(p.x + 0.7, p.z - 0.3) + warp) * 16)
                let pore = Noise.layered(p * [11, 2.2, 11] + [s, 0, 0])
                return RGB(0x7E5126).mixed(with: RGB(0xD3A663), ring).mixed(with: RGB(0x55330F), Noise.smooth(0.62, 0.78, pore) * 0.5)
            }
        case .rose:
            Stone(glow: 0.5, inner: RGB(0xFFD9E2), gloss: 80, shine: 0.85) { p, s in
                RGB(0xD0708B).mixed(with: RGB(0xF7C6D2), pow(Noise.layered(p * 1.6 + [s, 0, 0]), 1.2))
            }
        case .lapis:
            Stone(glow: 0.1, inner: RGB(0x6F8DF2), gloss: 60, shine: 0.75) { p, s in
                let blue = RGB(0x142A8C).mixed(with: RGB(0x3E63D8), Noise.layered(p * 2.2 + [s, 0, 0]))
                let calcite = Noise.smooth(0.66, 0.8, Noise.layered(p * 2.8 + [0, s, 0]))
                let gold = Noise.smooth(0.72, 0.78, Noise.layered(p * 9 + [s, 0, 0]))
                return blue.mixed(with: RGB(0xB9C6EE), calcite * 0.5).mixed(with: RGB(0xE9C35B), gold)
            }
        }
    }

    /// One vein across a plain stone.
    private static func onyx(_ stone: RGB, vein: RGB, shine: Float) -> Stone {
        Stone(glow: 0, inner: RGB(0), gloss: 130, shine: shine) { p, s in
            let shift = ((s * 3.1).truncatingRemainder(dividingBy: 1) - 0.5) * 0.9
            let line = p.y * 0.92 + p.x * 0.38 + (Noise.layered(p + [s, 0, 0]) - 0.5) * 0.35 + shift
            return stone.mixed(with: vein, Noise.smooth(0.05, 0.02, abs(line)) * 0.85)
        }
    }
}
