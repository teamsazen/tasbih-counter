import Observation
import TasbihCore

/// The one way to count. It moves the beads and lets the hand and ear know.
@Observable
final class Hand {
    @ObservationIgnored let haptics = Haptics()
    @ObservationIgnored private let sounds = Sounds()
    @ObservationIgnored private let store: TasbihStore

    init(store: TasbihStore) {
        self.store = store
        applySettings()
    }

    func applySettings() {
        haptics.apply(enabled: store.settings.vibration, strength: store.settings.strength)
        sounds.isEnabled = store.settings.sound
    }

    func count(_ id: Int) -> Signal {
        store.count(id)
        guard let tasbih = store.tasbih(id) else { return .tick }
        let signal = Counter.signal(for: tasbih.dhikr, at: tasbih.total)
        let isQuiet = Counter.stop(for: tasbih.dhikr, at: tasbih.total).map(store.settings.quietAt.contains) ?? false
        haptics.play(isQuiet ? .tick : signal)
        sounds.play(signal)
        return signal
    }

    func undo(_ id: Int) -> Bool {
        let undone = store.undo(id)
        haptics.play(undone ? Touch.undo : .reject)
        return undone
    }

    func preview(_ signal: Signal) {
        haptics.play(signal)
        sounds.play(signal)
    }
}
