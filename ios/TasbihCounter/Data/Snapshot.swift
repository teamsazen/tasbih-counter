/// Everything that is counted, in one file.
struct Snapshot: Codable {
    var tasbihs: [Tasbih]
    /// Counts for each day, by day number and then the dhikr's id.
    var days: [Int: [Int: Int]]
}
