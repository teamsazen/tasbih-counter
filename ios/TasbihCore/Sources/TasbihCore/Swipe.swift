/// One swipe moves one bead, however far or fast the finger goes. The bead stays
/// under the finger, and slips past the thumb halfway.
public struct Swipe: Sendable {
    /// Half a bead of travel takes it past the thumb.
    private static let edge = 0.5
    /// How long a flick would have gone on, in seconds.
    private static let glide = 0.12

    private let canGoBack: Bool
    private var travel = 0.0
    /// The bead this swipe moved: 1, -1, or 0 when there was none to take back.
    public private(set) var step: Int?

    public init(canGoBack: Bool) {
        self.canGoBack = canGoBack
    }

    /// How far the beads have moved since the swipe began, in beads.
    public var shown: Double {
        let low = canGoBack && step != 1 ? -1.0 : 0
        let high = step == -1 ? 0.0 : 1
        if travel > high { return high + Self.resist(travel - high) }
        if travel < low { return low - Self.resist(low - travel) }
        return travel
    }

    /// Follows the finger. Returns the step at the moment the bead slips past, once in a swipe.
    public mutating func move(by beads: Double) -> Int? {
        travel += beads
        return settle(at: travel)
    }

    /// A short flick counts too, if that is where it was going.
    public mutating func lift(velocity: Double) -> Int? {
        settle(at: travel + velocity * Self.glide)
    }

    private mutating func settle(at place: Double) -> Int? {
        guard step == nil, abs(place) >= Self.edge, place * travel > 0 else { return nil }
        let new = place > 0 ? 1 : canGoBack ? -1 : 0
        step = new
        return new
    }

    /// Gives less and less, up to a third of a bead.
    private static func resist(_ over: Double) -> Double {
        over / (1 + 3 * over)
    }
}
