package app.khafi.ui.drape

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.khafi.core.Phase
import app.khafi.core.Signal
import app.khafi.data.Tasbih
import app.khafi.feel.Touch
import app.khafi.ui.CountState
import app.khafi.ui.motion.LocalHaptics
import app.khafi.ui.motion.pressable
import app.khafi.ui.parts.CountControls
import app.khafi.ui.parts.CountNumber
import app.khafi.ui.parts.IconButton
import app.khafi.ui.parts.Icons
import app.khafi.ui.parts.Moving
import app.khafi.ui.parts.PhaseBars
import app.khafi.ui.parts.Words
import app.khafi.ui.motion.Anchor
import app.khafi.ui.theme.Khafi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The app opens here, on the dhikr used last, ready to count. Beads come along the cord
 * from the right, pass the thumb at its lowest point and rest on the left.
 */
@Composable
fun DrapeScreen(
    tasbih: Tasbih,
    tasbihs: List<Tasbih>,
    today: Int,
    state: CountState,
    onPhrase: (Phase) -> Unit,
    onChoose: (Tasbih) -> Unit,
    onEdit: () -> Unit,
    onNew: () -> Unit,
    onPocket: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
) {
    val colors = Khafi.colors
    val type = Khafi.type
    val haptics = LocalHaptics.current
    val motion = rememberCordMotion(tasbih.id, tasbih.total)
    val scope = rememberCoroutineScope()
    val flood = remember { Animatable(1f) }
    val position = tasbih.position
    var choosing by remember { mutableStateOf(false) }

    // Feel the beads arrive.
    LaunchedEffect(motion) {
        delay(300)
        haptics.touch(Touch.Land)
    }
    LaunchedEffect(state, state.beats) {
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

    BoxWithConstraints(
        Modifier.fillMaxSize().background(colors.ground).drawBehind {
            // A set sends one ring of light out from the thumb.
            val t = flood.value
            if (t < 1f) {
                drawCircle(
                    colors.accent,
                    radius = size.height * 0.95f * (1f - (1f - t) * (1f - t)),
                    center = Offset(size.width * THUMB_X, size.height * THUMB_Y),
                    alpha = 0.22f * (1f - t),
                )
            }
        },
    ) {
        val short = maxHeight < 700.dp
        DrapeCanvas(tasbih.dhikr, motion, Modifier.fillMaxSize())
        CountSurface(state, motion, "${tasbih.phase.latin}, ${position.count}", Modifier.fillMaxSize())

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.padding(start = 4.dp).weight(1f)) {
                    Words("$today", type.heading)
                    Words("today", type.label, color = colors.mute)
                }
                IconButton(Icons.History, "History", onClick = onHistory)
                Spacer(Modifier.padding(4.dp))
                IconButton(Icons.Settings, "Settings", onClick = onSettings)
            }
            Column(
                Modifier.pressable(label = "Change dhikr") { choosing = true }.padding(horizontal = 24.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Moving(tasbih.phase, align = Alignment.TopCenter) { phrase ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Words(phrase.arabic, type.arabic.copy(textAlign = TextAlign.Center), maxLines = 2)
                        Words(phrase.latin, type.heading.copy(textAlign = TextAlign.Center))
                        if (phrase.meaning.isNotEmpty() && !short) {
                            Words(phrase.meaning, type.label.copy(textAlign = TextAlign.Center), color = colors.mute)
                        }
                    }
                }
                Icon(Icons.Down, null, Modifier.size(24.dp), colors.mute)
            }
            val size = when {
                position.count >= 1000 -> 104.sp
                short -> 120.sp
                else -> 160.sp
            }
            CountNumber(tasbih, type.number.copy(fontSize = size), colors.ink, Anchor.Center, Modifier.padding(top = 8.dp))
            Moving(position.target to position.rounds) { (target, rounds) ->
                Words(
                    buildString {
                        append(if (target == null) "Free count" else "of $target")
                        if (rounds > 0) append("  ·  $rounds ${if (rounds == 1) "round" else "rounds"}")
                    },
                    type.heading,
                    color = colors.mute,
                )
            }
            Spacer(Modifier.weight(1f))
            PhaseBars(tasbih, Modifier.fillMaxWidth(0.5f))
            CountControls(state, tasbih.total > 0, onPocket, Modifier.padding(top = 24.dp, bottom = 20.dp))
        }
    }

    if (choosing) {
        DhikrSheet(
            tasbihs, tasbih,
            onPhrase = onPhrase,
            onTasbih = onChoose,
            onEdit = onEdit,
            onNew = onNew,
            onClose = { choosing = false },
        )
    }
}
