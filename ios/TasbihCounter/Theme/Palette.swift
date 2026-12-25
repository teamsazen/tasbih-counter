import SwiftUI

/// There is no fixed palette. The whole screen takes the colour of the beads.
struct Palette: Equatable {
    let material: BeadMaterial
    let isDark: Bool
    let bead: Color
    let ground: Color
    let surface: Color
    let ink: Color
    let mute: Color
    let line: Color
    /// Fill for the main action and for progress.
    let accent: Color
    let onAccent: Color

    init(material: BeadMaterial, isDark: Bool) {
        self.material = material
        self.isDark = isDark
        let field: RGB
        let deep: RGB
        let stone: RGB
        switch material {
        case .onyx: (field, deep, stone) = (RGB(0xD3D4D8), RGB(0x131316), RGB(0x1E1E24))
        case .jade: (field, deep, stone) = (RGB(0xC4E3CC), RGB(0x0A2417), RGB(0x2F8F63))
        case .amber: (field, deep, stone) = (RGB(0xF9CF79), RGB(0x2A1503), RGB(0xD06A08))
        case .carnelian: (field, deep, stone) = (RGB(0xF6C3B1), RGB(0x2C0B07), RGB(0xB62C16))
        case .turquoise: (field, deep, stone) = (RGB(0xAEE0DE), RGB(0x052528), RGB(0x16A0A1))
        case .olive: (field, deep, stone) = (RGB(0xE2D3B2), RGB(0x211508), RGB(0x9C6B35))
        case .rose: (field, deep, stone) = (RGB(0xF7CAD5), RGB(0x2A0E17), RGB(0xDD7C96))
        case .lapis: (field, deep, stone) = (RGB(0xB9CAF4), RGB(0x0A1130), RGB(0x2443B4))
        }
        if isDark {
            let glow = field.mixed(with: .white, 0.25)
            bead = material == .onyx ? RGB(0xEDEDF0).color : stone.color
            ground = deep.color
            surface = deep.mixed(with: stone.mixed(with: field, 0.3), 0.16).color
            ink = glow.color
            mute = glow.mixed(with: deep, 0.32).color
            line = deep.mixed(with: field, 0.18).color
            accent = field.color
            onAccent = deep.color
        } else {
            bead = stone.color
            ground = field.color
            surface = field.mixed(with: .white, 0.42).color
            ink = deep.color
            mute = deep.mixed(with: field, 0.28).color
            line = field.mixed(with: deep, 0.14).color
            accent = deep.color
            onAccent = field.mixed(with: .white, 0.5).color
        }
    }
}
