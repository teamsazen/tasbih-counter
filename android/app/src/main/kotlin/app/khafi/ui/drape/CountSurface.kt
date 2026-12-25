package app.khafi.ui.drape

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.khafi.ui.CountState
import kotlin.math.abs

/** Travel before a touch becomes a swipe. */
private val Slop = 10.dp

/** A touch that wandered further than this was not a tap. */
private val TapReach = 24.dp

/**
 * The whole screen as one big bead. A tap counts one as the finger lifts, and two
 * thumbs can take turns. A swipe holds one bead under the finger: to the left counts
 * it, to the right takes one back.
 */
@Composable
fun CountSurface(state: CountState, motion: CordMotion, label: String, modifier: Modifier = Modifier) {
    val band = with(LocalDensity.current) { 100.dp.toPx() }
    Box(modifier.counting(state, motion, label, band))
}

private fun Modifier.counting(state: CountState, motion: CordMotion, label: String, band: Float) =
    this
        // A swipe along the beads must not leave the app. Android allows this for 200 dp.
        .systemGestureExclusion {
            val middle = it.size.height * (THUMB_Y - 0.06f)
            Rect(0f, middle - band, it.size.width.toFloat(), middle + band)
        }
        .semantics {
            contentDescription = label
            onClick("Count") { state.count() }
            customActions = listOf(CustomAccessibilityAction("Undo") { state.undo() })
        }
        .pointerInput(state, motion) {
            val bead = BeadSize.toPx() * GAP
            fun take(step: Int?) {
                if (step == 1) state.count() else if (step != null) state.undo()
            }
            awaitEachGesture {
                val starts = HashMap<PointerId, Offset>()
                val velocity = VelocityTracker()
                var swiper: PointerId? = null
                val first = awaitFirstDown()
                starts[first.id] = first.position
                try {
                    do {
                        val event = awaitPointerEvent()
                        for (change in event.changes) {
                            val start = starts[change.id]
                            when {
                                change.changedToDownIgnoreConsumed() -> starts[change.id] = change.position
                                start == null -> Unit
                                change.changedToUpIgnoreConsumed() -> {
                                    starts -= change.id
                                    if (change.id == swiper) {
                                        swiper = null
                                        // The system took the touch over, for example to go back.
                                        if (change.isConsumed) motion.cancel()
                                        else take(motion.release(-velocity.calculateVelocity().x / bead))
                                    } else if (!change.isConsumed && (change.position - start).getDistance() < TapReach.toPx()) {
                                        state.count()
                                    }
                                }
                                change.id == swiper -> {
                                    velocity.addPointerInputChange(change)
                                    take(motion.drag(-change.positionChange().x / bead))
                                    change.consume()
                                }
                                swiper == null && abs(change.position.x - start.x) >= Slop.toPx() -> {
                                    swiper = change.id
                                    velocity.resetTracking()
                                    velocity.addPointerInputChange(change)
                                    motion.grab()
                                    change.consume()
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                } finally {
                    if (swiper != null) motion.cancel()
                }
            }
        }
