import SwiftUI

struct AboutSection: View {
    private let changelog = URL(string: "https://github.com/teamsazen/tasbih-counter/blob/main/CHANGELOG.md")
    private let version = Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? ""

    var body: some View {
        Section {
            if let changelog {
                Link(destination: changelog) {
                    LabeledContent("What's new") {
                        Image(systemName: "arrow.up.right")
                            .accessibilityHidden(true)
                    }
                }
                .accessibilityHint("Opens the changelog on GitHub")
            }
            LabeledContent("Version", value: version)
        } footer: {
            Text("No account, and the app never goes online. Only your phone's own backup may keep a copy.")
        }
    }
}
