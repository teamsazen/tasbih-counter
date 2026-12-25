import SwiftUI

/// The whole screen as one big bead. A tap counts one as the finger lifts. A swipe
/// holds one bead under the finger: to the left counts it, to the right takes one back.
struct CountSurface: View {
    /// Points of travel before a touch becomes a swipe.
    private static let slop = 10.0
    /// A touch that wandered further than this was not a tap.
    private static let tapReach = 24.0

    let session: CountSession
    let motion: CordMotion

    @State private var fingers: [SpatialEventCollection.Event.ID: Finger] = [:]
    /// The finger that is swiping. The others can only tap.
    @State private var swiper: SpatialEventCollection.Event.ID?

    var body: some View {
        let tasbih = session.tasbih
        Color.clear
            .contentShape(.rect)
            .gesture(
                SpatialEventGesture()
                    .onChanged(follow)
                    .onEnded(finish)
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
            case .active: move(event)
            case .ended: lift(event)
            default: cancel(event.id)
            }
        }
    }

    private func finish(_ events: SpatialEventCollection) {
        follow(events)
        fingers.keys.forEach(cancel)
    }

    private func move(_ event: SpatialEventCollection.Event) {
        guard var finger = fingers[event.id] else {
            fingers[event.id] = Finger(event)
            return
        }
        let distance = finger.move(to: event)
        fingers[event.id] = finger
        if event.id == swiper {
            take(motion.drag(-distance / DrapeCord.diameter))
        } else if swiper == nil, abs(event.location.x - finger.start.x) >= Self.slop {
            swiper = event.id
            motion.grab()
        }
    }

    private func lift(_ event: SpatialEventCollection.Event) {
        guard let finger = fingers.removeValue(forKey: event.id) else { return }
        if event.id == swiper {
            swiper = nil
            take(motion.release(velocity: -finger.speed / DrapeCord.diameter))
        } else if finger.distance(to: event.location) < Self.tapReach {
            session.count()
        }
    }

    private func cancel(_ id: SpatialEventCollection.Event.ID) {
        fingers[id] = nil
        guard id == swiper else { return }
        swiper = nil
        motion.cancel()
    }

    private func take(_ step: Int?) {
        switch step {
        case 1: session.count()
        case .some: session.undo()
        case nil: break
        }
    }
}
