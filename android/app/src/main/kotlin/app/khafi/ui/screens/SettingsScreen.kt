package app.khafi.ui.screens

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.khafi.BuildConfig
import app.khafi.core.Signal
import app.khafi.core.Stop
import app.khafi.data.Settings
import app.khafi.data.Strength
import app.khafi.data.ThemeMode
import app.khafi.data.Updates
import app.khafi.feel.Touch
import app.khafi.khafi
import app.khafi.ui.motion.LocalHaptics
import app.khafi.ui.motion.Springs
import app.khafi.ui.motion.pressable
import app.khafi.ui.parts.BeadPicker
import app.khafi.ui.parts.Card
import app.khafi.ui.parts.IconButton
import app.khafi.ui.parts.Icons
import app.khafi.ui.parts.MainButton
import app.khafi.ui.parts.Segments
import app.khafi.ui.parts.SignalShape
import app.khafi.ui.parts.Toggle
import app.khafi.ui.parts.TopBar
import app.khafi.ui.parts.Wheel
import app.khafi.ui.parts.Words
import app.khafi.ui.parts.fadeTop
import app.khafi.ui.theme.Khafi
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun SettingsScreen(settings: Settings, change: ((Settings) -> Settings) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.khafi
    val haptics = LocalHaptics.current
    val links = LocalUriHandler.current
    val colors = Khafi.colors
    val type = Khafi.type
    var clearing by remember { mutableStateOf(false) }
    val saver = remember { (context.getSystemService(Context.POWER_SERVICE) as PowerManager).isPowerSaveMode }
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        change { it.copy(reminder = granted) }
    }

    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize().background(colors.ground)) {
        TopBar("Settings", onBack)
        Column(
            Modifier.fadeTop(scroll).verticalScroll(scroll).navigationBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            Arrangement.spacedBy(12.dp),
        ) {
            Card {
                Column {
                    Words("Beads", type.heading)
                    Words(settings.beads.label, type.label, color = colors.mute)
                }
                BeadPicker(settings.beads, { beads -> change { it.copy(beads = beads) } })
                Words("Theme", type.heading)
                Segments(ThemeMode.entries, settings.theme, { it.label }, { mode -> change { it.copy(theme = mode) } })
            }

            Card {
                Option("Vibration", null, settings.vibration) { on -> change { it.copy(vibration = on) } }
                Reveal(settings.vibration) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Segments(
                            Strength.entries,
                            settings.strength,
                            { it.label },
                            { strength ->
                                change { it.copy(strength = strength) }
                                haptics.strength = strength
                                haptics.signal(Signal.Tick)
                            },
                        )
                        SignalTests { app.hand.preview(it) }
                        Stop.entries.forEach { stop ->
                            val detail = if (stop == Stop.Last) "Or wherever your round ends" else null
                            Option("Vibrate at ${stop.count}", detail, stop !in settings.quietAt) { on ->
                                change { it.copy(quietAt = if (on) it.quietAt - stop else it.quietAt + stop) }
                            }
                        }
                        if (saver) Words("Battery Saver is on. Some phones mute vibration while it is.", type.label, color = colors.mute)
                    }
                }
                Option("Sound", "Beads that click, and a soft chime for sets", settings.sound) { on -> change { it.copy(sound = on) } }
            }

            Card {
                Option("Volume buttons", "Up counts, down undoes", settings.volumeKeys) { on -> change { it.copy(volumeKeys = on) } }
                Option("Touch in pocket mode", "Off means only the volume buttons count", settings.pocketTouch) { on -> change { it.copy(pocketTouch = on) } }
                Option("Keep the screen on", "While a counter is open", settings.keepAwake) { on -> change { it.copy(keepAwake = on) } }
            }

            Card {
                Option("Daily reminder", if (settings.reminder) timeLabel(settings.reminderMinute, DateFormat.is24HourFormat(context)) else null, settings.reminder) { on ->
                    if (on && Build.VERSION.SDK_INT >= 33) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else change { it.copy(reminder = on) }
                }
                Reveal(settings.reminder) { TimeWheels(settings.reminderMinute) { minute -> change { it.copy(reminderMinute = minute) } } }
            }

            val removed = app.store.all.collectAsStateWithLifecycle().value.filter { it.archived }
            if (removed.isNotEmpty()) {
                Card(Modifier.animateContentSize(Springs.smooth())) {
                    Words("Removed dhikr", type.heading)
                    removed.forEach { tasbih ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Words(tasbih.name, type.body, Modifier.weight(1f).padding(end = 12.dp), maxLines = 1)
                            IconButton(Icons.Undo, "Bring back ${tasbih.name}", fill = colors.ground, touch = Touch.Confirm) {
                                app.store.setArchived(tasbih.id, false)
                            }
                        }
                    }
                }
            }

            Card {
                Words("No account, and your counts never leave your phone. Only its own backup may keep a copy.", type.body)
                if (clearing) {
                    Words("Clear every day you have counted? This cannot be undone.", type.body, color = colors.mute)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MainButton("Keep", Modifier.weight(1f)) { clearing = false }
                        MainButton("Clear", Modifier.weight(1f), fill = colors.ground, ink = colors.ink) {
                            app.store.clearHistory()
                            haptics.rewind()
                            clearing = false
                        }
                    }
                } else {
                    MainButton("Clear history", Modifier.fillMaxWidth(), fill = colors.ground, ink = colors.ink) { clearing = true }
                }
            }
            Card {
                val update by app.updates.available.collectAsStateWithLifecycle()
                update?.let { new -> LinkRow("Update to ${new.version}", "Your browser downloads it") { links.openUri(new.apk) } }
                LinkRow("What's new", "The changelog on GitHub") { links.openUri(Updates.CHANGELOG) }
                Option("Check for updates", "Asks GitHub once a day, and sends nothing about you", settings.checkUpdates) { on ->
                    change { it.copy(checkUpdates = on) }
                }
            }
            Words("Tasbih Counter ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", type.label, Modifier.padding(4.dp), color = colors.mute)
        }
    }
}

