import Foundation
import TasbihCore

/// A dhikr together with how far it has been counted.
struct Tasbih: Codable, Equatable, Identifiable {
    var dhikr: Dhikr
    var total = 0
    var lastUsed: Date?
    /// Taken off the list. It stays saved, so the history still knows its name.
    var isRemoved = false

    var id: Int { dhikr.id }
    var name: String { dhikr.name }
    var position: Position { Counter.position(of: dhikr, at: total) }
    var phase: Phase { dhikr.phases[position.phase] }

    /// Started, and not resting on a finished round.
    var isInProgress: Bool { total > 0 && !position.isComplete }

    var targetLabel: String {
        dhikr.round == nil ? "No target" : dhikr.phases.compactMap { $0.target?.formatted() }.joined(separator: " · ")
    }

    var status: String {
        let position = position
        return if let round = dhikr.round {
            if isInProgress {
                "\(position.inRound) of \(round)"
            } else if position.rounds > 0 {
                "\(position.rounds) \(position.rounds == 1 ? "round" : "rounds") done"
            } else {
                targetLabel
            }
        } else {
            total == 0 ? "No target" : "\(total) so far"
        }
    }

    /// Counts only this phrase, towards a target.
    func counts(_ phrase: Phase) -> Bool {
        dhikr.phases.count == 1 && dhikr.phases[0].arabic == phrase.arabic && dhikr.phases[0].target != nil
    }
}
