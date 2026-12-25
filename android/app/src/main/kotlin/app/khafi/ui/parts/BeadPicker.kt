package app.khafi.ui.parts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.khafi.data.Material
import app.khafi.feel.Touch
import app.khafi.ui.motion.Springs
import app.khafi.ui.motion.pressable
import app.khafi.ui.strand.bead
import app.khafi.ui.strand.rememberBeads
import app.khafi.ui.theme.Khafi

/** Every kind of bead at once. The app changes colour as soon as one is picked. */
@Composable
fun BeadPicker(selected: Material, onSelect: (Material) -> Unit, modifier: Modifier = Modifier) {
    val colors = Khafi.colors
    Column(modifier) {
        Material.entries.chunked(4).forEach { row ->
            Row {
                row.forEach { material ->
                    val on = material == selected
                    val beads = rememberBeads(material)
                    val grow by animateFloatAsState(if (on) 1f else 0.78f, Springs.bouncy(), label = "bead")
                    Canvas(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .pressable(role = Role.RadioButton, touch = Touch.Land) { onSelect(material) }
                            .semantics {
                                this.selected = on
                                contentDescription = material.label
                            },
                    ) {
                        val ring = ((grow - 0.78f) / 0.22f).coerceIn(0f, 1f)
                        drawCircle(colors.ink, size.width * 0.44f * grow, alpha = ring, style = Stroke(2.dp.toPx()))
                        bead(beads, 1, center, size.width * 0.72f * grow, colors)
                    }
                }
            }
        }
    }
}
