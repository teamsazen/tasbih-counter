import SwiftUI

/// Undo and reset. After a reset the second button offers the count back.
struct CountControls: View {
    let session: CountSession

    @Namespace private var glass

    var body: some View {
        GlassEffectContainer(spacing: 12) {
            HStack(spacing: 12) {
                Button("Undo", systemImage: "arrow.uturn.backward", action: undo)
                    .labelStyle(.iconOnly)
                    .buttonBorderShape(.circle)
                    .disabled(session.tasbih.total == 0)
                    .glassEffectID("undo", in: glass)
                if let before = session.beforeReset {
                    Button("Restore \(before)", systemImage: "arrow.counterclockwise", action: session.restore)
                        .labelStyle(.titleOnly)
                        .buttonBorderShape(.capsule)
                        .glassEffectID("reset", in: glass)
                } else {
                    Button("Reset", systemImage: "arrow.counterclockwise", action: session.reset)
                        .labelStyle(.iconOnly)
                        .buttonBorderShape(.circle)
                        .glassEffectID("reset", in: glass)
                }
            }
            .buttonStyle(.glass)
            .controlSize(.extraLarge)
            .font(.headline)
        }
        .animation(Style.smooth, value: session.beforeReset)
        .task(id: session.beforeReset, forgetReset)
    }

    private func undo() {
        session.undo()
    }

    private func forgetReset() async {
        guard session.beforeReset != nil else { return }
        try? await Task.sleep(for: .seconds(6))
        if !Task.isCancelled { session.forgetReset() }
    }
}
