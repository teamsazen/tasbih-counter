/// The places in a round that signal: 33, 66 and 100 in a round of a hundred.
public enum Stop: String, CaseIterable, Codable, Sendable {
    case first, second, last
}
