import AppIntents

struct TasbihShortcuts: AppShortcutsProvider {
    static var appShortcuts: [AppShortcut] {
        AppShortcut(
            intent: CountIntent(),
            phrases: ["Count one in \(.applicationName)", "Count with \(.applicationName)"],
            shortTitle: "Count One",
            systemImageName: "circle.fill"
        )
    }
}
