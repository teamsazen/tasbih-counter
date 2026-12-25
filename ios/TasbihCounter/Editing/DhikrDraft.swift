import Foundation
import TasbihCore

/// A dhikr while it is being written.
struct DhikrDraft: Hashable {
    static let largest = 10_000

    /// Nil for a new one.
    let id: Int?
    /// More than one phrase, like Tasbih Fatimah. Only its name can change.
    let fixedPhases: [Phase]?
    var name = ""
    var arabic = ""
    var latin = ""
    var meaning = ""
    var goal = Goal.thirtyThree
    var ownTarget = 300

    init() {
        id = nil
        fixedPhases = nil
    }

    init(_ tasbih: Tasbih) {
        let phase = tasbih.dhikr.phases[0]
        id = tasbih.id
        fixedPhases = tasbih.dhikr.phases.count > 1 ? tasbih.dhikr.phases : nil
        name = tasbih.name
        arabic = phase.arabic
        latin = phase.latin
        meaning = phase.meaning
        goal = Goal(target: phase.target)
        ownTarget = phase.target ?? ownTarget
    }

    private var target: Int? {
        switch goal {
        case .thirtyThree: 33
        case .ninetyNine: 99
        case .hundred: 100
        case .own: ownTarget
        case .free: nil
        }
    }

    var isValid: Bool {
        fixedPhases != nil || (!(arabic.trimmed.isEmpty && latin.trimmed.isEmpty) && (1...Self.largest).contains(target ?? 1))
    }

    var phases: [Phase] {
        fixedPhases ?? [Phase(
            arabic: arabic.trimmed.isEmpty ? latin.trimmed : arabic.trimmed,
            latin: latin.trimmed.isEmpty ? arabic.trimmed : latin.trimmed,
            meaning: meaning.trimmed, target: target
        )]
    }

    var finalName: String {
        name.trimmed.isEmpty ? phases[0].latin : name.trimmed
    }

    mutating func use(_ phrase: Phase) {
        if name.isEmpty || Phrases.all.contains(where: { $0.latin == name }) { name = phrase.latin }
        arabic = phrase.arabic
        latin = phrase.latin
        meaning = phrase.meaning
    }
}
