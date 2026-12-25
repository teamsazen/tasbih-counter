import SwiftUI

/// Type, springs and spacing shared by every screen.
enum Style {
    static let title = Font.system(.largeTitle, weight: .bold).width(.condensed)
    static let margin = 24.0

    /// Settles without overshoot.
    static let smooth = Animation.spring(duration: 0.4, bounce: 0)
    /// Only for things a finger threw.
    static let lively = Animation.spring(duration: 0.4, bounce: 0.2)

    static func number(_ size: Double) -> Font {
        .system(size: size, weight: .bold).width(.compressed)
    }

    static func arabic(_ size: Double, relativeTo style: Font.TextStyle = .title) -> Font {
        .custom("Reem Kufi", size: size, relativeTo: style)
    }
}
