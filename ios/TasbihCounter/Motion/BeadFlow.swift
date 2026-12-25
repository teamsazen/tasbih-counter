import TasbihCore

/// How far the beads have run along the cord, counted in beads. A swipe holds one
/// of them, and a spring carries it on when the finger lets go.
struct BeadFlow {
    private var place: Spring1D
    private var swipe: Swipe?
    private var total: Int

    init(total: Int) {
        self.total = total
        place = Spring1D(Double(total))
    }

    private var pull: Double {
        swipe.map { $0.shown - Double($0.step ?? 0) } ?? 0
    }

    var value: Double { place.value + pull }
    var isResting: Bool { place.isResting && swipe == nil }

    mutating func follow(_ total: Int) {
        // A reset runs the beads back in one sweep instead of a snap.
        let isFar = abs(Double(total) - place.value) > 4
        self.total = total
        place.aim(Double(total), stiffness: isFar ? 45 : 520, damping: isFar ? 1 : 0.68)
    }

    mutating func grab() {
        swipe = Swipe(canGoBack: total > 0)
    }

    /// Returns the step to take when the bead slips past the thumb.
    mutating func drag(_ beads: Double) -> Int? {
        accept(swipe?.move(by: beads))
    }

    /// Lets the bead go at the finger's speed, in beads a second.
    mutating func release(velocity: Double) -> Int? {
        let step = accept(swipe?.lift(velocity: velocity))
        place.shift(by: pull)
        swipe = nil
        place.kick(min(max(velocity, -12), 12))
        return step
    }

    mutating func cancel() {
        place.shift(by: pull)
        swipe = nil
    }

    mutating func step(_ time: Double) {
        place.step(time)
    }

    /// The total is about to follow, so the beads already stand one further.
    private mutating func accept(_ step: Int?) -> Int? {
        if let step {
            place.shift(by: Double(step))
            total += step
            place.aim(Double(total))
        }
        return step
    }
}
