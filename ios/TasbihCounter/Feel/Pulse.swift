/// A stretch of vibration: how long, and how hard from 0 to 1.
struct Pulse: Equatable {
    let duration: Double
    let level: Double

    /// The same patterns as on Android. Each pulse swells and falls instead of buzzing flat.
    static let set = make((20, 120), (70, 225), (25, 90), (95, 0), (20, 120), (70, 225), (25, 90))
    static let complete = make(
        (45, 110), (190, 255), (55, 100), (130, 0),
        (45, 110), (190, 255), (55, 100), (130, 0),
        (45, 110), (290, 255), (70, 130), (70, 60)
    )

    private static func make(_ steps: (Double, Double)...) -> [Pulse] {
        steps.map { Pulse(duration: $0.0 / 1000, level: $0.1 / 255) }
    }
}
