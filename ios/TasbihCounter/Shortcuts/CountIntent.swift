import AppIntents

/// Counts one on the dhikr used last, from the widget, the Action button, Back Tap or Siri.
struct CountIntent: AppIntent {
    static let title: LocalizedStringResource = "Count One"
    static let description = IntentDescription("Counts one on the dhikr you used last.")

    @Dependency private var quick: QuickCount

    func perform() async throws -> some IntentResult {
        await quick.count()
        return .result()
    }
}
