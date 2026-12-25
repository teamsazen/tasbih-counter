import Foundation

/// How far the beads have run along the cord, counted in beads. The finger pulls
/// them one to one, and a spring carries them on when it lets go.
struct BeadFlow {
    private var place: Spring1D
    private var pull = 0.0
    private var total: Int

    init(total: Int) {
        self.total = total
        place = Spring1D(Double(total))
    }

    var value: Double { place.value + pull }
    var isResting: Bool { place.isResting && pull == 0 }

    mutating func follow(_ total: Int) {
        // A reset runs the beads back in one sweep instead of a snap.
        let isFar = abs(Double(total) - place.value) > 4
        self.total = total
        place.aim(Double(total), stiffness: isFar ? 45 : 520, damping: isFar ? 1 : 0.68)
    }

    /// Returns 1 or -1 when a bead has slipped past the thumb.
    mutating func drag(_ beads: Double) -> Int? {
        pull += beads
        return if pull >= 0.55 { 1 } else if pull <= -0.8 { -1 } else { nil }
    }

    /// Keeps the bead under the finger after it was counted or taken back.
    mutating func accept(_ step: Int) {
        pull -= Double(step)
        place.shift(by: Double(step))
    }

    /// Nothing left to take back, so the bead stays at the edge.
    mutating func refuse() {
        pull = min(max(pull, -0.8), 0.55)
    }

    mutating func release() {
        place.shift(by: pull)
        pull = 0
        place.aim(Double(total))
    }

    mutating func step(_ time: Double) {
        place.step(time)
    }
}
