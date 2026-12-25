import SwiftUI

struct LookSection: View {
    @Binding var settings: AppSettings

    var body: some View {
        Section("Beads") {
            BeadPicker(selection: $settings.beads)
            Picker("Theme", selection: $settings.theme) {
                ForEach(ThemeMode.allCases) { Text($0.label) }
            }
            .pickerStyle(.segmented)
        }
    }
}
