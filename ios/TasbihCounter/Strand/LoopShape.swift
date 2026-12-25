import Foundation

/// Where 33 beads sit on a hanging loop, in a box where the loop is 2 tall.
enum LoopShape {
    static let count = 33

    static let points: [CGPoint] = {
        let dense = (0...2000).map { point(at: -.pi + 2 * .pi * Double($0) / 2000) }
        let lengths = zip(dense, dense.dropFirst()).map { hypot($1.x - $0.x, $1.y - $0.y) }
        let pitch = lengths.reduce(0, +) / Double(count + 1)
        var points: [CGPoint] = []
        var travelled = 0.0
        for (length, point) in zip(lengths, dense.dropFirst()) {
            travelled += length
            if travelled >= pitch * Double(points.count + 1), points.count < count { points.append(point) }
        }
        return points
    }()

    /// A teardrop: round where it hangs, pinched where the ends meet.
    private static func point(at t: Double) -> CGPoint {
        CGPoint(x: 0.74 * sin(t) * pow(abs(cos(t / 2)), 0.55), y: -cos(t))
    }
}
