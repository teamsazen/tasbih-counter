import Foundation

/// Writes snapshots one after another, away from the main thread, so a tap never waits for the disk.
actor SnapshotFile {
    private let url: URL
    private var newest = 0

    init(url: URL) {
        self.url = url
    }

    func write(_ data: Data, number: Int) {
        guard number > newest else { return }
        newest = number
        do {
            try FileManager.default.createDirectory(at: url.deletingLastPathComponent(), withIntermediateDirectories: true)
            try data.write(to: url, options: .atomic)
        } catch {
            assertionFailure("Could not save the counts: \(error)")
        }
    }
}
