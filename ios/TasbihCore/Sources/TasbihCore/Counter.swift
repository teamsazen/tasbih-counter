/// The counting rules, the same as on Android. The only stored state is a running
/// total, so undo is always total - 1 and nothing can disagree about the count.
public enum Counter {
    /// Set signals this close to the end are dropped so 99 and 100 don't blur together.
    private static let quietBeforeEnd = 3

    public static func position(of dhikr: Dhikr, at total: Int) -> Position {
        precondition(total >= 0, "Total cannot be negative")
        guard let round = dhikr.round else {
            return Position(phase: 0, count: total, target: nil, rounds: 0, inRound: total, isComplete: false)
        }
        guard total > 0 else {
            return Position(phase: 0, count: 0, target: dhikr.phases[0].target, rounds: 0, inRound: 0, isComplete: false)
        }
        let inRound = (total - 1) % round + 1
        var before = 0
        for (index, phase) in dhikr.phases.enumerated() {
            let target = phase.target ?? 0
            if inRound < before + target {
                return Position(phase: index, count: inRound - before, target: target, rounds: total / round, inRound: inRound, isComplete: false)
            }
            before += target
        }
        let last = dhikr.phases.count - 1
        let target = dhikr.phases[last].target ?? 0
        return Position(phase: last, count: target, target: target, rounds: total / round, inRound: inRound, isComplete: true)
    }

    /// The signal for the count that brought the total to `total`.
    public static func signal(for dhikr: Dhikr, at total: Int) -> Signal {
        guard total > 0 else { return .tick }
        guard let round = dhikr.round else { return total.isMultiple(of: Dhikr.lap) ? .set : .tick }

        let inRound = (total - 1) % round + 1
        if inRound == round { return .complete }
        if dhikr.phases.count > 1 {
            var edge = 0
            let atEdge = dhikr.phases.contains { phase in
                edge += phase.target ?? 0
                return edge == inRound
            }
            return atEdge ? .set : .tick
        }
        let nearEnd = round - inRound <= quietBeforeEnd
        return inRound.isMultiple(of: Dhikr.lap) && !nearEnd ? .set : .tick
    }

    /// Which stop the count that brought the total to `total` is, or nil between stops.
    /// A round of 33 or 66 ends on the stop of that number, any other round on the last one.
    /// Longer counts go through the three stops again and again.
    public static func stop(for dhikr: Dhikr, at total: Int) -> Stop? {
        let inRound = dhikr.round.map { (total - 1) % $0 + 1 } ?? total
        let nth: Int
        switch signal(for: dhikr, at: total) {
        case .tick:
            return nil
        case .complete:
            return switch inRound {
            case Dhikr.lap: .first
            case Dhikr.lap * 2: .second
            default: .last
            }
        case .set:
            nth = dhikr.phases.count > 1 ? position(of: dhikr, at: total).phase : inRound / Dhikr.lap
        }
        return Stop.allCases[(nth - 1) % Stop.allCases.count]
    }
}
