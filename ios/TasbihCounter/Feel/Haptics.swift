import CoreHaptics
import TasbihCore

/// Plays counting signals and small touches with Core Haptics. Players are built
/// ahead of time, so a count is felt in the same moment the finger lands.
final class Haptics {
    private(set) var isEnabled = true
    private var strength = Strength.medium
    private var engine: CHHapticEngine?
    private var signals: [Signal: any CHHapticPatternPlayer] = [:]
    private var touches: [Touch: any CHHapticPatternPlayer] = [:]
    private var signalEnds = ContinuousClock.now

    func start() {
        guard CHHapticEngine.capabilitiesForHardware().supportsHaptics else { return }
        do {
            let engine = try engine ?? makeEngine()
            self.engine = engine
            try engine.start()
            if signals.isEmpty { try buildPlayers(on: engine) }
        } catch {
            forgetEngine()
        }
    }

    func stop() {
        engine?.stop()
    }

    func apply(enabled: Bool, strength: Strength) {
        isEnabled = enabled
        guard strength != self.strength else { return }
        self.strength = strength
        if let engine { try? buildPlayers(on: engine) }
    }

    /// Ticks stay quiet until a set or complete signal has finished.
    func play(_ signal: Signal) {
        guard isEnabled else { return }
        let now = ContinuousClock.now
        if signal == .tick && now < signalEnds { return }
        signalEnds = switch signal {
        case .tick: now
        case .set: now + .seconds(Pulse.set.reduce(0) { $0 + $1.duration })
        case .complete: now + .seconds(Pulse.complete.reduce(0) { $0 + $1.duration })
        }
        start(signals[signal])
    }

    func play(_ touch: Touch) {
        guard isEnabled, ContinuousClock.now >= signalEnds else { return }
        start(touches[touch])
    }

    private func start(_ player: (any CHHapticPatternPlayer)?) {
        do {
            try player?.start(atTime: CHHapticTimeImmediate)
        } catch {
            // The system stopped the engine, for example after a phone call.
            start()
        }
    }

    private func makeEngine() throws -> CHHapticEngine {
        let engine = try CHHapticEngine()
        engine.playsHapticsOnly = true
        // Called on Core Haptics' own thread.
        engine.resetHandler = { @Sendable [weak self] in
            Task { @MainActor in self?.restart() }
        }
        return engine
    }

    private func restart() {
        forgetEngine()
        start()
    }

    private func forgetEngine() {
        engine = nil
        signals = [:]
        touches = [:]
    }

    private func buildPlayers(on engine: CHHapticEngine) throws {
        signals = [
            .tick: try engine.makePlayer(with: taps((0, 0.85, 0.55))),
            .set: try engine.makePlayer(with: pattern(Pulse.set)),
            .complete: try engine.makePlayer(with: pattern(Pulse.complete)),
        ]
        touches = [
            .select: try engine.makePlayer(with: taps((0, 0.55, 0.7))),
            .detent: try engine.makePlayer(with: taps((0, 0.4, 0.35))),
            .land: try engine.makePlayer(with: taps((0, 0.8, 0.4), (0.045, 0.4, 0.2), (0.1, 0.2, 0.15))),
            .undo: try engine.makePlayer(with: taps((0, 0.35, 0.2), (0.05, 0.65, 0.6))),
            .confirm: try engine.makePlayer(with: taps((0, 0.45, 0.4), (0.07, 1, 0.65))),
            .reject: try engine.makePlayer(with: taps((0, 0.6, 0.1), (0.09, 0.6, 0.1))),
        ]
    }

    /// Single taps, as time, intensity and sharpness.
    private func taps(_ taps: (Double, Double, Double)...) throws -> CHHapticPattern {
        try CHHapticPattern(events: taps.map { time, intensity, sharpness in
            CHHapticEvent(eventType: .hapticTransient, parameters: [
                CHHapticEventParameter(parameterID: .hapticIntensity, value: Float(intensity * strength.scale)),
                CHHapticEventParameter(parameterID: .hapticSharpness, value: Float(sharpness)),
            ], relativeTime: time)
        }, parameters: [])
    }

    /// One long vibration whose strength follows the pulses.
    private func pattern(_ pulses: [Pulse]) throws -> CHHapticPattern {
        // Signals have to survive cloth, so soft only takes a little off them.
        let scale = 0.55 + 0.45 * strength.scale
        var points: [CHHapticParameterCurve.ControlPoint] = []
        var time = 0.0
        for pulse in pulses {
            let level = Float(pulse.level * scale)
            points.append(.init(relativeTime: time, value: level))
            time += pulse.duration
            points.append(.init(relativeTime: time - 0.004, value: level))
        }
        let event = CHHapticEvent(eventType: .hapticContinuous, parameters: [
            CHHapticEventParameter(parameterID: .hapticIntensity, value: 1),
            CHHapticEventParameter(parameterID: .hapticSharpness, value: 0.35),
        ], relativeTime: 0, duration: time)
        // A curve holds at most 16 points, so long patterns need more than one.
        let curves = stride(from: 0, to: points.count, by: 16).map { start in
            let part = Array(points[start..<min(start + 16, points.count)])
            let origin = part[0].relativeTime
            return CHHapticParameterCurve(
                parameterID: .hapticIntensityControl,
                controlPoints: part.map { .init(relativeTime: $0.relativeTime - origin, value: $0.value) },
                relativeTime: origin
            )
        }
        return try CHHapticPattern(events: [event], parameterCurves: curves)
    }
}
