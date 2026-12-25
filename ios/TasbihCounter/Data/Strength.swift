enum Strength: String, CaseIterable, Codable, Identifiable {
    case soft, medium, strong

    var id: Self { self }

    var label: String {
        switch self {
        case .soft: "Soft"
        case .medium: "Medium"
        case .strong: "Strong"
        }
    }

    var scale: Double {
        switch self {
        case .soft: 0.55
        case .medium: 0.8
        case .strong: 1
        }
    }
}
