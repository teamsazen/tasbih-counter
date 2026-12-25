package app.khafi.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import app.khafi.MainActivity
import app.khafi.R
import app.khafi.data.Material
import app.khafi.data.Tasbih
import app.khafi.khafi
import app.khafi.ui.strand.status
import app.khafi.ui.theme.beadPalette
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/** Counts the last used dhikr from the home screen, in the colour of its beads. */
class CountWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val store = context.khafi.store
        val settings = context.khafi.settings.settings
        store.awaitLoaded()
        settings.filterNotNull().first()
        provideContent {
            val all by store.all.collectAsState()
            val beads = settings.collectAsState().value?.beads
            val tasbih = all.filter { !it.archived }.let { list -> list.maxByOrNull { it.lastUsed } ?: list.firstOrNull() }
            if (tasbih != null && beads != null) Content(context, tasbih, beads)
        }
    }

    @Composable
    private fun Content(context: Context, tasbih: Tasbih, beads: Material) {
        val light = beadPalette(beads, dark = false)
        val dark = beadPalette(beads, dark = true)
        val ink = ColorProvider(light.ink, dark.ink)
        val mute = ColorProvider(light.mute, dark.mute)
        Row(
            GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .cornerRadius(24.dp)
                .background(ColorProvider(light.ground, dark.ground))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                GlanceModifier.defaultWeight().clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
            ) {
                Text("${tasbih.position.count}", style = TextStyle(ink, 34.sp, FontWeight.Bold), maxLines = 1)
                Text(tasbih.phase.latin, style = TextStyle(ink, 14.sp, FontWeight.Medium), maxLines = 1)
                if (LocalSize.current.height >= 104.dp) Text(tasbih.status(), style = TextStyle(mute, 12.sp), maxLines = 1)
            }
            Spacer(GlanceModifier.size(8.dp))
            Box(
                GlanceModifier
                    .size(72.dp)
                    .cornerRadius(36.dp)
                    .background(ColorProvider(light.accent, dark.accent))
                    .semantics { contentDescription = "Count" }
                    .clickable(actionRunCallback<CountAction>(actionParametersOf(CountAction.id to tasbih.id))),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    ImageProvider(R.drawable.ic_plus),
                    null,
                    GlanceModifier.size(32.dp),
                    colorFilter = ColorFilter.tint(ColorProvider(light.onAccent, dark.onAccent)),
                )
            }
        }
    }
}

class CountAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val app = context.khafi
        app.store.awaitLoaded()
        app.hand.awaitReady()
        app.hand.count(parameters[id] ?: return, fromBackground = true)
        CountWidget().updateAll(context)
    }

    companion object {
        val id = ActionParameters.Key<Long>("id")
    }
}

class CountWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = CountWidget()
}
