package app.khafi.feel

import app.khafi.core.Signal
import app.khafi.data.SettingsStore
import app.khafi.data.TasbihStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/** The one way to count. It moves the beads and lets the hand and ear know. */
class Hand(
    private val store: TasbihStore,
    private val haptics: Haptics,
    private val sounds: Sounds,
    settings: SettingsStore,
    scope: CoroutineScope,
) {
    init {
        scope.launch {
            settings.settings.filterNotNull().collect {
                haptics.enabled = it.vibration
                haptics.strength = it.strength
                sounds.enabled = it.sound
            }
        }
    }

    fun count(id: Long, fromBackground: Boolean = false): Signal? {
        val signal = store.count(id) ?: return null
        haptics.signal(signal, fromBackground)
        sounds.signal(signal)
        return signal
    }

    fun undo(id: Long): Boolean {
        val undone = store.undo(id)
        haptics.touch(if (undone) Touch.Undo else Touch.Reject)
        return undone
    }

    fun preview(signal: Signal) {
        haptics.signal(signal)
        sounds.signal(signal)
    }
}
