package app.khafi.data

import app.khafi.core.Streak

data class Stats(val total: Int, val week: Int, val streak: Int, val best: Int)

fun History.onDay(day: Long): Int = this[day]?.values?.sum() ?: 0

fun History.stats(today: Long): Stats {
    val days = keys.filterTo(HashSet()) { onDay(it) > 0 }
    return Stats(
        total = values.sumOf { it.values.sum() },
        week = (today - 6..today).sumOf { onDay(it) },
        streak = Streak.current(days, today),
        best = Streak.best(days),
    )
}
