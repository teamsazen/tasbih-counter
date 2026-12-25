import SwiftUI

struct SettingsView: View {
    @Environment(TasbihStore.self) private var store
    @Environment(Hand.self) private var hand
    @Environment(\.dismiss) private var dismiss
    @Environment(\.palette) private var palette

    var body: some View {
        @Bindable var store = store
        NavigationStack {
            Form {
                Group {
                    LookSection(settings: $store.settings)
                    VibrationSection(settings: $store.settings)
                    Section {
                        Toggle("Bead sound", isOn: $store.settings.sound)
                        Toggle("Keep screen on", isOn: $store.settings.keepAwake)
                    }
                    ReminderSection(settings: $store.settings)
                    ActionButtonSection()
                    HistorySection()
                    AboutSection()
                }
                .listRowBackground(palette.surface)
            }
            .scrollContentBackground(.hidden)
            .background(palette.ground)
            .animation(Style.smooth, value: [store.settings.vibration, store.settings.reminder])
            .navigationTitle("Settings")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Close", systemImage: "xmark") { dismiss() }
                }
            }
            .onChange(of: store.settings.strength) {
                hand.applySettings()
                hand.preview(.set)
            }
            .onChange(of: store.settings.beads) { hand.haptics.play(Touch.select) }
        }
        .foregroundStyle(palette.ink)
        .tint(palette.accent)
    }
}
