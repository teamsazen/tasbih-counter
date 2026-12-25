import Foundation
import TasbihCore

struct AppSettings: Codable, Equatable {
    var beads = BeadMaterial.onyx
    var theme = ThemeMode.system
    var vibration = true
    var strength = Strength.medium
    /// Stops that feel like any other count.
    var quietAt: Set<Stop> = []
    var sound = false
    var keepAwake = true
    var reminder = false
    /// Minutes after midnight.
    var reminderMinute = 21 * 60
    var hasSeenWelcome = false

    init() {}

    /// Anything missing or unknown keeps its default, so a new version never loses the rest.
    init(from decoder: any Decoder) throws {
        let saved = try decoder.container(keyedBy: CodingKeys.self)
        func value<Value: Decodable>(_ key: CodingKeys, _ fallback: Value) -> Value {
            (try? saved.decodeIfPresent(Value.self, forKey: key)) ?? fallback
        }
        beads = value(.beads, beads)
        theme = value(.theme, theme)
        vibration = value(.vibration, vibration)
        strength = value(.strength, strength)
        quietAt = value(.quietAt, quietAt)
        sound = value(.sound, sound)
        keepAwake = value(.keepAwake, keepAwake)
        reminder = value(.reminder, reminder)
        reminderMinute = value(.reminderMinute, reminderMinute)
        hasSeenWelcome = value(.hasSeenWelcome, hasSeenWelcome)
    }

    subscript(vibratesAt stop: Stop) -> Bool {
        get { !quietAt.contains(stop) }
        set {
            if newValue { quietAt.remove(stop) } else { quietAt.insert(stop) }
        }
    }

    /// The reminder's time on some day, for the time picker.
    var reminderTime: Date {
        get { Calendar.current.date(bySettingHour: reminderMinute / 60, minute: reminderMinute % 60, second: 0, of: .now) ?? .now }
        set {
            let time = Calendar.current.dateComponents([.hour, .minute], from: newValue)
            reminderMinute = (time.hour ?? 21) * 60 + (time.minute ?? 0)
        }
    }
}
