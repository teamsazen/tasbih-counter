import TasbihCore

struct Stats: Equatable {
    let total: Int
    let week: Int
    let streak: Int
    let best: Int

    init(days: [Int: [Int: Int]], today: Int) {
        let sums = days.mapValues { $0.values.reduce(0, +) }.filter { $0.value > 0 }
        let counted = Set(sums.keys)
        total = sums.values.reduce(0, +)
        week = (today - 6...today).reduce(0) { $0 + (sums[$1] ?? 0) }
        streak = Streak.current(counted, today: today)
        best = Streak.best(counted)
    }
}
