package app.khafi.ui.motion

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt

/** Space above and below for digits on their way in or out, as a part of the height. */
private const val ROLL_ROOM = 0.35f

/** Gives the rolling room back to the layout, so neighbours can sit close. */
fun Modifier.trimRoll() = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val extra = (placeable.height * ROLL_ROOM / (1 + ROLL_ROOM * 2)).roundToInt()
    layout(placeable.width, placeable.height - extra * 2) { placeable.place(0, -extra) }
}

enum class Anchor { Start, Center }

/**
 * A number on wheels, like the counter on an old tally clicker. [value] can sit
 * between two numbers, and higher digits only turn when the ones below roll over.
 * It is read while drawing, so a fast thumb never causes recomposition.
 */
@Composable
fun Odometer(
    value: () -> Float,
    spoken: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    anchor: Anchor = Anchor.Center,
    places: Int = 3,
) {
    val measurer = rememberTextMeasurer()
    val digits = remember(style) { List(10) { measurer.measure("$it", style) } }
    val slot = digits.maxOf { it.size.width }
    val height = digits[0].size.height
    val step = height * 0.72f
    val density = LocalDensity.current
    val size = with(density) { Modifier.size((slot * places).toDp(), (height * (1 + ROLL_ROOM * 2)).toDp()) }

    Canvas(modifier.then(size).clearAndSetSemantics { contentDescription = "$spoken" }) {
        val v = value().coerceAtLeast(0f)
        val shown = FloatArray(places + 2) { place ->
            if (place == 0) 1f else (v - (10f.pow(place) - 1f)).coerceIn(0f, 1f)
        }
        val width = shown.sum() * slot
        var right = when (anchor) {
            Anchor.Start -> width
            Anchor.Center -> (this.size.width + width) / 2f
        }
        for (place in shown.indices) {
            if (shown[place] <= 0f) break
            val unit = 10f.pow(place)
            val turned = floor(v / unit)
            val below = v % unit
            val roll = if (place == 0) v - floor(v) else (below - (unit - 1f)).coerceIn(0f, 1f)
            val digit = (turned % 10).toInt()
            for (step0 in 0..1) {
                val offset = roll - step0
                val visible = (1f - abs(offset) * 1.8f).coerceIn(0f, 1f) * shown[place]
                if (visible <= 0f) continue
                val glyph = digits[(digit + step0) % 10]
                drawText(
                    glyph,
                    color = color,
                    topLeft = Offset(right - slot + (slot - glyph.size.width) / 2f, height * ROLL_ROOM - offset * step),
                    alpha = visible,
                )
            }
            right -= slot * shown[place]
        }
    }
}
