import TasbihCore

struct AppSettings: Codable, Equatable {
    var design = Design.strand
    var beads = BeadMaterial.onyx
    var theme = ThemeMode.system
    var vibration = true
    var strength = Strength.medium
    /// Stops that feel like any other count.
    var quietAt: Set<Stop> = []
    var sound = false
    var keepAwake = true

    subscript(vibratesAt stop: Stop) -> Bool {
        get { !quietAt.contains(stop) }
        set {
            if newValue { quietAt.remove(stop) } else { quietAt.insert(stop) }
        }
    }
}
