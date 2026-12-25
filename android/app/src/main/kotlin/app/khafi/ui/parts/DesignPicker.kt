package app.khafi.ui.parts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.khafi.data.Design
import app.khafi.data.Material
import app.khafi.feel.Touch
import app.khafi.ui.motion.Springs
import app.khafi.ui.motion.pressable
import app.khafi.ui.ring.MiniRing
import app.khafi.ui.strand.bead
import app.khafi.ui.strand.rememberBeads
import app.khafi.ui.theme.Khafi
import app.khafi.ui.theme.bead
import app.khafi.ui.theme.ringPalette
import app.khafi.ui.theme.strandPalette

/** The two looks side by side, each drawn in its own colours. */
@Composable
fun DesignPicker(selected: Design, dark: Boolean, onSelect: (Design) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        Design.entries.forEach { design ->
            val on = design == selected
            val ring by animateFloatAsState(if (on) 1f else 0f, Springs.quick(), label = "chosen")
            Column(
                Modifier
                    .weight(1f)
                    .pressable(role = Role.RadioButton, touch = Touch.Select) { onSelect(design) }
                    .semantics { this.selected = on },
                Arrangement.spacedBy(8.dp),
                Alignment.CenterHorizontally,
            ) {
                val palette = if (design == Design.Ring) ringPalette(dark) else strandPalette(Material.Amber, dark)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .border((3 * ring).dp, Khafi.colors.ink.copy(alpha = ring), Khafi.look.card)
                        .padding(6.dp)
                        .clip(Khafi.look.card)
                        .background(palette.ground),
                    contentAlignment = Alignment.Center,
                ) {
                    if (design == Design.Ring) {
                        MiniRing(0.66f, Modifier.size(96.dp), palette.line, palette.accent)
                    } else {
                        val beads = rememberBeads(Material.Amber)
                        Canvas(Modifier.fillMaxSize()) {
                            val d = 34.dp.toPx()
                            drawLine(palette.ink, Offset(center.x, 0f), Offset(center.x, size.height), 2.dp.toPx(), alpha = 0.5f)
                            for (i in -3..3) {
                                val gap = if (i < 0) -d * 0.35f else d * 0.35f
                                bead(beads, i + 3, Offset(center.x, center.y + d * 0.5f + i * d * 1.02f + gap), d, palette, Material.Amber.bead)
                            }
                        }
                    }
                }
                Words(design.name, Khafi.type.heading)
            }
        }
    }
}
