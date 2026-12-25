@file:OptIn(ExperimentalMaterial3Api::class)

package app.khafi.ui.strand

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.khafi.core.Phase
import app.khafi.data.Phrases
import app.khafi.data.Tasbih
import app.khafi.feel.Touch
import app.khafi.ui.motion.pressable
import app.khafi.ui.parts.IconButton
import app.khafi.ui.parts.Icons
import app.khafi.ui.parts.MainButton
import app.khafi.ui.parts.Words
import app.khafi.ui.theme.Khafi
import kotlinx.coroutines.launch

/** Every dhikr one tap away: the common phrases first, then whatever else is on home. */
@Composable
fun DhikrSheet(
    tasbihs: List<Tasbih>,
    current: Tasbih,
    onPhrase: (Phase) -> Unit,
    onTasbih: (Tasbih) -> Unit,
    onEdit: () -> Unit,
    onNew: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = Khafi.colors
    val type = Khafi.type
    val arabic = type.arabic.copy(fontSize = 20.sp, lineHeight = 36.sp, textAlign = TextAlign.Right)
    val target = type.body.copy(textAlign = TextAlign.Right)
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    fun closing(then: () -> Unit) {
        then()
        scope.launch { sheet.hide() }.invokeOnCompletion { onClose() }
    }

    // The sheet's own drag can swallow every tap after the list is flung, so it closes by button, back or scrim.
    ModalBottomSheet(
        onClose,
        sheetState = sheet,
        sheetGesturesEnabled = false,
        containerColor = colors.ground,
        contentColor = colors.ink,
        dragHandle = null,
    ) {
        Row(Modifier.padding(start = 24.dp, end = 20.dp, top = 20.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Words("Dhikr", type.title, Modifier.weight(1f))
            IconButton(Icons.Close, "Close") { closing {} }
        }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), Arrangement.spacedBy(8.dp)) {
            Phrases.all.forEach { phrase ->
                Choice(phrase.latin, phrase.arabic, arabic, current.counts(phrase)) { closing { onPhrase(phrase) } }
            }
            tasbihs.filter { tasbih -> Phrases.all.none(tasbih::counts) }.forEach { tasbih ->
                Choice(tasbih.name, tasbih.targetLabel, target, tasbih.id == current.id) { closing { onTasbih(tasbih) } }
            }
        }
        Row(Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp), Arrangement.spacedBy(12.dp)) {
            MainButton("Edit", Modifier.weight(1f), fill = colors.surface, ink = colors.ink) { closing(onEdit) }
            MainButton("New", Modifier.weight(1f)) { closing(onNew) }
        }
    }
}

@Composable
private fun Choice(name: String, detail: String, style: TextStyle, on: Boolean, onClick: () -> Unit) {
    val colors = Khafi.colors
    val type = Khafi.type
    val ink = if (on) colors.onAccent else colors.ink
    Row(
        Modifier
            .pressable(role = Role.RadioButton, sink = 0.98f, touch = Touch.Select, onClick = onClick)
            .semantics { selected = on }
            .fillMaxWidth()
            .clip(Khafi.card)
            .background(if (on) colors.accent else colors.surface)
            .heightIn(min = 60.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        Arrangement.spacedBy(16.dp),
        Alignment.CenterVertically,
    ) {
        Words(name, type.heading, Modifier.weight(1f), color = ink, maxLines = 2)
        Words(detail, style, Modifier.weight(1f), color = ink, maxLines = 1)
    }
}
