package app.khafi.ui.drape

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.hypot

/**
 * The line of a cord held up at both sides, measured along its length from [low], its
 * lowest point. [half] is half its width and [sag] how far it hangs down.
 */
class DrapeCurve(private val low: Offset, private val half: Float, private val sag: Float) {
    /** Length along the cord for evenly spaced steps to the side. */
    private val lengths = FloatArray(STEPS + 1).also { lengths ->
        var last = Offset.Zero
        for (step in 1..STEPS) {
            val part = step / STEPS.toFloat()
            val point = Offset(half * part, sag * part * part)
            lengths[step] = lengths[step - 1] + hypot(point.x - last.x, point.y - last.y)
            last = point
        }
    }

    val length get() = lengths[STEPS]

    /** The point [distance] along the cord, to the right when it is positive. */
    fun point(distance: Float): Offset {
        val x = side(distance)
        return Offset(low.x + x, low.y - sag * (x / half) * (x / half))
    }

    /** How steep the cord is there, in degrees. */
    fun angle(distance: Float): Float = Math.toDegrees(-atan(2.0 * sag * side(distance) / (half * half))).toFloat()

    private fun side(distance: Float): Float {
        val along = abs(distance)
        val step = lengths.indexOfFirst { it >= along }
        val x = when {
            step == 0 -> 0f
            step < 0 -> half + along - length
            else -> half * (step - 1 + (along - lengths[step - 1]) / (lengths[step] - lengths[step - 1])) / STEPS
        }
        return if (distance < 0) -x else x
    }

    private companion object {
        const val STEPS = 60
    }
}
