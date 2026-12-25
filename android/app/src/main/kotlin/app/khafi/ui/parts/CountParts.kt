package app.khafi.ui.parts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import app.khafi.core.Signal
import app.khafi.data.Tasbih
import app.khafi.feel.Haptics
import app.khafi.ui.CountState
import app.khafi.ui.motion.Anchor
import app.khafi.ui.motion.Odometer
import app.khafi.ui.motion.SpringValue
import app.khafi.ui.motion.Springs
import app.khafi.ui.motion.trimRoll
import app.khafi.ui.theme.Khafi
import kotlinx.coroutines.delay
import kotlin.math.abs

/** Which phrase of which round this is, counting on forever. */
val Tasbih.stage: Int
    get() {
        val started = if (position.complete) position.rounds - 1 else position.rounds
        return started * dhikr.phases.size + position.phase
    }

private data class Slot(val stage: Int, val count: Int, val target: Int?)

/**
 * The big number. Inside a phrase the wheels turn. Between phrases the old number
 * finishes on its target and leaves while a fresh zero arrives.
 */
@Composable
fun CountNumber(tasbih: Tasbih, style: TextStyle, color: Color, anchor: Anchor, modifier: Modifier = Modifier) {
    val slot = Slot(tasbih.stage, tasbih.position.count, tasbih.position.target)
    val current = rememberUpdatedState(slot.stage)
    AnimatedContent(
        targetState = slot,
        modifier = modifier.trimRoll(),
        contentKey = { it.stage },
        contentAlignment = if (anchor == Anchor.Start) Alignment.CenterStart else Alignment.Center,
        transitionSpec = {
            val forward = targetState.stage > initialState.stage
            val sign = if (forward) 1 else -1
            (slideInVertically(Springs.smooth()) { it / 2 * sign } + fadeIn(tween(220, 90)) + scaleIn(Springs.smooth(), 0.8f))
                .togetherWith(slideOutVertically(Springs.smooth()) { -it / 2 * sign } + fadeOut(tween(260, 60)) + scaleOut(Springs.smooth(), 0.9f))
                .using(SizeTransform(clip = false))
        },
        label = "stage",
    ) { shown ->
        val goal = when {
            shown.stage == current.value -> shown.count
            shown.stage < current.value -> shown.target ?: shown.count
            else -> 0
        }
        val spring = remember { SpringValue(goal.toFloat()) }
        LaunchedEffect(goal) {
            if (abs(goal - spring.value) > 4) spring.aim(goal.toFloat(), 45f, 1f) else spring.aim(goal.toFloat(), 600f, 0.8f)
        }
        LaunchedEffect(Unit) { spring.run() }
        // Already huge, so it ignores the system font scale and always fits.
        val fixed = style.copy(fontSize = style.fontSize / LocalDensity.current.fontScale)
        val places = maxOf(2, "${maxOf(shown.target ?: 0, shown.count)}".length)
        Odometer({ spring.value }, shown.count, fixed, color, anchor = anchor, places = places)
    }
}

/** Crossfades a phrase upwards when the dhikr moves on. */
@Composable
fun <T> Moving(state: T, modifier: Modifier = Modifier, align: Alignment = Alignment.Center, content: @Composable (T) -> Unit) {
    AnimatedContent(
        targetState = state,
        modifier = modifier,
        contentAlignment = align,
        transitionSpec = {
            (slideInVertically(Springs.smooth()) { it / 3 } + fadeIn(tween(280, 80)))
                .togetherWith(slideOutVertically(Springs.smooth()) { -it / 3 } + fadeOut(tween(160)))
                .using(SizeTransform(clip = false))
        },
        label = "moving",
    ) { content(it) }
}

/** Undo, pocket and reset. After a reset the last button offers the count back. */
@Composable
fun CountControls(state: CountState, canUndo: Boolean, onPocket: () -> Unit, modifier: Modifier = Modifier) {
    LaunchedEffect(state.beforeReset) {
        if (state.beforeReset != null) {
            delay(6000)
            state.dismissRestore()
        }
    }
    Row(modifier, Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        IconButton(Icons.Undo, "Undo", size = 56.dp, touch = null, enabled = canUndo) { state.undo() }
        IconButton(Icons.Pocket, "Pocket mode", size = 56.dp, onClick = onPocket)
        AnimatedContent(
            state.beforeReset,
            transitionSpec = {
                (fadeIn(tween(180, 60)) + scaleIn(Springs.bouncy(), 0.7f))
                    .togetherWith(fadeOut(tween(120)))
                    .using(SizeTransform(clip = false) { _, _ -> Springs.quick() })
            },
            contentAlignment = Alignment.CenterStart,
            label = "reset",
        ) { before ->
            if (before == null) {
                IconButton(Icons.Restart, "Reset", size = 56.dp, touch = null) { state.reset() }
            } else {
                MainButton("Restore $before") { state.restore() }
            }
        }
    }
}

/** One bar per phrase, so you can see which of the three you are on. A free count has none. */
@Composable
fun PhaseBars(tasbih: Tasbih, modifier: Modifier = Modifier) {
    val phases = tasbih.dhikr.phases
    if (tasbih.dhikr.round == null) return
    val colors = Khafi.colors
    val fill = remember { SpringValue(0f, 300f, 0.9f) }
    val done = tasbih.position.phase + tasbih.position.progress
    LaunchedEffect(done) { fill.aim(done) }
    LaunchedEffect(Unit) { fill.run() }
    Canvas(modifier.fillMaxWidth().height(6.dp)) {
        val gap = 6.dp.toPx()
        val width = (size.width - gap * (phases.size - 1)) / phases.size
        val radius = CornerRadius(size.height / 2)
        phases.indices.forEach { i ->
            val x = i * (width + gap)
            drawRoundRect(colors.line, Offset(x, 0f), Size(width, size.height), radius)
            val part = (fill.value - i).coerceIn(0f, 1f)
            if (part > 0f) drawRoundRect(colors.accent, Offset(x, 0f), Size((width * part).coerceAtLeast(size.height), size.height), radius)
        }
    }
}

/** A signal drawn the way it feels. A light runs along it each time [plays] goes up. */
@Composable
fun SignalShape(signal: Signal, plays: Int, modifier: Modifier = Modifier) {
    val colors = Khafi.colors
    val shape = remember(signal) { Haptics.shape(signal) }
    val total = remember(shape) { shape.sumOf { it.first }.toFloat() }
    val head = remember { Animatable(1f) }
    LaunchedEffect(plays) {
        if (plays > 0) {
            head.snapTo(0f)
            head.animateTo(1f, tween(maxOf(total.toInt(), 160), easing = LinearEasing))
        }
    }
    Canvas(modifier.fillMaxWidth().height(32.dp)) {
        // Every shape shares one time scale, so long really looks long.
        val scale = size.width / 1250f
        val bar = 3.dp.toPx()
        val step = bar * 1.7f
        var x = 0f
        while (x < size.width) {
            val ms = x / scale
            var t = 0f
            val level = shape.firstOrNull { t += it.first; ms < t }?.second ?: 0
            val lit = level > 0
            val passed = head.value >= 1f || ms <= head.value * total
            val height = if (lit) size.height * (0.25f + 0.75f * level / 255f) else bar
            drawRoundRect(
                color = if (lit && passed) colors.accentInk else colors.line,
                topLeft = Offset(x, (size.height - height) / 2),
                size = Size(bar, height),
                cornerRadius = CornerRadius(bar / 2),
            )
            x += step
        }
    }
}
