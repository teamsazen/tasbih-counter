import UserNotifications

/// One gentle nudge a day.
enum Reminder {
    private static let id = "daily"

    /// Returns false when notifications are not allowed.
    static func schedule(_ settings: AppSettings) async -> Bool {
        let center = UNUserNotificationCenter.current()
        center.removePendingNotificationRequests(withIdentifiers: [id])
        guard settings.reminder else { return true }
        guard (try? await center.requestAuthorization(options: [.alert, .sound])) == true else { return false }
        let content = UNMutableNotificationContent()
        content.title = "A quiet moment for dhikr"
        content.body = "Your beads are where you left them."
        content.sound = .default
        let time = DateComponents(hour: settings.reminderMinute / 60, minute: settings.reminderMinute % 60)
        let trigger = UNCalendarNotificationTrigger(dateMatching: time, repeats: true)
        do {
            try await center.add(UNNotificationRequest(identifier: id, content: content, trigger: trigger))
            return true
        } catch {
            return false
        }
    }
}
