import Foundation

/// The place the app and its widget both can reach.
enum SharedFolder {
    static let group = "group.com.sazen.tasbihcounter"

    static var counts: URL {
        if let folder = FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: group) {
            folder.appending(path: "tasbihs.json")
        } else {
            .applicationSupportDirectory.appending(path: "tasbihs.json")
        }
    }

    static var defaults: UserDefaults {
        UserDefaults(suiteName: group) ?? .standard
    }
}
