package app.khafi.ui.strand

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.khafi.core.Signal
import app.khafi.data.Tasbih
import app.khafi.feel.Touch
import app.khafi.ui.CountState
import app.khafi.ui.motion.Anchor
import app.khafi.ui.motion.LocalHaptics
import app.khafi.ui.parts.CountControls
import app.khafi.ui.parts.CountNumber
import app.khafi.ui.parts.IconButton
import app.khafi.ui.parts.Icons
import app.khafi.ui.parts.Moving
import app.khafi.ui.parts.PhaseBars
import app.khafi.ui.parts.Words
import app.khafi.ui.theme.Khafi
import app.khafi.ui.travels
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The counter as a cord of beads. Tap anywhere, or put a thumb down and pull
 * beads through one after another.
 */
@Composable
fun StrandCounter(tasbih: Tasbih, state: CountState, onBack: () -> Unit, onPocket: () -> Unit) {
    val colors = Khafi.colors
    val type = Khafi.type
    val motion = rememberStrandMotion(tasbih.total)
    val haptics = LocalHaptics.current
    val scope = rememberCoroutineScope()
    val flood = remember { Animatable(1f) }
    val position = tasbih.position

    // Feel the beads arrive.
    LaunchedEffect(Unit) {
        delay(300)
        haptics.touch(Touch.Land)
    }
    LaunchedEffect(state.beats) {
        if (state.beats == 0) return@LaunchedEffect
        motion.nudge(if (state.beats % 2 == 0) 0.7f else -0.7f)
        if (state.lastSignal != Signal.Tick) {
            motion.nudge(if (state.lastSignal == Signal.Complete) 3f else 1.6f)
            val length = if (state.lastSignal == Signal.Complete) 1300 else 750
            scope.launch {
                flood.snapTo(0f)
                flood.animateTo(1f, tween(length))
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.ground)
            .drawBehind {
                // A set sends one ring of light out from the thumb.
                val t = flood.value
                if (t < 1f) {
                    val ease = 1f - (1f - t) * (1f - t)
                    drawCircle(
                        colors.accent,
                        radius = size.height * 0.95f * ease,
                        center = Offset(size.width * 0.78f, size.height * 0.56f),
                        alpha = 0.22f * (1f - t),
                    )
                }
            }
            .semantics {
                contentDescription = "${tasbih.phase.latin}, ${position.count}"
                onClick("Count") { state.count() }
            }
            .pointerInput(state) {
                val pitch = BeadSize.toPx() * 1.015f
                val edge = 20.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown()
                    // The outer edges belong to the back gesture.
                    if (down.position.x < edge || down.position.x > size.width - edge) return@awaitEachGesture
                    state.count()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        motion.drag(change.positionChange().y / pitch) { step -> if (step > 0) state.count() else state.undo() }
                        change.consume()
                    }
                    motion.release()
                }
            },
    ) {
        StrandCanvas(tasbih, motion, Modifier.fillMaxSize())

        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(start = 24.dp, top = 8.dp, bottom = 24.dp)) {
            IconButton(Icons.Back, "Back", onClick = onBack)
            Spacer(Modifier.height(32.dp))
            Moving(position.phase, align = Alignment.TopStart) { index ->
                val phrase = tasbih.dhikr.phases[index]
                Column(Modifier.fillMaxWidth(0.62f), Arrangement.spacedBy(4.dp)) {
                    Words(phrase.arabic, type.arabic, if (index == 0) Modifier.travels("arabic-${tasbih.id}") else Modifier)
                    Words(phrase.latin, type.heading)
                    if (phrase.meaning.isNotEmpty()) Words(phrase.meaning, type.body, color = colors.mute)
                }
            }
            Spacer(Modifier.weight(1f))
            val wide = maxOf(position.target ?: 100, position.count) >= 100
            val number = type.number.copy(fontSize = if (wide) 132.sp else 188.sp)
            CountNumber(tasbih, number, colors.ink, Anchor.Start, Modifier.offset(x = (-4).dp))
            Moving(position.target to position.rounds, align = Alignment.TopStart) { (target, rounds) ->
                Words(
                    buildString {
                        append(if (target == null) "Free count" else "of $target")
                        if (rounds > 0) append("  ·  $rounds ${if (rounds == 1) "round" else "rounds"}")
                    },
                    type.heading,
                    color = colors.mute,
                )
            }
            PhaseBars(tasbih, Modifier.padding(top = 20.dp).fillMaxWidth(0.55f))
            Spacer(Modifier.height(32.dp))
            Box(contentAlignment = Alignment.BottomStart) {
                CountControls(state, tasbih.total > 0, onPocket)
            }
        }
        AnimatedVisibility(
            position.complete && state.beats > 0,
            Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 88.dp, top = 22.dp),
            enter = fadeIn(tween(300, 200)) + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
        ) { Words("Round complete", type.heading) }
    }
}
