package app.khafi.ui

import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import app.khafi.KhafiApp
import app.khafi.core.Signal
import app.khafi.data.Settings
import app.khafi.feel.Touch
import app.khafi.khafi

/** Volume keys go to whichever counter is on screen. */
object VolumeKeys {
    var listener: ((up: Boolean) -> Unit)? = null
}

/** One counting session on screen. Both designs and pocket mode share it. */
@Stable
class CountState(private val app: KhafiApp, val id: Long) {
    /** Goes up on every count, so visuals can react even at the same number. */
    var beats by mutableIntStateOf(0)
        private set
    var lastSignal by mutableStateOf(Signal.Tick)
        private set
    /** What was there before a reset, while it can still be brought back. */
    var beforeReset by mutableStateOf<Int?>(null)
        private set

    fun count(): Boolean {
        lastSignal = app.hand.count(id) ?: return false
        beforeReset = null
        beats++
        return true
    }

    fun undo(): Boolean = app.hand.undo(id)

    fun reset() {
        val total = app.store.find(id)?.total ?: return
        if (total == 0) return app.haptics.touch(Touch.Reject)
        beforeReset = total
        app.store.setTotal(id, 0)
        app.haptics.rewind()
    }

    fun restore() {
        beforeReset?.let { app.store.setTotal(id, it) }
        beforeReset = null
        app.haptics.touch(Touch.Confirm)
    }

    fun dismissRestore() {
        beforeReset = null
    }
}

@Composable
fun rememberCountState(id: Long, settings: Settings): CountState {
    val app = LocalContext.current.khafi
    val activity = LocalActivity.current
    val state = remember(id) { CountState(app, id) }
    DisposableEffect(state, settings.volumeKeys) {
        val listener: (Boolean) -> Unit = { up -> if (up) state.count() else state.undo() }
        if (settings.volumeKeys) VolumeKeys.listener = listener
        onDispose { if (VolumeKeys.listener === listener) VolumeKeys.listener = null }
    }
    DisposableEffect(settings.keepAwake) {
        val flag = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        if (settings.keepAwake) activity?.window?.addFlags(flag)
        onDispose { activity?.window?.clearFlags(flag) }
    }
    return state
}
