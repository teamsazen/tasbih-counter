package app.khafi.ui.drape

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import app.khafi.core.Counter
import app.khafi.core.Dhikr
import app.khafi.core.Signal
import app.khafi.ui.theme.Khafi
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt

val BeadSize = 78.dp

/** The thumb's place, as parts of the screen. */
const val THUMB_X = 0.5f
const val THUMB_Y = 0.7f

/** How far a bead goes to pass the thumb, in beads. A finger that goes this far takes it along. */
const val GAP = 1.5f

/** How many beads it takes to get noticeably smaller. */
private const val DEPTH = 7f
private const val REACH = 9

/**
 * A cord hanging across the screen. Beads wait on the right and rest on the left. The
 * ones at the thumb are close, the ones at the sides further away and smaller.
 */
@Composable
fun DrapeCanvas(dhikr: Dhikr, motion: CordMotion, modifier: Modifier = Modifier) {
    val palette = Khafi.colors
    val beads = rememberBeads()
    val marks = remember(dhikr) { HashMap<Int, Signal>() }
    val cord = remember { Path() }

    Canvas(modifier) {
        val value = motion.value
        val swing = motion.swing.value
        val near = BeadSize.toPx()
        // On the way in the cord is let down from above and settles into its curve.
        val lift = 1f - settle(motion.entered)
        val curve = DrapeCurve(
            low = Offset(size.width * THUMB_X + swing * 5.dp.toPx(), size.height * (THUMB_Y - 0.5f * lift) + abs(swing) * 5.dp.toPx()),
            half = size.width * 0.56f,
            sag = size.height * 0.19f * (1f - 0.6f * lift) + abs(swing) * 5.dp.toPx(),
        )

        cord.rewind()
        for (i in -40..40) {
            val at = curve.point(curve.length * i / 40f)
            if (i == -40) cord.moveTo(at.x, at.y) else cord.lineTo(at.x, at.y)
        }
        drawPath(cord, palette.ink, alpha = 0.55f, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))

        fun draw(index: Int) {
            if (index < 0) return
            val distance = index - value
            val along = near * offset(distance)
            if (abs(along) > curve.length + near) return
            val diameter = near * exp(-maxOf(0f, distance, -distance - 1f) / DEPTH)
            bead(beads, index, curve.point(along), diameter, palette)

            val mark = marks.getOrPut(index) { Counter.signal(dhikr, index + 1) }
            if (mark == Signal.Tick) return
            val wide = diameter * if (mark == Signal.Complete) 0.86f else 0.62f
            for (ring in 0..(if (mark == Signal.Complete) 1 else 0)) {
                val spot = along + diameter / 2 + ring * diameter * 0.12f
                val at = curve.point(spot)
                rotate(curve.angle(spot) + 90f, at) { collar(at, if (ring == 0) wide else wide * 0.6f, diameter * 0.11f) }
            }
        }

        // Far beads first, so the near ones lie over them.
        val nearest = value.roundToInt()
        for (away in REACH downTo 0) {
            draw(nearest - 1 - away)
            draw(nearest + away)
        }
    }
}

/** Length along the cord, in beads, from the thumb to a bead [distance] beads away from being counted. */
private fun offset(distance: Float): Float {
    // Adds up the shrinking beads in between.
    fun length(beads: Float) = DEPTH * (1f - exp(-beads / DEPTH))
    return when {
        distance >= 0f -> GAP / 2 + length(distance)
        distance <= -1f -> -GAP / 2 - length(-distance - 1f)
        // Even, so the bead stays exactly under the finger.
        else -> GAP / 2 + GAP * distance
    }
}

private fun settle(t: Float): Float = if (t >= 1f) 1f else 1f - exp(-6f * t) * cos(7f * t) * (1f - t * t * t)
