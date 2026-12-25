import TasbihCore

extension Signal {
    /// The vibration as pulses, to draw it the way it feels.
    var pulses: [Pulse] {
        switch self {
        case .tick: [Pulse(duration: 0.022, level: 1)]
        case .set: Pulse.set
        case .complete: Pulse.complete
        }
    }

    var label: String {
        switch self {
        case .tick: "Each count"
        case .set: "Set done"
        case .complete: "Round complete"
        }
    }
}
