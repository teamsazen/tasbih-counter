package app.khafi.ui.parts

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.khafi.feel.Touch
import app.khafi.ui.motion.LocalHaptics
import app.khafi.ui.motion.Springs
import app.khafi.ui.motion.pressable
import app.khafi.ui.theme.Khafi

@Composable
fun Words(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Khafi.colors.ink,
    maxLines: Int = Int.MAX_VALUE,
) = BasicText(text, modifier, style, color = { color }, maxLines = maxLines, overflow = TextOverflow.Ellipsis)

@Composable
fun IconButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    fill: Color = Khafi.colors.surface,
    tint: Color = Khafi.colors.ink,
    enabled: Boolean = true,
    touch: Touch? = Touch.Press,
    onClick: () -> Unit,
) {
    val fade by animateFloatAsState(if (enabled) 1f else 0.38f, Springs.smooth(), label = "enabled")
    Box(
        modifier
            .pressable(enabled = enabled, sink = 0.88f, touch = touch, onClick = onClick)
            .size(size)
            .clip(CircleShape)
            .background(fill)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, Modifier.size(24.dp), tint.copy(alpha = tint.alpha * fade)) }
}

@Composable
fun MainButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    fill: Color = Khafi.colors.accent,
    ink: Color = Khafi.colors.onAccent,
    onClick: () -> Unit,
) {
    val fade by animateFloatAsState(if (enabled) 1f else 0.4f, Springs.smooth(), label = "enabled")
    Row(
        modifier
            .pressable(enabled = enabled, touch = Touch.Select, onClick = onClick)
            .heightIn(min = 60.dp)
            .clip(Khafi.look.control)
            .background(fill.copy(alpha = fade))
            .padding(horizontal = 28.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(22.dp), ink)
            Spacer(Modifier.width(10.dp))
        }
        Words(text, Khafi.type.heading, color = ink, maxLines = 1)
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
    Column(modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(Icons.Back, "Back", onClick = onBack)
            Spacer(Modifier.weight(1f))
            actions()
        }
        Words(title, Khafi.type.title, Modifier.padding(top = 20.dp, bottom = 16.dp, start = 4.dp).semantics { heading() })
    }
}

@Composable
fun Toggle(checked: Boolean, label: String, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHaptics.current
    val colors = Khafi.colors
    val travel by animateDpAsState(if (checked) 24.dp else 0.dp, Springs.bouncy(), label = "knob")
    val track by animateColorAsState(if (checked) colors.accent else colors.line, Springs.smooth(), label = "track")
    val knob by animateColorAsState(if (checked) colors.onAccent else colors.mute, Springs.smooth(), label = "knobColor")
    Box(
        modifier
            .pressable(role = Role.Switch, touch = null) {
                haptics.touch(if (checked) Touch.Off else Touch.On)
                onChange(!checked)
            }
            .semantics {
                contentDescription = label
                stateDescription = if (checked) "On" else "Off"
            }
            .size(56.dp, 32.dp)
            .clip(CircleShape)
            .background(track)
            .padding(4.dp),
    ) {
        Box(Modifier.offset { IntOffset(travel.roundToPx(), 0) }.size(24.dp).clip(CircleShape).background(knob))
    }
}

/** A row of choices with one marker that slides between them. */
@Composable
fun <T> Segments(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    val colors = Khafi.colors
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(Khafi.look.control)
            .background(colors.ground)
            .padding(4.dp),
    ) {
        val width = maxWidth / options.size
        val at by animateDpAsState(width * options.indexOf(selected).coerceAtLeast(0), Springs.quick(), label = "segment")
        Box(Modifier.offset { IntOffset(at.roundToPx(), 0) }.width(width).fillMaxHeight().clip(Khafi.look.control).background(colors.accent))
        Row {
            options.forEach { option ->
                val on = option == selected
                val ink by animateColorAsState(if (on) colors.onAccent else colors.mute, Springs.smooth(), label = "segmentInk")
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pressable(role = Role.RadioButton, touch = Touch.Select) { onSelect(option) }
                        .semantics { this.selected = on },
                    contentAlignment = Alignment.Center,
                ) { Words(label(option), Khafi.type.label, color = ink, maxLines = 1) }
            }
        }
    }
}

/** Lets scrolling content melt away under the title. */
fun Modifier.fadeTop(state: ScrollState) = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
    drawContent()
    val edge = 20.dp.toPx()
    val hidden = (state.value / edge).coerceIn(0f, 1f)
    drawRect(
        Brush.verticalGradient(listOf(Color.Black.copy(alpha = 1f - hidden), Color.Black), endY = edge),
        blendMode = BlendMode.DstIn,
    )
}

@Composable
fun Card(modifier: Modifier = Modifier, fill: Color = Khafi.colors.surface, content: @Composable () -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(Khafi.look.card).background(fill).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) { content() }
}
