import SwiftUI

/// A plain colour that can be mixed, in sRGB from 0 to 1.
nonisolated struct RGB: Equatable, Sendable {
    var value: SIMD3<Float>

    init(_ hex: Int) {
        value = SIMD3(Float(hex >> 16 & 255), Float(hex >> 8 & 255), Float(hex & 255)) / 255
    }

    init(value: SIMD3<Float>) {
        self.value = value
    }

    static let white = RGB(0xFFFFFF)

    func mixed(with other: RGB, _ amount: Float) -> RGB {
        RGB(value: value + (other.value - value) * min(max(amount, 0), 1))
    }

    var color: Color {
        Color(red: Double(value.x), green: Double(value.y), blue: Double(value.z))
    }
}
