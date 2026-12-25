package app.khafi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.khafi.core.Signal
import app.khafi.data.Design
import app.khafi.ui.parts.Card
import app.khafi.ui.parts.DesignPicker
import app.khafi.ui.parts.MainButton
import app.khafi.ui.parts.Moving
import app.khafi.ui.parts.Words
import app.khafi.ui.theme.Khafi

/** Teaches the three signals by hand, then lets you pick a look. */
@Composable
fun WelcomeScreen(design: Design, dark: Boolean, onDesign: (Design) -> Unit, onPlay: (Signal) -> Unit, onDone: () -> Unit) {
    val colors = Khafi.colors
    val type = Khafi.type
    var step by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(step > 0) { step-- }
    Column(Modifier.fillMaxSize().background(colors.ground).statusBarsPadding().navigationBarsPadding().padding(24.dp)) {
        Moving(step, Modifier.weight(1f), Alignment.TopStart) { page ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(48.dp))
                if (page == 0) {
                    Words("A tasbih you don't have to look at", type.title)
                    Words("Your phone tells your hand where you are. Press each one and learn its feel.", type.body, color = colors.mute)
                    Spacer(Modifier.height(20.dp))
                    Card { SignalTests(onPlay = onPlay) }
                } else {
                    Words("Choose how it looks", type.title)
                    Words("Both count the same way. You can switch later in Settings.", type.body, color = colors.mute)
                    Spacer(Modifier.height(20.dp))
                    DesignPicker(design, dark, onDesign)
                }
            }
        }
        MainButton(if (step == 0) "Next" else "Start", Modifier.fillMaxWidth()) { if (step == 0) step = 1 else onDone() }
    }
}
