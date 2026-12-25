import SwiftUI

/// A finger on the counting surface.
struct Finger {
    let start: CGPoint
    private(set) var last: CGPoint
    /// Points a second, to the right.
    private(set) var speed = 0.0
    private var time: TimeInterval

    init(_ event: SpatialEventCollection.Event) {
        start = event.location
        last = event.location
        time = event.timestamp
    }

    /// Returns how far it went to the side since the last time.
    mutating func move(to event: SpatialEventCollection.Event) -> Double {
        let distance = event.location.x - last.x
        let passed = event.timestamp - time
        if passed > 0 {
            // Evens out the jumps between single touches.
            speed += (distance / passed - speed) * min(1, passed / 0.03)
            time = event.timestamp
        }
        last = event.location
        return distance
    }

    func distance(to point: CGPoint) -> Double {
        hypot(point.x - start.x, point.y - start.y)
    }
}
