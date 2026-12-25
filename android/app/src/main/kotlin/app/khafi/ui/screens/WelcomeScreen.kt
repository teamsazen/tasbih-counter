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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.khafi.core.Signal
import app.khafi.ui.parts.Card
import app.khafi.ui.parts.MainButton
import app.khafi.ui.parts.Words
import app.khafi.ui.theme.Khafi

/** Teaches the three signals by hand before the first count. */
@Composable
fun WelcomeScreen(onPlay: (Signal) -> Unit, onDone: () -> Unit) {
    val type = Khafi.type
    Column(Modifier.fillMaxSize().background(Khafi.colors.ground).statusBarsPadding().navigationBarsPadding().padding(24.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(48.dp))
            Words("A tasbih you don't have to look at", type.title)
            Words("Your phone tells your hand where you are. Press each one and learn its feel.", type.body, color = Khafi.colors.mute)
            Spacer(Modifier.height(20.dp))
            Card { SignalTests(onPlay = onPlay) }
        }
        MainButton("Start", Modifier.fillMaxWidth(), onClick = onDone)
    }
}
