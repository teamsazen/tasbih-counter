@file:OptIn(ExperimentalMaterial3Api::class)

package app.khafi.ui.parts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import app.khafi.data.Update
import app.khafi.data.Updates
import app.khafi.ui.motion.pressable
import app.khafi.ui.theme.Khafi
import kotlinx.coroutines.launch

/** Offers a newer version. The browser downloads it, and the counts stay. */
@Composable
fun UpdateSheet(update: Update, onLater: () -> Unit, onUpdate: () -> Unit) {
    val colors = Khafi.colors
    val type = Khafi.type
    val links = LocalUriHandler.current
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    fun closing(then: () -> Unit) {
        scope.launch { sheet.hide() }.invokeOnCompletion { then() }
    }

    ModalBottomSheet(
        onLater,
        sheetState = sheet,
        containerColor = colors.ground,
        contentColor = colors.ink,
        dragHandle = null,
    ) {
        Column(
            Modifier.navigationBarsPadding().padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 16.dp),
            Arrangement.spacedBy(12.dp),
        ) {
            Words("Version ${update.version} is ready", type.title)
            Words("Your browser downloads it. Open the file to install it over this one. Your counts stay.", type.body, color = colors.mute)
            Row(
                Modifier.pressable(label = "Open the changelog on GitHub") { runCatching { links.openUri(Updates.CHANGELOG) } }.padding(vertical = 12.dp),
                Arrangement.spacedBy(4.dp),
                Alignment.CenterVertically,
            ) {
                Words("What's new", type.heading)
                Icon(Icons.Out, null, Modifier.size(24.dp), colors.mute)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MainButton("Later", Modifier.weight(1f), fill = colors.surface, ink = colors.ink) { closing(onLater) }
                MainButton("Update", Modifier.weight(1f)) {
                    runCatching { links.openUri(update.apk) }
                    closing(onUpdate)
                }
            }
        }
    }
}
