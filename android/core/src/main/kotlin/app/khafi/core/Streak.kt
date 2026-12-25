package app.khafi.core

/** Days are epoch days. Today still being empty does not break a streak. */
object Streak {
    fun current(days: Set<Long>, today: Long): Int {
        var day = if (today in days) today else today - 1
        var length = 0
        while (day in days) {
            length++
            day--
        }
        return length
    }

    fun best(days: Set<Long>): Int = days
        .filter { it - 1 !in days }
        .maxOfOrNull { start -> generateSequence(start) { it + 1 }.takeWhile { it in days }.count() }
        ?: 0
}
