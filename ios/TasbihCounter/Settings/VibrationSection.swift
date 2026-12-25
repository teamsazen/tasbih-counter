import SwiftUI
import TasbihCore

/// Each stop can be made to feel like any other count.
struct VibrationSection: View {
    @Binding var settings: AppSettings

    var body: some View {
        Section("Vibration") {
            Toggle("Vibration", isOn: $settings.vibration)
            if settings.vibration {
                Picker("Strength", selection: $settings.strength) {
                    ForEach(Strength.allCases) { Text($0.label) }
                }
                .pickerStyle(.segmented)
                SignalList()
                Toggle("Vibrate at 33", isOn: $settings[vibratesAt: .first])
                Toggle("Vibrate at 66", isOn: $settings[vibratesAt: .second])
                Toggle("Vibrate at 100", isOn: $settings[vibratesAt: .last])
            }
        }
    }
}
