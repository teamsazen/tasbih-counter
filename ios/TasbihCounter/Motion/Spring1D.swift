import Foundation

/// A weight on a spring that can be moved, kicked and sent somewhere else at any
/// moment. It always goes on from where it is and as fast as it was going.
struct Spring1D {
    private(set) var value: Double
    private var velocity = 0.0
    private var goal: Double
    private var stiffness: Double
    private var damping: Double

    init(_ start: Double, stiffness: Double = 520, damping: Double = 0.68) {
        value = start
        goal = start
        self.stiffness = stiffness
        self.damping = damping
    }

    var isResting: Bool { abs(value - goal) < 0.001 && abs(velocity) < 0.02 }

    mutating func aim(_ target: Double, stiffness: Double? = nil, damping: Double? = nil) {
        goal = target
        self.stiffness = stiffness ?? self.stiffness
        self.damping = damping ?? self.damping
    }

    /// Moves the weight without touching its speed or its goal.
    mutating func shift(by distance: Double) {
        value += distance
    }

    mutating func kick(_ speed: Double) {
        velocity += speed
    }

    mutating func step(_ time: Double) {
        guard !isResting else {
            value = goal
            velocity = 0
            return
        }
        var left = time
        while left > 0 {
            let dt = min(left, 1 / 480)
            velocity += (-stiffness * (value - goal) - 2 * damping * stiffness.squareRoot() * velocity) * dt
            value += velocity * dt
            left -= dt
        }
    }
}
