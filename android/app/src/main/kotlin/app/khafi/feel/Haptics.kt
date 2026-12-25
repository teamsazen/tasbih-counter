package app.khafi.feel

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.VibrationEffect.Composition.PRIMITIVE_CLICK
import android.os.VibrationEffect.Composition.PRIMITIVE_LOW_TICK
import android.os.VibrationEffect.Composition.PRIMITIVE_QUICK_FALL
import android.os.VibrationEffect.Composition.PRIMITIVE_QUICK_RISE
import android.os.VibrationEffect.Composition.PRIMITIVE_TICK
import android.os.Vibrator
import android.os.VibratorManager
import app.khafi.core.Signal
import app.khafi.data.Strength
import java.util.concurrent.Executors
import kotlin.math.roundToInt

/** Small touches for the interface itself. Counting has its own three signals. */
enum class Touch { Press, Select, Detent, On, Off, Undo, Confirm, Reject, Land }

// Primitives are plain numbers, only played once the phone says it supports them.
@SuppressLint("InlinedApi", "WrongConstant")
class Haptics(context: Context) {
    private val vibrator: Vibrator =
        if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

    private val player = Executors.newSingleThreadExecutor()

    var enabled = true
    var strength = Strength.Medium

    private var signalEndsAt = 0L

    val available: Boolean get() = vibrator.hasVibrator()

    /**
     * Plays a counting signal. A new vibration replaces the running one, so ticks
     * stay quiet until a set or complete signal has finished.
     */
    fun signal(signal: Signal, fromBackground: Boolean = false) {
        if (!enabled) return
        val now = SystemClock.elapsedRealtime()
        if (signal == Signal.Tick && now < signalEndsAt) return
        val effect = when (signal) {
            Signal.Tick -> tick()
            Signal.Set -> pulses(SET)
            Signal.Complete -> pulses(COMPLETE)
        }
        signalEndsAt = when (signal) {
            Signal.Tick -> 0L
            Signal.Set -> now + SET.sumOf { it.first }
            Signal.Complete -> now + COMPLETE.sumOf { it.first }
        }
        play(effect, if (fromBackground) Channel.Background else Channel.Count)
    }

    fun touch(touch: Touch) {
        if (!enabled || SystemClock.elapsedRealtime() < signalEndsAt) return
        val effect = when (touch) {
            Touch.Press -> compose(PRIMITIVE_TICK to 0.35f)
            Touch.Select -> compose(PRIMITIVE_CLICK to 0.5f)
            Touch.Detent -> compose(PRIMITIVE_LOW_TICK to 0.55f)
            Touch.On -> compose(PRIMITIVE_TICK to 0.4f, PRIMITIVE_CLICK to 0.8f)
            Touch.Off -> compose(PRIMITIVE_CLICK to 0.5f, PRIMITIVE_TICK to 0.25f)
            Touch.Undo -> compose(PRIMITIVE_QUICK_FALL to 0.6f, PRIMITIVE_TICK to 0.6f)
            Touch.Confirm -> compose(PRIMITIVE_QUICK_RISE to 0.5f, PRIMITIVE_CLICK to 1f)
            Touch.Reject -> compose(PRIMITIVE_LOW_TICK to 1f, PRIMITIVE_LOW_TICK to 1f, gap = 60)
            Touch.Land -> compose(PRIMITIVE_CLICK to 0.75f, PRIMITIVE_LOW_TICK to 0.4f, gap = 30)
        }
        play(effect, Channel.Touch)
    }

