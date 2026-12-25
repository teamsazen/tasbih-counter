/// One phrase inside a dhikr. A nil `target` means count freely.
public struct Phase: Codable, Hashable, Sendable {
    public var arabic: String
    public var latin: String
    public var meaning: String
    public var target: Int?

    public init(arabic: String, latin: String, meaning: String = "", target: Int? = nil) {
        self.arabic = arabic
        self.latin = latin
        self.meaning = meaning
        self.target = target
    }

    public func aiming(for target: Int?) -> Phase {
        Phase(arabic: arabic, latin: latin, meaning: meaning, target: target)
    }
}
