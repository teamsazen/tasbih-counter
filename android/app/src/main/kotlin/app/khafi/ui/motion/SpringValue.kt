package app.khafi.ui.motion

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.channels.Channel
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * A weight on a spring. Unlike Animatable it can be moved, kicked and retargeted
 * from a touch handler in the same instant, so it never drops a fast tap.
 */
@Stable
class SpringValue(start: Float, private var stiffness: Float = 520f, private var damping: Float = 0.68f) {
    var value by mutableFloatStateOf(start)
        private set
    private var velocity = 0f
    private var goal = start
    private val wake = Channel<Unit>(Channel.CONFLATED)

    fun aim(target: Float, stiffness: Float = this.stiffness, damping: Float = this.damping) {
        goal = target
        this.stiffness = stiffness
        this.damping = damping
        wake.trySend(Unit)
    }

    /** Moves the weight without touching its speed or its goal. */
    fun shift(by: Float) {
        value += by
        wake.trySend(Unit)
    }

    fun kick(speed: Float) {
        velocity += speed
        wake.trySend(Unit)
    }

    suspend fun run() {
        for (signal in wake) {
            // The first frame already moves, or a bead would stop for a moment when a finger lets go.
            var last = 0L
            while (abs(value - goal) > REST || abs(velocity) > REST * 20) {
                withFrameNanos { now ->
                    var left = if (last == 0L) FRAME else ((now - last) / 1e9f).coerceAtMost(0.05f)
                    last = now
                    var x = value
                    while (left > 0f) {
                        val dt = left.coerceAtMost(STEP)
                        velocity += (-stiffness * (x - goal) - 2 * damping * sqrt(stiffness) * velocity) * dt
                        x += velocity * dt
                        left -= dt
                    }
                    value = x
                }
            }
            value = goal
            velocity = 0f
        }
    }

    private companion object {
        const val REST = 0.001f
        const val FRAME = 1 / 90f
        const val STEP = 1 / 480f
    }
}
