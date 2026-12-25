import SwiftUI

/// Today's count, which opens the history, and the way to the settings.
struct TopBar: View {
    let today: Int

    @Environment(\.palette) private var palette
    @State private var isShowingHistory = false
    @State private var isShowingSettings = false

    var body: some View {
        HStack(spacing: 12) {
            VStack(alignment: .leading, spacing: 0) {
                Text(today, format: .number)
                    .font(.headline)
                    .contentTransition(.numericText(value: Double(today)))
                    .animation(.snappy, value: today)
                Text("today")
                    .font(.footnote)
                    .foregroundStyle(palette.mute)
            }
            .accessibilityElement(children: .combine)
            Spacer()
            Group {
                Button("History", systemImage: "chart.bar.fill", action: showHistory)
                    .sheet(isPresented: $isShowingHistory, content: HistoryView.init)
                Button("Settings", systemImage: "gearshape", action: showSettings)
                    .sheet(isPresented: $isShowingSettings, content: SettingsView.init)
            }
            .labelStyle(.iconOnly)
            .buttonStyle(.glass)
            .buttonBorderShape(.circle)
            .controlSize(.large)
            .font(.headline)
        }
        .padding(.horizontal, Style.margin)
        .padding(.vertical, 8)
    }

    private func showHistory() {
        isShowingHistory = true
    }

    private func showSettings() {
        isShowingSettings = true
    }
}
