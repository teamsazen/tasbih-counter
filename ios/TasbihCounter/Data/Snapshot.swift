/// Everything that is saved, in one file.
struct Snapshot: Codable {
    var tasbihs: [Tasbih]
    /// Counts for each day, as "2026-12-25" and then the dhikr's id.
    var days: [String: [Int: Int]]
}
