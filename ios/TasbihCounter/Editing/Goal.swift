enum Goal: String, CaseIterable, Identifiable {
    case thirtyThree = "33"
    case ninetyNine = "99"
    case hundred = "100"
    case own = "Own"
    case free = "Free"

    var id: Self { self }

    init(target: Int?) {
        self = switch target {
        case nil: .free
        case 33: .thirtyThree
        case 99: .ninetyNine
        case 100: .hundred
        default: .own
        }
    }
}
