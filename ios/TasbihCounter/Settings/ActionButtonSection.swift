import AppIntents
import SwiftUI

/// iPhones keep the volume buttons to themselves, but the Action button and Back Tap can count.
struct ActionButtonSection: View {
    var body: some View {
        Section {
            ShortcutsLink()
                .shortcutsLinkStyle(.automatic)
                .frame(maxWidth: .infinity)
        } header: {
            Text("Count without the screen")
        } footer: {
            Text("Give “Count One” to the Action button in Settings → Action Button → Shortcut, or to Back Tap in Accessibility → Touch.")
        }
    }
}
