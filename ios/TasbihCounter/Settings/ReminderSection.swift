import SwiftUI

struct ReminderSection: View {
    @Binding var settings: AppSettings

    @Environment(\.openURL) private var openURL
    @State private var isRefused = false

    var body: some View {
        Section {
            Toggle("Daily reminder", isOn: $settings.reminder)
            if settings.reminder {
                DatePicker("Time", selection: $settings.reminderTime, displayedComponents: .hourAndMinute)
            }
        }
        .onChange(of: settings.reminder, schedule)
        .onChange(of: settings.reminderMinute, schedule)
        .alert("Notifications are off", isPresented: $isRefused) {
            Button("Open Settings", action: openSettings)
            Button("Not Now", role: .cancel) {}
        } message: {
            Text("Allow notifications for Tasbih Counter to be reminded.")
        }
    }

    private func schedule() {
        Task {
            guard await !Reminder.schedule(settings) else { return }
            settings.reminder = false
            isRefused = true
        }
    }

    private func openSettings() {
        if let url = URL(string: UIApplication.openNotificationSettingsURLString) { openURL(url) }
    }
}