private val Stop.count: Int
    get() = when (this) {
        Stop.First -> 33
        Stop.Second -> 66
        Stop.Last -> 100
    }

@Composable
private fun LinkRow(title: String, detail: String, open: () -> Unit) {
    Row(
        // A phone without a browser has nothing to open it with.
        Modifier.fillMaxWidth().pressable(sink = 0.98f) { runCatching(open) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Words(title, Khafi.type.heading)
            Words(detail, Khafi.type.label, color = Khafi.colors.mute)
        }
        Icon(Icons.Out, null, Modifier.size(24.dp), Khafi.colors.mute)
    }
}

@Composable
private fun Option(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Words(title, Khafi.type.heading)
            if (detail != null) Words(detail, Khafi.type.label, color = Khafi.colors.mute)
        }
        Toggle(checked, title, onChange, Modifier.padding(start = 16.dp))
    }
}

@Composable
private fun Reveal(visible: Boolean, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    enter = expandVertically(Springs.smooth()) + fadeIn(),
    exit = shrinkVertically(Springs.smooth()) + fadeOut(),
) { content() }

/** Press to feel each signal. */
@Composable
fun SignalTests(modifier: Modifier = Modifier, onPlay: (Signal) -> Unit) {
    Column(modifier) {
        SignalTest(Signal.Tick, "Each count", onPlay)
        SignalTest(Signal.Set, "Set done", onPlay)
        SignalTest(Signal.Complete, "Round complete", onPlay)
    }
}

@Composable
private fun SignalTest(signal: Signal, label: String, onPlay: (Signal) -> Unit) {
    var plays by remember { mutableIntStateOf(0) }
    Row(
        Modifier
            .fillMaxWidth()
            .pressable(label = "Feel it", sink = 0.98f, touch = null) {
                plays++
                onPlay(signal)
            }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Words(label, Khafi.type.body, Modifier.width(132.dp))
        SignalShape(signal, plays, Modifier.weight(1f))
    }
}

@Composable
private fun TimeWheels(minute: Int, onChange: (Int) -> Unit) {
    val is24 = DateFormat.is24HourFormat(LocalContext.current)
    val hours = remember(is24) {
        List(24) { LocalTime.of(it, 0).format(DateTimeFormatter.ofPattern(if (is24) "HH" else "h a")) }
    }
    val minutes = remember { List(12) { "%02d".format(it * 5) } }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        Wheel(hours, minute / 60, { onChange(it * 60 + minute % 60) }, Modifier.weight(1f))
        Wheel(minutes, minute % 60 / 5, { onChange(minute / 60 * 60 + it * 5) }, Modifier.weight(1f))
    }
}

private fun timeLabel(minute: Int, is24: Boolean): String =
    LocalTime.of(minute / 60, minute % 60).format(DateTimeFormatter.ofPattern(if (is24) "HH:mm" else "h:mm a"))
