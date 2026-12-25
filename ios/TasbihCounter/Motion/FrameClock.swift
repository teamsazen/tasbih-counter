import QuartzCore

/// Calls back once for every frame the display shows, up to 120 times a second.
final class FrameClock: NSObject {
    var onFrame: ((Double) -> Void)?
    private var link: CADisplayLink?
    private var last: Double?

    func start() {
        guard link == nil else { return }
        let link = CADisplayLink(target: self, selector: #selector(frame))
        link.preferredFrameRateRange = CAFrameRateRange(minimum: 60, maximum: 120, preferred: 120)
        link.add(to: .main, forMode: .common)
        self.link = link
    }

    /// The link holds on to the clock, so it has to be stopped to let it go.
    func stop() {
        link?.invalidate()
        link = nil
        last = nil
    }

    @objc private func frame(_ link: CADisplayLink) {
        let time = min(link.targetTimestamp - (last ?? link.timestamp), 0.05)
        last = link.targetTimestamp
        onFrame?(time)
    }
}
