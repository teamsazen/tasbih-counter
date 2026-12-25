import Observation
import TasbihCore

/// One counter on screen. Both designs share it.
@Observable
final class CountSession {
    let id: Int
    /// Goes up on every count, so visuals can react even at the same number.
    private(set) var beats = 0
    private(set) var lastSignal = Signal.tick
    /// What was there before a reset, while it can still be brought back.
    private(set) var beforeReset: Int?

    @ObservationIgnored private let store: TasbihStore
    @ObservationIgnored private let hand: Hand

    init(id: Int, store: TasbihStore, hand: Hand) {
        self.id = id
        self.store = store
        self.hand = hand
    }

    var tasbih: Tasbih { store.tasbih(id) ?? store.current }

    func count() {
        lastSignal = hand.count(id)
        beforeReset = nil
        beats += 1
    }

    @discardableResult
    func undo() -> Bool {
        hand.undo(id)
    }

    func reset() {
        let total = tasbih.total
        guard total > 0 else { return hand.haptics.play(.reject) }
        beforeReset = total
        store.setTotal(id, to: 0)
        hand.haptics.play(.confirm)
    }

    func restore() {
        guard let beforeReset else { return }
        store.setTotal(id, to: beforeReset)
        self.beforeReset = nil
        hand.haptics.play(.confirm)
    }

    func forgetReset() {
        beforeReset = nil
    }
}
