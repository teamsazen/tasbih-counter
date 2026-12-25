import Foundation
import Observation

/// A hanging tasbih in still air: a barely visible sway, and a swing when it is pushed.
@Observable
final class SwayMotion {
    /// In degrees.
    private(set) var lean = 0.0

    @ObservationIgnored var isCalm = false
    @ObservationIgnored private var spring = Spring1D(0, stiffness: 55, damping: 0.16)
    @ObservationIgnored private var time = 0.0
    @ObservationIgnored private let clock = FrameClock()

    init() {
        clock.onFrame = { [weak self] in self?.step($0) }
    }

    func start() {
        if !isCalm { clock.start() }
    }

    func stop() {
        clock.stop()
    }

    func push(_ speed: Double) {
        if !isCalm { spring.kick(speed) }
    }

    private func step(_ passed: Double) {
        time += passed
        spring.step(passed)
        lean = min(max(spring.value + 1.1 * sin(time * .pi / 2.6), -12), 12)
    }
}
