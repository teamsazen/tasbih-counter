package app.khafi.ui.strand

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.khafi.data.Material
import app.khafi.ui.theme.Palette
import app.khafi.ui.theme.bead
import kotlin.math.PI
import kotlin.math.atan2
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
    material: Material,
    palette: Palette,
    lean: () -> Float,
    modifier: Modifier = Modifier,
    ghost: Boolean = false,
) {
    val beads = rememberBeads(material)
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
            tassel(knot, unit, angle, palette, material)
            points.forEachIndexed { index, point -> bead(beads, index, point, diameter, palette, material.bead) }
            bead(beads, 2, knot, diameter * 1.42f, palette, material.bead)
            collar(knot + Offset(0f, diameter * 0.76f), diameter * 0.8f, diameter * 0.24f)
        }
    }
}

private fun DrawScope.tassel(knot: Offset, unit: Float, angle: Float, palette: Palette, material: Material) {
    val start = knot + Offset(0f, unit * 0.12f)
    val threads = 13
    for (i in 0 until threads) {
        val spread = (i - (threads - 1) / 2f) / threads
        val length = unit * (0.36f - 0.05f * kotlin.math.abs(spread))
        val a = angle * 1.6f
        val end = start + Offset(spread * unit * 0.2f - sin(a) * length, cos(a) * length)
        val color = if (i % 3 == 0) palette.ink else material.bead
        drawLine(color, start + Offset(spread * unit * 0.06f, 0f), end, 2.2.dp.toPx(), StrokeCap.Round, alpha = 0.9f)
    }
}

/** Degrees the phone is tipped sideways, so a loop can keep hanging straight down. */
@Composable
fun rememberTilt(): State<Float> {
    val context = LocalContext.current
    val tilt = remember { mutableFloatStateOf(0f) }
    LifecycleResumeEffect(Unit) {
        val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val gravity = sensors.getDefaultSensor(Sensor.TYPE_GRAVITY)
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            override fun onSensorChanged(event: SensorEvent) {
                val (x, y) = event.values
                // Lying flat, sideways gravity is mostly noise, so it counts for less.
                val upright = (hypot(x, y) / SensorManager.GRAVITY_EARTH).coerceIn(0f, 1f)
                val target = (atan2(x, y.coerceAtLeast(0.5f)) * 180f / PI.toFloat()).coerceIn(-20f, 20f) * upright
                tilt.floatValue += (target - tilt.floatValue) * 0.14f
            }
        }
        if (gravity != null) sensors.registerListener(listener, gravity, SensorManager.SENSOR_DELAY_GAME)
        onPauseOrDispose { sensors.unregisterListener(listener) }
    }
    return tilt
}
