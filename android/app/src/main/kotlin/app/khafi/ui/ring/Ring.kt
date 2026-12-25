package app.khafi.ui.ring

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import app.khafi.core.Signal
import app.khafi.data.Tasbih
import app.khafi.ui.CountState
import app.khafi.ui.motion.SpringValue
import app.khafi.ui.theme.Khafi
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private class Ripple(val strong: Boolean) {
    val t = Animatable(0f)
}

/** The progress ring. It gives under each tap, and blooms when the round is done. */
@Composable
fun RingDial(tasbih: Tasbih, state: CountState, modifier: Modifier = Modifier) {
    val colors = Khafi.colors
    val position = tasbih.position
    val free = position.target == null
    val lap = tasbih.dhikr.lap
    val sweep = remember { SpringValue(0f, 260f, 0.78f) }
    val squeeze = remember { SpringValue(0f, 480f, 0.42f) }
    val scope = rememberCoroutineScope()
    val bloom = remember { Animatable(1f) }
    val ripples = remember { mutableStateListOf<Ripple>() }

    // A free count fills the ring once per lap.
    val goal = when {
        !free -> position.progress
        position.count == 0 -> 0f
        else -> ((position.count - 1) % lap + 1) / lap.toFloat()
    }
    LaunchedEffect(goal) { sweep.aim(goal) }
    LaunchedEffect(Unit) {
        launch { sweep.run() }
        launch { squeeze.run() }
    }
    LaunchedEffect(state.beats) {
        if (state.beats == 0) return@LaunchedEffect
        squeeze.kick(-9f)
        val ripple = Ripple(state.lastSignal != Signal.Tick)
        if (ripples.size > 5) ripples.removeAt(0)
        ripples += ripple
        if (state.lastSignal == Signal.Complete) scope.launch {
            bloom.snapTo(0f)
            bloom.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
        }
        // Not tied to this beat, or the next tap would freeze it halfway.
        scope.launch {
            ripple.t.animateTo(1f, tween(if (ripple.strong) 900 else 520, easing = FastOutSlowInEasing))
            ripples -= ripple
        }
    }

    Canvas(modifier.fillMaxWidth().aspectRatio(1f)) {
        val base = size.minDimension * 0.37f
        val radius = base * (1f + squeeze.value * 0.11f)
        val stroke = 14.dp.toPx()

        drawCircle(
            Brush.radialGradient(listOf(colors.accent.copy(alpha = if (colors.dark) 0.16f else 0.22f), Color.Transparent), radius = base * 1.3f),
            base * 1.3f,
        )
        ripples.forEach { ripple ->
            val t = ripple.t.value
            drawCircle(
                colors.accent,
                radius + stroke / 2 + t * base * if (ripple.strong) 0.6f else 0.26f,
                alpha = (1f - t) * if (ripple.strong) 0.7f else 0.4f,
                style = Stroke((if (ripple.strong) 5.dp else 2.dp).toPx() * (1f - t * 0.7f)),
            )
        }
        drawCircle(colors.surface, radius - stroke * 0.2f)
        drawCircle(colors.line, radius, style = Stroke(stroke))

        val box = Size(radius * 2, radius * 2)
        val corner = Offset(center.x - radius, center.y - radius)
        val turn = sweep.value.coerceIn(0f, 1.02f)
        if (turn > 0.002f) {
            drawArc(colors.accent, -90f, turn * 360f, false, corner, box, style = Stroke(stroke, cap = StrokeCap.Round))
            val a = (turn * 360f - 90f) * PI.toFloat() / 180f
            val head = center + Offset(cos(a), sin(a)) * radius
            drawCircle(colors.accent, stroke * 1.25f, head, alpha = 0.28f)
            drawCircle(if (colors.dark) colors.ink else colors.surface, stroke * 0.26f, head)
        }

        // Small notches where a set signal will be felt.
        val target = position.target
        if (target != null && target > lap && tasbih.dhikr.phases.size == 1) {
            for (n in lap until target - 3 step lap) {
                val a = (n / target.toFloat() * 360f - 90f) * PI.toFloat() / 180f
                val at = Offset(cos(a), sin(a))
                drawLine(colors.mute, center + at * (radius - stroke * 1.5f), center + at * (radius - stroke * 0.95f), 2.dp.toPx(), StrokeCap.Round)
            }
        }

        // One petal per bead of a lap opens out from the ring.
        val b = bloom.value
        if (b < 1f) {
            for (i in 0 until 33) {
                val a = (i / 33f * 2 * PI).toFloat()
                val dir = Offset(cos(a), sin(a))
                val late = ((b - (i % 3) * 0.06f) / 0.85f).coerceIn(0f, 1f)
                val far = radius + stroke + base * 0.62f * (1f - (1f - late) * (1f - late))
                val tail = far - base * 0.2f * sin(late * PI.toFloat())
                drawLine(colors.accent, center + dir * tail, center + dir * far, 4.dp.toPx() * (1f - late * 0.5f), StrokeCap.Round, alpha = (1f - late) * 0.95f)
            }
        }
    }
}

/** A small static ring for cards. */
@Composable
fun MiniRing(progress: Float, modifier: Modifier = Modifier, track: Color = Khafi.colors.line, fill: Color = Khafi.colors.accent) {
    val sweep = remember { SpringValue(0f, 90f, 0.8f) }
    LaunchedEffect(progress) { sweep.aim(progress) }
    LaunchedEffect(Unit) { sweep.run() }
    Canvas(modifier) {
        val stroke = size.minDimension * 0.13f
        val box = Size(size.width - stroke, size.height - stroke)
        val corner = Offset(stroke / 2, stroke / 2)
        drawArc(track, 0f, 360f, false, corner, box, style = Stroke(stroke))
        if (sweep.value > 0.004f) drawArc(fill, -90f, sweep.value * 360f, false, corner, box, style = Stroke(stroke, cap = StrokeCap.Round))
    }
}
