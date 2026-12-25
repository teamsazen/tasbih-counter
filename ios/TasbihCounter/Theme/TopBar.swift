import SwiftUI

/// Today's count and the way to the settings.
struct TopBar: View {
    let today: Int

    @Environment(\.palette) private var palette
    @State private var isShowingSettings = false

    var body: some View {
        HStack {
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
            Button("Settings", systemImage: "gearshape", action: showSettings)
                .labelStyle(.iconOnly)
                .buttonStyle(.glass)
                .buttonBorderShape(.circle)
                .controlSize(.large)
                .font(.headline)
                .sheet(isPresented: $isShowingSettings, content: SettingsView.init)
        }
        .padding(.horizontal, Style.margin)
        .padding(.vertical, 8)
    }

    private func showSettings() {
        isShowingSettings = true
    }
}
