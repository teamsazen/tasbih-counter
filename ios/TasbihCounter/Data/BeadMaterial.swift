/// What the beads are made of.
nonisolated enum BeadMaterial: String, CaseIterable, Codable, Identifiable, Sendable {
    case onyx, jade, amber, carnelian, turquoise, olive, rose, lapis

    var id: Self { self }

    var label: String {
        switch self {
        case .onyx: "Black and white"
        case .jade: "Jade"
        case .amber: "Amber"
        case .carnelian: "Carnelian"
        case .turquoise: "Turquoise"
        case .olive: "Olive wood"
        case .rose: "Rose quartz"
        case .lapis: "Lapis"
        }
    }
}
