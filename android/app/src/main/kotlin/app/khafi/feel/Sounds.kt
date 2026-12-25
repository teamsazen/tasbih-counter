package app.khafi.feel

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import app.khafi.R
import app.khafi.core.Signal
import kotlin.random.Random

class Sounds(context: Context) {
    var enabled = false

    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val bead = pool.load(context, R.raw.bead, 1)
    private val setDone = pool.load(context, R.raw.set_done, 1)
    private val complete = pool.load(context, R.raw.complete, 1)

    fun signal(signal: Signal) {
        if (!enabled) return
        // No two beads sound exactly alike.
        pool.play(bead, 0.6f, 0.6f, 1, 0, 0.94f + Random.nextFloat() * 0.12f)
        when (signal) {
            Signal.Tick -> Unit
            Signal.Set -> pool.play(setDone, 0.5f, 0.5f, 2, 0, 1f)
            Signal.Complete -> pool.play(complete, 0.6f, 0.6f, 2, 0, 1f)
        }
    }
}
