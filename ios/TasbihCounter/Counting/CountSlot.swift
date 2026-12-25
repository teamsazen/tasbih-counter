import TasbihCore

/// A number inside one phrase of one round.
struct CountSlot: Equatable {
    /// Counts phrases on forever, over all rounds.
    var stage: Int
    var count: Int
    var target: Int?

    init(_ tasbih: Tasbih) {
        let position = tasbih.position
        let started = position.isComplete ? position.rounds - 1 : position.rounds
        stage = started * tasbih.dhikr.phases.count + position.phase
        count = position.count
        target = position.target
    }
}
