package app.khafi.ui.ring

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.khafi.data.Tasbih
import app.khafi.ui.CountState
import app.khafi.ui.motion.Anchor
import app.khafi.ui.motion.Springs
import app.khafi.ui.parts.CountControls
import app.khafi.ui.parts.CountNumber
import app.khafi.ui.parts.IconButton
import app.khafi.ui.parts.Icons
import app.khafi.ui.parts.Moving
import app.khafi.ui.parts.PhaseBars
import app.khafi.ui.parts.Words
import app.khafi.ui.theme.Khafi
import app.khafi.ui.travels

@Composable
fun RingCounter(tasbih: Tasbih, state: CountState, onBack: () -> Unit, onPocket: () -> Unit) {
    val colors = Khafi.colors
    val type = Khafi.type
    val position = tasbih.position
    Box(
        Modifier
            .fillMaxSize()
            .background(colors.ground)
            .semantics {
                contentDescription = "${tasbih.phase.latin}, ${position.count}"
                onClick("Count") { state.count() }
            }
            .pointerInput(state) {
                val edge = 20.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown()
                    if (down.position.x in edge..(size.width - edge)) state.count()
                }
            },
    ) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(Icons.Back, "Back", onClick = onBack)
                Words(tasbih.name, type.heading.copy(textAlign = TextAlign.Center), Modifier.weight(1f).padding(horizontal = 12.dp), maxLines = 1)
                Spacer(Modifier.width(52.dp))
            }
            if (tasbih.dhikr.phases.size > 1) PhaseBars(tasbih, Modifier.padding(top = 24.dp, start = 40.dp, end = 40.dp))
            Spacer(Modifier.weight(0.7f))
            Moving(position.phase) { index ->
                val phrase = tasbih.dhikr.phases[index]
                Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(4.dp), Alignment.CenterHorizontally) {
                    Words(phrase.arabic, type.arabic, if (index == 0) Modifier.travels("arabic-${tasbih.id}") else Modifier)
                    Words(phrase.latin, type.heading.copy(textAlign = TextAlign.Center))
                    if (phrase.meaning.isNotEmpty()) Words(phrase.meaning, type.body.copy(textAlign = TextAlign.Center), color = colors.mute)
                }
            }
            Spacer(Modifier.weight(0.5f))
            Box(contentAlignment = Alignment.Center) {
                RingDial(tasbih, state)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CountNumber(tasbih, type.number, colors.ink, Anchor.Center)
                    Words(position.target?.let { "of $it" } ?: "Free count", type.body, color = colors.mute)
                }
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedVisibility(
                        position.complete,
                        enter = fadeIn() + scaleIn(Springs.bouncy(), 0.8f),
                        exit = fadeOut(),
                    ) { Words("Round complete", type.heading, color = colors.accentInk) }
                    AnimatedVisibility(position.rounds > 0) {
                        Words("${position.rounds} ${if (position.rounds == 1) "round" else "rounds"}", type.body, color = colors.mute)
                    }
                }
            }
            CountControls(state, tasbih.total > 0, onPocket, Modifier.padding(bottom = 16.dp))
        }
    }
}
