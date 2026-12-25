import SwiftUI

/// The whole screen as one big bead. A touch counts the moment it lands, and
/// keeping the finger down pulls bead after bead through. Two thumbs can take turns.
struct CountSurface: View {
    let session: CountSession
    let motion: CordMotion
    /// Points of finger travel for each bead, in the direction that counts.
    let travel: CGVector
    /// Kept free on the left for the swipe back.
    var leadingEdge = 0.0

    @State private var fingers: [SpatialEventCollection.Event.ID: CGPoint] = [:]
    @State private var puller: SpatialEventCollection.Event.ID?

    var body: some View {
        let tasbih = session.tasbih
        Color.clear
            .contentShape(.rect)
            .gesture(
                SpatialEventGesture()
                    .onChanged(follow)
                    .onEnded { _ in letGo() }
            )
            .accessibilityElement()
            .accessibilityLabel(tasbih.phase.latin)
            .accessibilityValue(Text(tasbih.position.count, format: .number))
            .accessibilityHint("Counts one")
            .accessibilityAddTraits(.isButton)
            .accessibilityIdentifier("count-surface")
            .accessibilityAction { session.count() }
            .accessibilityAction(named: "Undo") { session.undo() }
    }

    private func follow(_ events: SpatialEventCollection) {
        for event in events {
            switch event.phase {
            case .active:
                if let last = fingers[event.id] {
                    if event.id == puller { pull(from: last, to: event.location) }
                    fingers[event.id] = event.location
                } else if event.location.x >= leadingEdge {
                    fingers[event.id] = event.location
                    if puller == nil { puller = event.id }
                    session.count()
                }
            default:
                fingers[event.id] = nil
                if event.id == puller {
                    puller = nil
                    motion.release()
                }
            }
        }
    }

    private func pull(from last: CGPoint, to point: CGPoint) {
        let length = travel.dx * travel.dx + travel.dy * travel.dy
        let beads = ((point.x - last.x) * travel.dx + (point.y - last.y) * travel.dy) / length
        motion.drag(beads) { step in
            if step > 0 {
                session.count()
                return true
            }
            return session.undo()
        }
    }

    private func letGo() {
        fingers = [:]
        puller = nil
        motion.release()
    }
}
