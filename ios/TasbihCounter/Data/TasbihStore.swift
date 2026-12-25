import Foundation
import Observation
import TasbihCore

/// Everything the app counts. Memory is the source of truth and every change is written behind it.
@Observable
final class TasbihStore {
    private(set) var tasbihs: [Tasbih]
    private(set) var days: [String: [Int: Int]]
    var settings: AppSettings {
        didSet { saveSettings() }
    }

    @ObservationIgnored private let file: SnapshotFile
    @ObservationIgnored private let defaults: UserDefaults
    @ObservationIgnored private var saves = 0
    private static let settingsKey = "settings"

    init(url: URL = .applicationSupportDirectory.appending(path: "tasbihs.json"), defaults: UserDefaults = .standard) {
        self.defaults = defaults
        file = SnapshotFile(url: url)
        if let data = try? Data(contentsOf: url) {
            if let saved = try? JSONDecoder().decode(Snapshot.self, from: data) {
                tasbihs = saved.tasbihs
                days = saved.days
            } else {
                // Never write over counts that could not be read.
                try? FileManager.default.moveItem(at: url, to: url.appendingPathExtension("unread-\(Int(Date.now.timeIntervalSince1970))"))
                tasbihs = Phrases.presets
                days = [:]
            }
        } else {
            tasbihs = Phrases.presets
            days = [:]
        }
        settings = defaults.data(forKey: Self.settingsKey)
            .flatMap { try? JSONDecoder().decode(AppSettings.self, from: $0) } ?? AppSettings()
    }

    /// The tasbih that was used last.
    var current: Tasbih {
        tasbihs.max { ($0.lastUsed ?? .distantPast) < ($1.lastUsed ?? .distantPast) }
            .flatMap { $0.lastUsed == nil ? nil : $0 } ?? tasbihs[0]
    }

    var today: Int {
        days[Self.dayKey()]?.values.reduce(0, +) ?? 0
    }

    func tasbih(_ id: Int) -> Tasbih? {
        tasbihs.first { $0.id == id }
    }

    func count(_ id: Int) {
        change(id) {
            $0.total += 1
            $0.lastUsed = .now
        }
        addToToday(id, 1)
        save()
    }

    func undo(_ id: Int) -> Bool {
        guard let tasbih = tasbih(id), tasbih.total > 0 else { return false }
        change(id) { $0.total -= 1 }
        addToToday(id, -1)
        save()
        return true
    }

    /// The day's history keeps what was already counted.
    func setTotal(_ id: Int, to total: Int) {
        change(id) { $0.total = total }
        save()
    }

    func choose(_ id: Int) {
        change(id) { $0.lastUsed = .now }
        save()
    }

    /// Goes to the counter for this phrase, making one the first time. Every phrase keeps its own count.
    func choose(_ phrase: Phase) -> Int {
        let id: Int
        if let known = tasbihs.first(where: { $0.counts(phrase) }) {
            id = known.id
        } else {
            id = (tasbihs.map(\.id).max() ?? 0) + 1
            tasbihs.append(Tasbih(dhikr: Dhikr(id: id, name: phrase.latin, phases: [phrase.aiming(for: Dhikr.lap)])))
        }
        choose(id)
        return id
    }

    private func change(_ id: Int, _ edit: (inout Tasbih) -> Void) {
        guard let index = tasbihs.firstIndex(where: { $0.id == id }) else { return }
        edit(&tasbihs[index])
    }

    private func addToToday(_ id: Int, _ delta: Int) {
        let key = Self.dayKey()
        days[key, default: [:]][id] = max(0, (days[key]?[id] ?? 0) + delta)
    }

    private func save() {
        saves += 1
        let number = saves
        guard let data = try? JSONEncoder().encode(Snapshot(tasbihs: tasbihs, days: days)) else { return }
        Task { await file.write(data, number: number) }
    }

    private func saveSettings() {
        defaults.set(try? JSONEncoder().encode(settings), forKey: Self.settingsKey)
    }

    private static func dayKey(_ date: Date = .now) -> String {
        date.formatted(.iso8601.year().month().day().dateSeparator(.dash).timeZone(separator: .omitted)).prefix(10).description
    }
}
