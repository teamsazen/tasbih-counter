import SwiftUI

struct DhikrRow: View {
    let name: String
    var arabic: String?
    var detail: String?
    let isOn: Bool
    let action: () -> Void

    @Environment(\.palette) private var palette

    var body: some View {
        Button(action: action) {
            HStack(spacing: 12) {
                Text(name)
                    .font(.headline)
                Spacer(minLength: 8)
                if let arabic {
                    Text(arabic)
                        .font(Style.arabic(20, relativeTo: .body))
                }
                if let detail {
                    Text(detail)
                        .foregroundStyle(palette.mute)
                }
                Image(systemName: "checkmark")
                    .bold()
                    .opacity(isOn ? 1 : 0)
                    .accessibilityHidden(true)
            }
            .frame(minHeight: 44)
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .listRowBackground(palette.surface)
        .accessibilityAddTraits(isOn ? .isSelected : [])
    }
}
