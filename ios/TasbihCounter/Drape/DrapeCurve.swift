import Foundation

/// The line of a cord held up at both sides, measured along its length from the lowest point.
struct DrapeCurve {
    /// Half the width of the screen and a little more, so the ends are out of sight.
    private let half: Double
    private let sag: Double
    private let low: CGPoint
    /// Length along the cord for evenly spaced steps to the side.
    private let lengths: [Double]
    private static let steps = 60

    init(low: CGPoint, half: Double, sag: Double) {
        self.low = low
        self.half = half
        self.sag = sag
        var lengths = [0.0]
        var last = CGPoint.zero
        for step in 1...Self.steps {
            let x = half * Double(step) / Double(Self.steps)
            let point = CGPoint(x: x, y: sag * (x / half) * (x / half))
            lengths.append(lengths[step - 1] + hypot(point.x - last.x, point.y - last.y))
            last = point
        }
        self.lengths = lengths
    }

    var length: Double { lengths[Self.steps] }

    /// The point `distance` along the cord, to the right when it is positive.
    func point(at distance: Double) -> CGPoint {
        let along = abs(distance)
        let x: Double
        if let step = lengths.firstIndex(where: { $0 >= along }), step > 0 {
            let part = (along - lengths[step - 1]) / (lengths[step] - lengths[step - 1])
            x = half * (Double(step - 1) + part) / Double(Self.steps)
        } else {
            x = along == 0 ? 0 : half + along - length
        }
        return CGPoint(x: low.x + (distance < 0 ? -x : x), y: low.y - sag * (x / half) * (x / half))
    }

    /// How steep the cord is there.
    func angle(at distance: Double) -> Double {
        let x = point(at: distance).x - low.x
        return -atan(2 * sag * x / (half * half))
    }
}
