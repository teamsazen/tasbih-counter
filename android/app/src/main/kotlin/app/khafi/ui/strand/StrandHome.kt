package app.khafi.ui.strand

import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.khafi.data.Material
import app.khafi.data.Tasbih
import app.khafi.feel.Touch
import app.khafi.ui.motion.LocalHaptics
import app.khafi.ui.motion.SpringValue
import app.khafi.ui.parts.IconButton
import app.khafi.ui.parts.Icons
import app.khafi.ui.parts.MainButton
import app.khafi.ui.parts.Words
import app.khafi.ui.theme.Khafi
import app.khafi.ui.theme.ProvidePalette
import app.khafi.ui.theme.lerp
import app.khafi.ui.theme.beadPalette
import app.khafi.ui.travels
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/** Tasbihs hanging side by side. Each one brings its own colour into the room. */
@Composable
fun StrandHome(
    tasbihs: List<Tasbih>,
    dark: Boolean,
    today: Int,
    onOpen: (Tasbih) -> Unit,
    onEdit: (Tasbih) -> Unit,
    onNew: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
) {
    val haptics = LocalHaptics.current
    val start = remember { tasbihs.indices.maxByOrNull { tasbihs[it].lastUsed }?.takeIf { tasbihs[it].lastUsed > 0 } ?: 0 }
    val pager = rememberPagerState(start) { tasbihs.size + 1 }
    val palettes = remember(tasbihs.map { it.material }, dark) {
        tasbihs.map { beadPalette(it.material, dark) } + beadPalette(Material.Onyx, dark)
    }
    val palette = run {
        val at = (pager.currentPage + pager.currentPageOffsetFraction).coerceIn(0f, palettes.lastIndex.toFloat())
        val from = at.toInt()
        lerp(palettes[from], palettes[(from + 1).coerceAtMost(palettes.lastIndex)], at - from)
    }
    val tilt by rememberTilt()
    val swing = remember { SpringValue(0f, stiffness = 55f, damping = 0.16f) }

    LaunchedEffect(Unit) { swing.run() }
    LaunchedEffect(pager) {
        launch { snapshotFlow { pager.currentPage }.drop(1).collect { haptics.touch(Touch.Detent) } }
        // Moving the rail throws the beads the other way.
        var last = pager.currentPage + pager.currentPageOffsetFraction
        snapshotFlow { pager.currentPage + pager.currentPageOffsetFraction }.collect {
            swing.kick((it - last) * 130f)
            last = it
        }
    }

    ProvidePalette(palette) {
        val type = Khafi.type
        Box(Modifier.fillMaxSize().drawBehind { drawRect(palette.ground) }) {
            HorizontalPager(pager, Modifier.fillMaxSize(), beyondViewportPageCount = 1) { page ->
                val tasbih = tasbihs.getOrNull(page)
                val offset = { (pager.currentPage - page) + pager.currentPageOffsetFraction }
                Box(Modifier.fillMaxSize()) {
                    HangingLoop(
                        material = tasbih?.material ?: Material.Onyx,
                        palette = palettes[page.coerceAtMost(palettes.lastIndex)],
                        lean = { (swing.value - tilt).coerceIn(-42f, 42f) },
                        ghost = tasbih == null,
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(tasbih?.id) {
                                detectTapGestures(
                                    onTap = {
                                        haptics.touch(Touch.Land)
                                        swing.kick(if (it.x < size.width / 2) -70f else 70f)
                                    },
                                    onLongPress = { tasbih?.let { t -> haptics.touch(Touch.Confirm); onEdit(t) } },
                                )
                            },
                    )
                    if (tasbih != null) {
                        Box(
                            Modifier.align(BiasAlignment(0f, LOOP_MIDDLE * 2 - 1f - 0.03f)).fillMaxWidth(0.5f).graphicsLayer {
                                alpha = 1f - (offset().absoluteValue * 1.6f).coerceIn(0f, 1f)
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            Words(tasbih.phase.arabic, type.arabic.copy(textAlign = TextAlign.Center), Modifier.travels("arabic-${tasbih.id}"), maxLines = 3)
                        }
                    }
                    Column(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(start = 24.dp, end = 24.dp, bottom = 116.dp)
                            .fillMaxWidth()
                            .graphicsLayer {
                                // Words trail the beads a little.
                                translationX = -offset() * size.width * 0.25f
                                alpha = 1f - (offset().absoluteValue * 1.6f).coerceIn(0f, 1f)
                            }
                            .semantics(mergeDescendants = true) {
                                if (tasbih != null) onLongClick("Edit") { onEdit(tasbih); true }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (tasbih == null) {
                            Words("Your own dhikr", type.title.copy(textAlign = TextAlign.Center))
                            Words("Choose the words, the count and the beads.", type.body.copy(textAlign = TextAlign.Center), color = Khafi.colors.mute)
                        } else {
                            Words(tasbih.name, type.title.copy(textAlign = TextAlign.Center), maxLines = 2)
                            Words(tasbih.status(), type.body.copy(textAlign = TextAlign.Center), color = Khafi.colors.mute)
                        }
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.padding(start = 4.dp)) {
                    Words("$today", type.heading)
                    Words("today", type.label, color = Khafi.colors.mute)
                }
                Spacer(Modifier.weight(1f))
                IconButton(Icons.History, "History", onClick = onHistory)
                Spacer(Modifier.padding(4.dp))
                IconButton(Icons.Settings, "Settings", onClick = onSettings)
            }

            val current = tasbihs.getOrNull(pager.currentPage)
            MainButton(
                text = when {
                    current == null -> "Make one"
                    current.inProgress -> "Continue"
                    else -> "Begin"
                },
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 24.dp, vertical = 24.dp).fillMaxWidth(),
            ) { if (current == null) onNew() else onOpen(current) }
        }
    }
}

fun Tasbih.status(): String = when {
    dhikr.round == null -> if (total == 0) "No target" else "$total so far"
    inProgress -> "${position.inRound} of ${dhikr.round}"
    position.rounds > 0 -> "${position.rounds} ${if (position.rounds == 1) "round" else "rounds"} done"
    else -> targetLabel
}
