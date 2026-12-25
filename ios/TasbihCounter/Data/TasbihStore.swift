import Foundation
import Observation
import TasbihCore

/// Everything the app counts. Memory is the source of truth and every change is written behind it.
@Observable
final class TasbihStore {
    /// With the removed ones.
    private(set) var all: [Tasbih]
    private(set) var days: [Int: [Int: Int]]
    var settings: AppSettings {
        didSet { if settings != oldValue { saveSettings() } }
    }

    @ObservationIgnored private let url: URL
    @ObservationIgnored private let file: SnapshotFile
    @ObservationIgnored private let defaults: UserDefaults
    @ObservationIgnored private var saves = 0
    @ObservationIgnored private var lastSave: Task<Void, Never>?
    private static let settingsKey = "settings"

    init(url: URL = SharedFolder.counts, defaults: UserDefaults = SharedFolder.defaults) {
        self.url = url
        self.defaults = defaults
        file = SnapshotFile(url: url)
        let saved = Self.read(url)
        if saved == nil, FileManager.default.fileExists(atPath: url.path()) {
            // Never write over counts that could not be read.
            try? FileManager.default.moveItem(at: url, to: url.appendingPathExtension("unread-\(Int(Date.now.timeIntervalSince1970))"))
        }
        all = saved?.tasbihs ?? Phrases.presets
        days = saved?.days ?? [:]
        settings = defaults.data(forKey: Self.settingsKey)
            .flatMap { try? JSONDecoder().decode(AppSettings.self, from: $0) } ?? AppSettings()
    }

    var tasbihs: [Tasbih] { all.filter { !$0.isRemoved } }

    /// The tasbih that was used last.
    var current: Tasbih {
        let shown = tasbihs
        return shown.filter { $0.lastUsed != nil }
            .max { ($0.lastUsed ?? .distantPast) < ($1.lastUsed ?? .distantPast) } ?? shown.first ?? all[0]
    }

    var today: Int { counted(on: DayNumber.of(.now)) }

    func counted(on day: Int) -> Int {
        days[day]?.values.reduce(0, +) ?? 0
    }

    func tasbih(_ id: Int) -> Tasbih? {
        all.first { $0.id == id }
    }

    // MARK: Counting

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

    func clearHistory() {
        days = [:]
        save()
    }

    // MARK: Dhikr

    func choose(_ id: Int) {
        change(id) {
            $0.lastUsed = .now
            $0.isRemoved = false
        }
        save()
    }

    /// Goes to the counter for this phrase, making one the first time. Every phrase keeps its own count.
    func choose(_ phrase: Phase) -> Int {
        if let known = tasbihs.first(where: { $0.counts(phrase) }) ?? all.first(where: { $0.counts(phrase) }) {
            choose(known.id)
            return known.id
        }
        return add(name: phrase.latin, phases: [phrase.aiming(for: Dhikr.lap)])
    }

    func add(name: String, phases: [Phase]) -> Int {
        let id = (all.map(\.id).max() ?? 0) + 1
        all.append(Tasbih(dhikr: Dhikr(id: id, name: name, phases: phases), lastUsed: .now))
        save()
        return id
    }

    /// Keeps the count, unless the words or the target are different now.
    func edit(_ id: Int, name: String, phases: [Phase]) {
        change(id) {
            let isSameCount = $0.dhikr.phases.map(\.target) == phases.map(\.target) && $0.dhikr.phases.map(\.arabic) == phases.map(\.arabic)
            $0.dhikr = Dhikr(id: id, name: name, phases: phases)
            if !isSameCount { $0.total = 0 }
        }
        save()
    }

    var canRemove: Bool { tasbihs.count > 1 }

    func remove(_ id: Int) {
        guard canRemove else { return }
        change(id) { $0.isRemoved = true }
        save()
    }

    func bringBack(_ id: Int) {
        change(id) { $0.isRemoved = false }
        save()
    }

    // MARK: Saving

    /// Takes over what the widget counted while the app was away.
    func reload() async {
        await finishSaving()
        let before = saves
        guard let saved = Self.read(url), saves == before else { return }
        if saved.tasbihs != all { all = saved.tasbihs }
        if saved.days != days { days = saved.days }
    }

    func finishSaving() async {
        await lastSave?.value
    }

    private func change(_ id: Int, _ edit: (inout Tasbih) -> Void) {
        guard let index = all.firstIndex(where: { $0.id == id }) else { return }
        edit(&all[index])
    }

    private func addToToday(_ id: Int, _ delta: Int) {
        let day = DayNumber.of(.now)
        days[day, default: [:]][id] = max(0, (days[day]?[id] ?? 0) + delta)
    }

    private func save() {
        guard let data = try? JSONEncoder().encode(Snapshot(tasbihs: all, days: days)) else { return }
        saves += 1
        let number = saves
        lastSave = Task { await file.write(data, number: number) }
    }

    private func saveSettings() {
        defaults.set(try? JSONEncoder().encode(settings), forKey: Self.settingsKey)
    }

    private static func read(_ url: URL) -> Snapshot? {
        guard let data = try? Data(contentsOf: url),
              let saved = try? JSONDecoder().decode(Snapshot.self, from: data), !saved.tasbihs.isEmpty else { return nil }
        return saved
    }
}
