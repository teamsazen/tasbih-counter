package app.khafi.ui.strand

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import app.khafi.core.Counter
import app.khafi.core.Signal
import app.khafi.data.Tasbih
import app.khafi.ui.motion.SpringValue
import app.khafi.ui.theme.Khafi
import app.khafi.ui.theme.bead
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Where the beads are. The strand follows the running total on a spring, and [pull]
 * is how far the thumb is dragging the next bead, measured in beads.
 */
@Stable
class StrandMotion(start: Int) {
    val place = SpringValue(start.toFloat())
    val swing = SpringValue(0f, stiffness = 90f, damping = 0.2f)
    private val drop = Animatable(0f)
    private var pull by mutableFloatStateOf(0f)
    private var total = start

    val value get() = place.value + pull
    val entered get() = drop.value

    suspend fun enter() = drop.animateTo(1f, tween(ENTER_MS, easing = LinearEasing))

    fun follow(total: Int) {
        // A reset runs the beads back in one sweep instead of a snap.
        val far = abs(total - place.value) > 4
        this.total = total
        if (far) place.aim(total.toFloat(), 45f, 1f) else place.aim(total.toFloat(), 520f, 0.68f)
    }

    fun nudge(direction: Float) = swing.kick(direction * 5f)

    /** Calls [onStep] with 1 or -1 each time a bead slips past the thumb. */
    fun drag(beads: Float, onStep: (Int) -> Boolean) {
        pull += beads
        val step = when {
            pull >= 0.55f -> 1
            pull <= -0.8f -> -1
            else -> return
        }
        if (onStep(step)) {
            pull -= step
            place.shift(step.toFloat())
        } else {
            pull = pull.coerceIn(-0.8f, 0.55f)
        }
    }

    fun release() {
        place.shift(pull)
        pull = 0f
        place.aim(total.toFloat())
    }
}

@Composable
fun rememberStrandMotion(total: Int): StrandMotion {
    val motion = remember { StrandMotion(total) }
    LaunchedEffect(total) { motion.follow(total) }
    LaunchedEffect(Unit) {
        launch { motion.place.run() }
        launch { motion.swing.run() }
        motion.enter()
    }
    return motion
}

val BeadSize = 62.dp

private const val ENTER_MS = 950

/** Falls, bumps the bead below and comes to rest at exactly 1. */
private fun landing(t: Float): Float = when {
    t <= 0f -> 0f
    t >= 1f -> 1f
    else -> 1f - exp(-6.5f * t) * cos(8.5f * t) * (1f - t * t * t)
}

/** The cord seen up close: beads waiting above the thumb, counted ones resting below. */
@Composable
fun StrandCanvas(tasbih: Tasbih, motion: StrandMotion, modifier: Modifier = Modifier, x: Float = 0.78f, thumb: Float = 0.56f) {
    val palette = Khafi.colors
    val beads = rememberBeads(tasbih.material)
    val dhikr = tasbih.dhikr
    val marks = remember(dhikr) { HashMap<Int, Signal>() }

    Canvas(modifier) {
        val size1 = BeadSize.toPx()
        val pitch = size1 * 1.015f
        val gap = size1 * 1.55f
        val h = size.height
        val anchor = h * thumb
        val p = motion.value
        val sway = motion.swing.value * 22.dp.toPx()

        fun cordX(y: Float): Float {
            val t = (y / h).coerceIn(-0.2f, 1.2f)
            return size.width * x + 9.dp.toPx() * sin(t * PI.toFloat() * 1.5f + 0.5f) + sway * sin(t * PI.toFloat())
        }

        val cord = Path().apply {
            moveTo(cordX(-20f), -20f)
            var y = 0f
            while (y <= h + 24) { lineTo(cordX(y), y); y += 24f }
        }
        drawPath(cord, palette.ink, alpha = 0.55f, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))

        // d is the distance in beads from the next one to be counted.
        fun yOf(d: Float): Float = when {
            d >= 0f -> anchor - gap / 2 - d * pitch
            d <= -1f -> anchor + gap / 2 + (-d - 1f) * pitch
            else -> {
                val t = -d
                val e = t * t * (3 - 2 * t)
                anchor - gap / 2 + gap * e
            }
        }

        val first = (p - (h - anchor) / pitch - 2).toInt().coerceAtLeast(0)
        val last = (p + anchor / pitch + 2).toInt()
        for (index in last downTo first) {
            val d = index - p
            // Waiting beads drop in from above, the lowest one first.
            val order = ((d + 1f) / 9f).coerceIn(0f, 1f) * 0.45f
            val fall = if (d >= -1f) -h * 0.8f * (1f - landing((motion.entered - order) / 0.55f)) else h * 0.4f * (1f - landing(motion.entered))
            val y = yOf(d) + fall
            if (y < -size1 * 1.2f || y > h + size1 * 1.2f) continue
            val center = Offset(cordX(y), y)
            bead(beads, index, center, size1, palette, tasbih.material.bead)
            val mark = marks.getOrPut(index) { Counter.signal(dhikr, index + 1) }
            if (mark != Signal.Tick) {
                val thick = 7.dp.toPx()
                val wide = size1 * if (mark == Signal.Complete) 0.86f else 0.62f
                collar(center + Offset(0f, -size1 / 2), wide, thick)
                if (mark == Signal.Complete) collar(center + Offset(0f, -size1 / 2 - thick * 1.1f), wide * 0.6f, thick)
            }
        }
    }
}
