import SwiftUI

/// A handful of beads cut from the same material, no two alike.
nonisolated struct BeadSet: Sendable {
    let images: [CGImage]
    let shadow: CGImage

    /// Which of the beads sits at a place on the cord. Always the same one.
    static func variant(at index: Int, of count: Int) -> Int {
        let mixed = (index * 7 + index / 5) % count
        return mixed < 0 ? mixed + count : mixed
    }
}
