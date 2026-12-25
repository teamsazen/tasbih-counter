package app.khafi.ui.ring

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.khafi.data.Tasbih
import app.khafi.ui.motion.pressable
import app.khafi.ui.parts.IconButton
import app.khafi.ui.parts.Icons
import app.khafi.ui.parts.Words
import app.khafi.ui.strand.status
import app.khafi.ui.theme.Khafi
import app.khafi.ui.theme.tint
import app.khafi.ui.travels
import kotlinx.coroutines.delay

@Composable
fun RingHome(
    tasbihs: List<Tasbih>,
    today: Int,
    streak: Int,
    onOpen: (Tasbih) -> Unit,
    onEdit: (Tasbih) -> Unit,
    onNew: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
) {
    val colors = Khafi.colors
    val type = Khafi.type
    val bars = WindowInsets.systemBars.asPaddingValues()
    val shade = if (colors.dark) Color.Black else colors.ink.copy(alpha = 0.5f)
    val resume = tasbihs.filter { it.lastUsed > 0 }.maxByOrNull { it.lastUsed }

    Box(Modifier.fillMaxSize().background(colors.ground)) {
        LazyVerticalGrid(
            GridCells.Fixed(2),
            contentPadding = PaddingValues(20.dp, bars.calculateTopPadding() + 24.dp, 20.dp, bars.calculateBottomPadding() + 120.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "today", span = { GridItemSpan(2) }) {
                Column(Modifier.arrives(0).padding(start = 4.dp, bottom = 12.dp)) {
                    Words("$today", type.number.copy(fontSize = 64.sp, lineHeight = 72.sp))
                    Words(
                        if (streak > 1) "counted today, $streak days in a row" else "counted today",
                        type.body,
                        color = colors.mute,
                    )
                }
            }
            if (resume != null) {
                item(key = "resume", span = { GridItemSpan(2) }) { Resume(resume, Modifier.arrives(1), { onEdit(resume) }) { onOpen(resume) } }
            }
            val rest = tasbihs.filter { it.id != resume?.id }
            itemsIndexed(rest, key = { _, it -> it.id }) { index, tasbih ->
                Preset(tasbih, Modifier.animateItem().arrives(index + 2), { onEdit(tasbih) }) { onOpen(tasbih) }
            }
        }
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
                .shadow(20.dp, CircleShape, ambientColor = shade, spotColor = shade)
                .clip(CircleShape)
                .background(colors.raised)
                .padding(8.dp),
            Arrangement.spacedBy(8.dp),
            Alignment.CenterVertically,
        ) {
            IconButton(Icons.History, "History", size = 56.dp, fill = colors.raised, onClick = onHistory)
            IconButton(Icons.Plus, "New dhikr", size = 56.dp, fill = colors.accent, tint = colors.onAccent, onClick = onNew)
            IconButton(Icons.Settings, "Settings", size = 56.dp, fill = colors.raised, onClick = onSettings)
        }
    }
}

@Composable
private fun Resume(tasbih: Tasbih, modifier: Modifier, onHold: () -> Unit, onClick: () -> Unit) {
    val colors = Khafi.colors
    val type = Khafi.type
    Column(
        modifier
            .pressable(sink = 0.975f, holdLabel = "Edit", onHold = onHold, onClick = onClick)
            .fillMaxWidth()
            .clip(Khafi.look.card)
            .background(colors.surface)
            .padding(24.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Words(tasbih.name, type.heading, maxLines = 1)
                Words(tasbih.status(), type.body, color = colors.mute, maxLines = 1)
            }
            Box(contentAlignment = Alignment.Center) {
                MiniRing(tasbih.roundProgress, Modifier.size(64.dp))
                Icon(if (tasbih.position.complete) Icons.Restart else Icons.Play, null, Modifier.size(22.dp), colors.accentInk)
            }
        }
        Words(tasbih.phase.arabic, type.arabic.copy(textAlign = TextAlign.Start), Modifier.padding(top = 12.dp).fillMaxWidth().travels("arabic-${tasbih.id}"), maxLines = 1)
    }
}

@Composable
private fun Preset(tasbih: Tasbih, modifier: Modifier, onHold: () -> Unit, onClick: () -> Unit) {
    val colors = Khafi.colors
    val type = Khafi.type
    Column(
        modifier
            .pressable(holdLabel = "Edit", onHold = onHold, onClick = onClick)
            .fillMaxWidth()
            .height(176.dp)
            .clip(Khafi.look.card)
            .background(tasbih.material.tint(colors.dark))
            .padding(20.dp),
    ) {
        Words(
            tasbih.phase.arabic,
            type.arabic.copy(fontSize = 24.sp, lineHeight = 42.sp, textAlign = TextAlign.Start),
            Modifier.fillMaxWidth().travels("arabic-${tasbih.id}"),
            maxLines = 2,
        )
        Spacer(Modifier.weight(1f))
        Words(tasbih.name, type.heading, maxLines = 1)
        Words(tasbih.status(), type.label, color = colors.mute, maxLines = 1)
    }
}

/** Cards settle in one after another the first time the screen opens. */
@Composable
private fun Modifier.arrives(order: Int): Modifier {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(order * 45L)
        t.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 240f))
    }
    return graphicsLayer {
        alpha = t.value.coerceIn(0f, 1f)
        translationY = (1f - t.value) * 36.dp.toPx()
    }
}
