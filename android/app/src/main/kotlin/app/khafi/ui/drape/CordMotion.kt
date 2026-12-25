package app.khafi.ui.drape

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import app.khafi.core.Swipe
import app.khafi.ui.motion.SpringValue
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Where the beads are. They follow the running total on a spring, and a swipe holds
 * one of them, so it stays exactly under the finger.
 */
@Stable
class CordMotion(private var total: Int) {
    val place = SpringValue(total.toFloat())
    val swing = SpringValue(0f, stiffness = 90f, damping = 0.2f)
    private val drop = Animatable(0f)
    private var swipe: Swipe? = null
    private var pull by mutableFloatStateOf(0f)

    val value get() = place.value + pull
    val entered get() = drop.value

    suspend fun enter() = drop.animateTo(1f, tween(ENTER_MS, easing = LinearEasing))

    fun follow(total: Int) {
        // A reset runs the beads back in one sweep instead of a snap.
        val far = abs(total - place.value) > 4
        this.total = total
        if (far) place.aim(total.toFloat(), 45f, 1f) else place.aim(total.toFloat(), 520f, 0.68f)
    }

    fun nudge(force: Float) = swing.kick(force * 5f)

    fun grab() {
        swipe = Swipe(canGoBack = total > 0)
    }

    /** Returns 1 or -1 when the bead slips past the thumb, and 0 when there is none to take back. */
    fun drag(beads: Float): Int? {
        val held = swipe ?: return null
        return accept(held.move(beads)).also { pull = held.shown - (held.step ?: 0) }
    }

    /** Lets the bead go at the finger's speed, in beads a second. */
    fun release(velocity: Float): Int? {
        val held = swipe ?: return null
        val step = accept(held.lift(velocity))
        place.shift(held.shown - (held.step ?: 0))
        place.kick(velocity.coerceIn(-12f, 12f))
        drop()
        return step
    }

    fun cancel() {
        place.shift(pull)
        drop()
    }

    private fun drop() {
        pull = 0f
        swipe = null
    }

    /** The total is about to follow, so the beads already stand one further. */
    private fun accept(step: Int?): Int? {
        if (step != null && step != 0) {
            place.shift(step.toFloat())
            total += step
            place.aim(total.toFloat(), 520f, 0.68f)
        }
        return step
    }

    private companion object {
        const val ENTER_MS = 950
    }
}

@Composable
fun rememberCordMotion(id: Long, total: Int): CordMotion {
    val motion = remember(id) { CordMotion(total) }
    LaunchedEffect(motion, total) { motion.follow(total) }
    LaunchedEffect(motion) {
        launch { motion.place.run() }
        launch { motion.swing.run() }
        motion.enter()
    }
    return motion
}
