/// Days are counted from 1970. Today still being empty does not break a streak.
public enum Streak {
    public static func current(_ days: Set<Int>, today: Int) -> Int {
        var day = days.contains(today) ? today : today - 1
        var length = 0
        while days.contains(day) {
            length += 1
            day -= 1
        }
        return length
    }

    public static func best(_ days: Set<Int>) -> Int {
        days.filter { !days.contains($0 - 1) }
            .map { start in sequence(first: start) { $0 + 1 }.prefix { days.contains($0) }.reduce(0) { length, _ in length + 1 } }
            .max() ?? 0
    }
}
