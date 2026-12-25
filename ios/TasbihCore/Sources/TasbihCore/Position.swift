/// Where a running total sits inside a dhikr.
public struct Position: Equatable, Sendable {
    public let phase: Int
    public let count: Int
    public let target: Int?
    public let rounds: Int
    public let inRound: Int
    public let isComplete: Bool

    public var progress: Double {
        target.map { Double(count) / Double($0) } ?? 0
    }
}
