package app.khafi.ui.strand

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import app.khafi.ui.theme.Khafi
import app.khafi.ui.theme.Palette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

private const val BEADS = 33

/** The loop's place on screen, as parts of the height. */
const val LOOP_MIDDLE = 0.35f
private const val LOOP_HALF = 0.225f

/** Bead centres on a hanging loop, evenly spaced, in a box where the loop is 2 tall. */
private val loopPoints: List<Offset> = run {
    // A teardrop: round where it hangs, pinched where the ends meet.
    fun at(t: Float) = Offset(0.74f * sin(t) * cos(t / 2).let { if (it < 0) -it else it }.pow(0.55f), -cos(t))
    val dense = (0..2000).map { at((-PI + 2 * PI * it / 2000).toFloat()) }
    val lengths = dense.zipWithNext { a, b -> hypot(b.x - a.x, b.y - a.y) }
    val pitch = lengths.sum() / (BEADS + 1)
    val points = ArrayList<Offset>()
    var travelled = 0f
    dense.drop(1).forEachIndexed { index, point ->
        travelled += lengths[index]
        if (travelled >= pitch * (points.size + 1) && points.size < BEADS) points += point
    }
    points
}

/**
 * A whole tasbih hanging from the top of the screen. [lean] is in degrees and swings
 * the lower beads further than the upper ones, the way a loose cord does.
 */
@Composable
fun HangingLoop(
    lean: () -> Float,
    modifier: Modifier = Modifier,
    ghost: Boolean = false,
) {
    val palette = Khafi.colors
    val beads = rememberBeads()
    Canvas(modifier) {
        val unit = size.height * LOOP_HALF
        val middle = Offset(size.width / 2, size.height * LOOP_MIDDLE)
        val angle = lean() * PI.toFloat() / 180f
        val diameter = unit * 0.152f

        fun place(p: Offset): Offset {
            val down = (p.y + 1f) / 2f
            val a = angle * (0.35f + 0.75f * down)
            val fromTop = Offset(p.x, p.y + 1f)
            val turned = Offset(fromTop.x * cos(a) - fromTop.y * sin(a), fromTop.x * sin(a) + fromTop.y * cos(a))
            return middle + Offset(turned.x, turned.y - 1f) * unit
        }

        val points = loopPoints.map(::place)
        // It hangs from somewhere above the screen.
        drawLine(palette.ink, Offset(middle.x, 0f), middle - Offset(0f, unit), 2.dp.toPx(), alpha = if (ghost) 0.2f else 0.5f)
        for (i in points.indices) {
            drawLine(palette.ink, points[i], points[(i + 1) % points.size].let { if (i == points.lastIndex) place(Offset(0f, 1.02f)) else it }, 2.dp.toPx(), alpha = if (ghost) 0.2f else 0.5f)
        }
        val knot = place(Offset(0f, 1.05f))
        drawLine(palette.ink, points.first(), knot, 2.dp.toPx(), alpha = if (ghost) 0.2f else 0.5f)
        if (ghost) {
            points.forEach { drawCircle(palette.ink, diameter * 0.44f, it, alpha = 0.32f, style = Stroke(1.5.dp.toPx())) }
            drawCircle(palette.ink, diameter * 0.6f, knot, alpha = 0.32f, style = Stroke(1.5.dp.toPx()))
        } else {
            tassel(knot, unit, angle, palette)
            points.forEachIndexed { index, point -> bead(beads, index, point, diameter, palette) }
            bead(beads, 2, knot, diameter * 1.42f, palette)
            collar(knot + Offset(0f, diameter * 0.76f), diameter * 0.8f, diameter * 0.24f)
        }
    }
}

private fun DrawScope.tassel(knot: Offset, unit: Float, angle: Float, palette: Palette) {
    val start = knot + Offset(0f, unit * 0.12f)
    val threads = 13
    for (i in 0 until threads) {
        val spread = (i - (threads - 1) / 2f) / threads
        val length = unit * (0.36f - 0.05f * kotlin.math.abs(spread))
        val a = angle * 1.6f
        val end = start + Offset(spread * unit * 0.2f - sin(a) * length, cos(a) * length)
        val color = if (i % 3 == 0) palette.ink else palette.bead
        drawLine(color, start + Offset(spread * unit * 0.06f, 0f), end, 2.2.dp.toPx(), StrokeCap.Round, alpha = 0.9f)
    }
}

/** Degrees of a slow, barely there sway, as if in still air. */
@Composable
fun rememberSway(): State<Float> = rememberInfiniteTransition(label = "sway").animateFloat(
    initialValue = -SWAY,
    targetValue = SWAY,
    animationSpec = infiniteRepeatable(tween(2600, easing = EaseInOutSine), RepeatMode.Reverse),
    label = "sway",
)

private const val SWAY = 1.1f
