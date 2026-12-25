import Observation

/// Everything that moves on a cord of beads while counting.
@Observable
final class CordMotion {
    /// The running total as the beads show it, with parts of a bead in between.
    private(set) var value: Double
    /// How far the cord is swung or stretched. It rests at 0.
    private(set) var swing = 0.0
    /// The beads' way in, from 0 to 1.
    private(set) var entered = 0.0
    /// The light that runs out from the thumb at the end of a set, from 0 to 1.
    private(set) var flood = 1.0

    @ObservationIgnored var isCalm = false {
        didSet { if isCalm { entered = 1 } }
    }
    @ObservationIgnored private var flow: BeadFlow
    @ObservationIgnored private var spring = Spring1D(0, stiffness: 90, damping: 0.2)
    @ObservationIgnored private var floodLength = 0.75
    @ObservationIgnored private let clock = FrameClock()

    init(total: Int) {
        flow = BeadFlow(total: total)
        value = Double(total)
        clock.onFrame = { [weak self] in self?.step($0) }
    }

    func start() {
        clock.start()
    }

    func stop() {
        clock.stop()
    }

    func follow(_ total: Int) {
        flow.follow(total)
        clock.start()
    }

    func grab() {
        flow.grab()
    }

    /// Moves the bead with the finger. Returns 1 or -1 when it slips past the thumb,
    /// and 0 when there is none to take back.
    func drag(_ beads: Double) -> Int? {
        let step = flow.drag(beads)
        value = flow.value
        return step
    }

    func release(velocity: Double) -> Int? {
        let step = flow.release(velocity: velocity)
        clock.start()
        return step
    }

    func cancel() {
        flow.cancel()
        clock.start()
    }

    func nudge(_ force: Double) {
        guard !isCalm else { return }
        spring.kick(force * 5)
        clock.start()
    }

    func shine(for length: Double) {
        guard !isCalm else { return }
        flood = 0
        floodLength = length
        clock.start()
    }

    private func step(_ time: Double) {
        flow.step(time)
        spring.step(time)
        value = flow.value
        swing = spring.value
        if entered < 1 { entered = min(entered + time / 0.95, 1) }
        if flood < 1 { flood = min(flood + time / floodLength, 1) }
        if flow.isResting && spring.isResting && entered == 1 && flood == 1 { clock.stop() }
    }
}
