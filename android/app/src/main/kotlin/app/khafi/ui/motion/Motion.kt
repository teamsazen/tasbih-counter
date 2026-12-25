package app.khafi.ui.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import app.khafi.feel.Haptics
import app.khafi.feel.Touch

/** Everything moves on springs, so any motion can be interrupted halfway. */
object Springs {
    fun <T> quick(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.82f, stiffness = 700f)
    fun <T> smooth(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.9f, stiffness = 260f)
    fun <T> slow(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 90f)
    fun <T> bouncy(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.52f, stiffness = 420f)
    fun <T> bead(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.68f, stiffness = 520f)
    fun <T> settle(): FiniteAnimationSpec<T> = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 1400f)
}

val LocalHaptics = staticCompositionLocalOf<Haptics> { error("No haptics") }

/** A tap target that sinks under the finger and is felt on the way down. */
fun Modifier.pressable(
    enabled: Boolean = true,
    role: Role = Role.Button,
    label: String? = null,
    sink: Float = 0.96f,
    touch: Touch? = Touch.Press,
    holdLabel: String? = null,
    onHold: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val haptics = LocalHaptics.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) sink else 1f,
        animationSpec = if (pressed) Springs.settle() else Springs.bouncy(),
        label = "press",
    )
    LaunchedEffect(pressed) { if (pressed && touch != null) haptics.touch(touch) }
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }.combinedClickable(
        interactionSource = source,
        indication = null,
        enabled = enabled,
        onClickLabel = label,
        role = role,
        onLongClickLabel = holdLabel,
        onLongClick = onHold?.let { { haptics.touch(Touch.Confirm); it() } },
        hapticFeedbackEnabled = false,
        onClick = onClick,
    )
}
