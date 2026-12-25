import AppIntents
import SwiftUI
import WidgetKit

@main
struct TasbihWidgetBundle: WidgetBundle {
    init() {
        AppDependencyManager.shared.add(dependency: QuickCount {
            let store = TasbihStore()
            store.count(store.current.id)
            await store.finishSaving()
        })
    }

    var body: some Widget {
        CountWidget()
    }
}
