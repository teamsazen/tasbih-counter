import SwiftUI
import TasbihCore

/// The three signals, to press and learn.
struct SignalList: View {
    var body: some View {
        ForEach([Signal.tick, .set, .complete], id: \.self) { SignalRow(signal: $0) }
    }
}
