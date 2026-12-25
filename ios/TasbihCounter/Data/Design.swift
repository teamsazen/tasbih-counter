/// The two looks to choose between. Only one of them stays.
enum Design: String, CaseIterable, Codable, Identifiable {
    case strand, drape

    var id: Self { self }

    var label: String {
        switch self {
        case .strand: "Strand"
        case .drape: "Drape"
        }
    }

    var detail: String {
        switch self {
        case .strand: "Pick a hanging tasbih, then pull its beads down"
        case .drape: "Opens ready to count, on a cord held between two hands"
        }
    }
}
