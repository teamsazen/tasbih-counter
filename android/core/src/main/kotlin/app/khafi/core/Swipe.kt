package app.khafi.core

import kotlin.math.abs

/**
 * One swipe moves one bead, however far or fast the finger goes. The bead stays
 * under the finger, and slips past the thumb halfway. Everything is in beads.
 */
class Swipe(private val canGoBack: Boolean) {
    private var travel = 0f

    /** The bead this swipe moved: 1, -1, or 0 when there was none to take back. */
    var step: Int? = null
        private set

    /** How far the beads have moved since the swipe began. */
    val shown: Float
        get() {
            val low = if (canGoBack && step != 1) -1f else 0f
            val high = if (step == -1) 0f else 1f
            return when {
                travel > high -> high + resist(travel - high)
                travel < low -> low - resist(low - travel)
                else -> travel
            }
        }

    /** Follows the finger. Returns the step at the moment the bead slips past, once in a swipe. */
    fun move(by: Float): Int? {
        travel += by
        return settle(travel)
    }

    /** A short flick counts too, if that is where it was going. */
    fun lift(velocity: Float): Int? = settle(travel + velocity * GLIDE)

    private fun settle(place: Float): Int? {
        if (step != null || abs(place) < EDGE || place * travel <= 0) return null
        step = if (place > 0) 1 else if (canGoBack) -1 else 0
        return step
    }

    private companion object {
        /** Half a bead of travel takes it past the thumb. */
        const val EDGE = 0.5f

        /** How long a flick would have gone on, in seconds. */
        const val GLIDE = 0.12f

        /** Gives less and less, up to a third of a bead. */
        fun resist(over: Float) = over / (1 + 3 * over)
    }
}
