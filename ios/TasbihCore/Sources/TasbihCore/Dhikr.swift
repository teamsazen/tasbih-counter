public struct Dhikr: Codable, Hashable, Identifiable, Sendable {
    public static let lap = 33

    public let id: Int
    public var name: String
    public let phases: [Phase]

    public init(id: Int, name: String, phases: [Phase]) {
        precondition(!phases.isEmpty, "A dhikr needs at least one phrase")
        precondition(phases.allSatisfy { ($0.target ?? 1) > 0 }, "Targets must be positive")
        precondition(phases.count == 1 || phases.allSatisfy { $0.target != nil }, "Only a single phrase can be free")
        self.id = id
        self.name = name
        self.phases = phases
    }

    /// Counts in one full round, or nil when there is no target.
    public var round: Int? {
        let targets = phases.compactMap(\.target)
        return targets.count == phases.count ? targets.reduce(0, +) : nil
    }
}
