package app.khafi.core

/** What the hand should feel after a count. */
enum class Signal { Tick, Set, Complete }

/** The places in a round that signal: 33, 66 and 100 in a round of a hundred. */
enum class Stop { First, Second, Last }

/** Where a running total sits inside a dhikr. */
data class Position(
    val phase: Int,
    val count: Int,
    val target: Int?,
    val rounds: Int,
    val inRound: Int,
    val complete: Boolean,
) {
    val progress: Float
        get() = if (target == null) 0f else count / target.toFloat()
}

/**
 * The counting rules. The only stored state is a running total, so undo is
 * always total - 1 and touch, volume keys and the widget cannot disagree.
 */
object Counter {

    /** Set signals this close to the end are dropped so 99 and 100 don't blur together. */
    private const val QUIET_BEFORE_END = 3

    fun position(dhikr: Dhikr, total: Int): Position {
        require(total >= 0) { "Total cannot be negative" }
        val round = dhikr.round
            ?: return Position(0, total, null, 0, total, complete = false)
        if (total == 0) return Position(0, 0, dhikr.phases[0].target, 0, 0, complete = false)

        val inRound = (total - 1) % round + 1
        val finished = total / round
        if (inRound == round) {
            val last = dhikr.phases.lastIndex
            val target = dhikr.phases[last].target!!
            return Position(last, target, target, finished, inRound, complete = true)
        }
        var before = 0
        dhikr.phases.forEachIndexed { index, phase ->
            val target = phase.target!!
            if (inRound < before + target) {
                return Position(index, inRound - before, target, finished, inRound, complete = false)
            }
            before += target
        }
        error("Unreachable: $inRound is inside a round of $round")
    }

    /** The signal for the count that brought the total to [total]. */
    fun signal(dhikr: Dhikr, total: Int): Signal {
        if (total <= 0) return Signal.Tick
        val round = dhikr.round
            ?: return if (total % dhikr.lap == 0) Signal.Set else Signal.Tick

        val inRound = (total - 1) % round + 1
        if (inRound == round) return Signal.Complete
        if (dhikr.phases.size > 1) {
            var edge = 0
            val atEdge = dhikr.phases.any { edge += it.target!!; edge == inRound }
            return if (atEdge) Signal.Set else Signal.Tick
        }
        val nearEnd = round - inRound <= QUIET_BEFORE_END
        return if (inRound % dhikr.lap == 0 && !nearEnd) Signal.Set else Signal.Tick
    }

    /**
     * Which stop the count that brought the total to [total] is, or null between stops.
     * A round of 33 or 66 ends on the stop of that number, any other round on the last one.
     * Longer counts go through the three stops again and again.
     */
    fun stop(dhikr: Dhikr, total: Int): Stop? {
        val inRound = dhikr.round?.let { (total - 1) % it + 1 } ?: total
        val nth = when (signal(dhikr, total)) {
            Signal.Tick -> return null
            Signal.Complete -> return when (inRound) {
                dhikr.lap -> Stop.First
                dhikr.lap * 2 -> Stop.Second
                else -> Stop.Last
            }
            Signal.Set -> if (dhikr.phases.size > 1) position(dhikr, total).phase else inRound / dhikr.lap
        }
        return Stop.entries[(nth - 1) % Stop.entries.size]
    }
}
