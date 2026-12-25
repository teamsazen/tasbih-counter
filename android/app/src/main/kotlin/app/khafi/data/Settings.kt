package app.khafi.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.khafi.core.Stop
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ThemeMode(val label: String) { System("Auto"), Light("Light"), Dark("Dark") }

enum class Strength(val label: String, val scale: Float) {
    Soft("Soft", 0.55f),
    Medium("Medium", 0.8f),
    Strong("Strong", 1f),
}

@Immutable
data class Settings(
    val beads: Material = Material.Onyx,
    val theme: ThemeMode = ThemeMode.System,
    val vibration: Boolean = true,
    val strength: Strength = Strength.Medium,
    /** Stops that feel like any other count. */
    val quietAt: Set<Stop> = emptySet(),
    val sound: Boolean = false,
    val volumeKeys: Boolean = true,
    val pocketTouch: Boolean = true,
    val keepAwake: Boolean = true,
    val reminder: Boolean = false,
    val reminderMinute: Int = 21 * 60,
    val checkUpdates: Boolean = true,
    val onboarded: Boolean = false,
)

private val Context.dataStore by preferencesDataStore("settings")

class SettingsStore(private val context: Context, private val scope: CoroutineScope) {
    /** Null until the first read finishes. */
    val settings: StateFlow<Settings?> = context.dataStore.data
        .map { it.toSettings() }
        .stateIn(scope, SharingStarted.Eagerly, null)

    fun update(block: (Settings) -> Settings) {
        scope.launch {
            context.dataStore.edit { prefs ->
                val new = block(prefs.toSettings())
                prefs[BEADS] = new.beads.ordinal
                prefs[THEME] = new.theme.ordinal
                prefs[VIBRATION] = new.vibration
                prefs[STRENGTH] = new.strength.ordinal
                prefs[QUIET_AT] = new.quietAt.map { it.name }.toSet()
                prefs[SOUND] = new.sound
                prefs[VOLUME] = new.volumeKeys
                prefs[POCKET_TOUCH] = new.pocketTouch
                prefs[AWAKE] = new.keepAwake
                prefs[REMINDER] = new.reminder
                prefs[REMINDER_MINUTE] = new.reminderMinute
                prefs[CHECK_UPDATES] = new.checkUpdates
                prefs[ONBOARDED] = new.onboarded
            }
        }
    }

    private fun Preferences.toSettings(): Settings {
        val base = Settings()
        return Settings(
            beads = Material.entries.getOrElse(this[BEADS] ?: -1) { base.beads },
            theme = ThemeMode.entries.getOrElse(this[THEME] ?: -1) { base.theme },
            vibration = this[VIBRATION] ?: base.vibration,
            strength = Strength.entries.getOrElse(this[STRENGTH] ?: -1) { base.strength },
            quietAt = Stop.entries.filter { it.name in this[QUIET_AT].orEmpty() }.toSet(),
            sound = this[SOUND] ?: base.sound,
            volumeKeys = this[VOLUME] ?: base.volumeKeys,
            pocketTouch = this[POCKET_TOUCH] ?: base.pocketTouch,
            keepAwake = this[AWAKE] ?: base.keepAwake,
            reminder = this[REMINDER] ?: base.reminder,
            reminderMinute = this[REMINDER_MINUTE] ?: base.reminderMinute,
            checkUpdates = this[CHECK_UPDATES] ?: base.checkUpdates,
            onboarded = this[ONBOARDED] ?: base.onboarded,
        )
    }

    private companion object {
        val BEADS = intPreferencesKey("beads")
        val THEME = intPreferencesKey("theme")
        val VIBRATION = booleanPreferencesKey("vibration")
        val STRENGTH = intPreferencesKey("strength")
        val QUIET_AT = stringSetPreferencesKey("quiet_at")
        val SOUND = booleanPreferencesKey("sound")
        val VOLUME = booleanPreferencesKey("volume_keys")
        val POCKET_TOUCH = booleanPreferencesKey("pocket_touch")
        val AWAKE = booleanPreferencesKey("keep_awake")
        val REMINDER = booleanPreferencesKey("reminder")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val CHECK_UPDATES = booleanPreferencesKey("check_updates")
        val ONBOARDED = booleanPreferencesKey("onboarded")
    }
}