    /** Beads running back through the fingers, slower and softer towards the end. */
    fun rewind() {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= 31 && vibrator.areAllPrimitivesSupported(PRIMITIVE_TICK, PRIMITIVE_CLICK)) {
            val composition = VibrationEffect.startComposition()
            for (i in 0 until 9) {
                composition.addPrimitive(PRIMITIVE_TICK, (0.9f - i * 0.07f) * strength.scale, 22 + i * i)
            }
            composition.addPrimitive(PRIMITIVE_CLICK, 0.6f * strength.scale, 90)
            play(composition.compose(), Channel.Touch)
        } else {
            play(pulses(List(12) { 12L to if (it % 2 == 0) 110 else 0 }), Channel.Touch)
        }
    }

    fun stop() = player.execute { vibrator.cancel() }

    private fun tick(): VibrationEffect = compose(PRIMITIVE_CLICK to 0.7f)

    private fun compose(vararg parts: Pair<Int, Float>, gap: Int = 0): VibrationEffect {
        val ids = parts.map { it.first }.toIntArray()
        if (Build.VERSION.SDK_INT >= 31 && vibrator.areAllPrimitivesSupported(*ids)) {
            val composition = VibrationEffect.startComposition()
            parts.forEachIndexed { index, (id, scale) ->
                composition.addPrimitive(id, (scale * strength.scale).coerceIn(0.05f, 1f), if (index == 0) 0 else gap)
            }
            return composition.compose()
        }
        val strongest = parts.maxOf { it.second }
        if (Build.VERSION.SDK_INT >= 29) {
            return VibrationEffect.createPredefined(
                if (strongest < 0.5f) VibrationEffect.EFFECT_TICK else VibrationEffect.EFFECT_CLICK,
            )
        }
        return VibrationEffect.createOneShot(
            if (strongest < 0.5f) 10 else 18,
            if (vibrator.hasAmplitudeControl()) amplitude((strongest * 255).roundToInt()) else VibrationEffect.DEFAULT_AMPLITUDE,
        )
    }

    private fun pulses(steps: List<Pair<Long, Int>>): VibrationEffect {
        val timings = steps.map { it.first }.toLongArray()
        val levels = if (vibrator.hasAmplitudeControl()) {
            steps.map { amplitude(it.second) }
        } else {
            steps.map { if (it.second > 0) 255 else 0 }
        }
        return VibrationEffect.createWaveform(timings, levels.toIntArray(), -1)
    }

    /** Signals have to survive cloth, so soft only takes a little off them. */
    private fun amplitude(level: Int): Int =
        if (level == 0) 0 else (level * (0.55f + 0.45f * strength.scale)).roundToInt().coerceIn(1, 255)

    /** Handing a vibration to the system can take a whole frame, so the beads do not wait for it. */
    private fun play(effect: VibrationEffect, channel: Channel) = player.execute { send(effect, channel) }

    private fun send(effect: VibrationEffect, channel: Channel) {
        if (Build.VERSION.SDK_INT >= 33) {
            val usage = when (channel) {
                Channel.Touch -> VibrationAttributes.USAGE_TOUCH
                Channel.Count -> VibrationAttributes.USAGE_MEDIA
                Channel.Background -> VibrationAttributes.USAGE_NOTIFICATION
            }
            vibrator.vibrate(effect, VibrationAttributes.createForUsage(usage))
        } else {
            val usage = when (channel) {
                Channel.Touch -> AudioAttributes.USAGE_ASSISTANCE_SONIFICATION
                Channel.Count -> AudioAttributes.USAGE_GAME
                Channel.Background -> AudioAttributes.USAGE_NOTIFICATION
            }
            @Suppress("DEPRECATION")
            vibrator.vibrate(effect, AudioAttributes.Builder().setUsage(usage).build())
        }
    }

    /** Counting must still be felt when the phone's own touch feedback is off. */
    private enum class Channel { Touch, Count, Background }

    companion object {
        /** The shape of a signal as milliseconds and strength, for drawing it. */
        fun shape(signal: Signal): List<Pair<Long, Int>> = when (signal) {
            Signal.Tick -> listOf(14L to 150)
            Signal.Set -> SET
            Signal.Complete -> COMPLETE
        }

        /** Milliseconds to strength. Each pulse swells and falls instead of buzzing flat. */
        private val SET = listOf(20L to 120, 70L to 225, 25L to 90, 95L to 0, 20L to 120, 70L to 225, 25L to 90)
        private val COMPLETE = listOf(
            45L to 110, 190L to 255, 55L to 100, 130L to 0,
            45L to 110, 190L to 255, 55L to 100, 130L to 0,
            45L to 110, 290L to 255, 70L to 130, 70L to 60,
        )
    }
}
