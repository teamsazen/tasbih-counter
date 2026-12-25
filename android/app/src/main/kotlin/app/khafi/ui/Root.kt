@file:OptIn(ExperimentalSharedTransitionApi::class)

package app.khafi.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import app.khafi.KhafiApp
import app.khafi.data.Design
import app.khafi.data.Material
import app.khafi.data.Settings
import app.khafi.data.Tasbih
import app.khafi.data.onDay
import app.khafi.data.stats
import app.khafi.ui.motion.LocalHaptics
import app.khafi.ui.motion.Springs
import app.khafi.ui.ring.RingCounter
import app.khafi.ui.ring.RingHome
import app.khafi.ui.screens.EditScreen
import app.khafi.ui.screens.HistoryScreen
import app.khafi.ui.screens.PocketScreen
import app.khafi.ui.screens.SettingsScreen
import app.khafi.ui.screens.WelcomeScreen
import app.khafi.ui.strand.BeadPainter
import app.khafi.ui.strand.StrandCounter
import app.khafi.ui.strand.StrandHome
import app.khafi.ui.theme.Khafi
import app.khafi.ui.theme.KhafiTheme
import app.khafi.ui.theme.isDark
import java.time.LocalDate

@Composable
fun Root(app: KhafiApp) {
    val loaded by app.settings.settings.collectAsStateWithLifecycle()
    val all by app.store.all.collectAsStateWithLifecycle()
    val settings = loaded ?: return
    if (all.isEmpty()) return

    val dark = settings.theme.isDark()
    val material = all.filter { !it.archived }.maxByOrNull { it.lastUsed }?.material ?: Material.Jade
    LaunchedEffect(Unit) { Material.entries.forEach { BeadPainter.load(it) } }

    CompositionLocalProvider(LocalHaptics provides app.haptics) {
        KhafiTheme(settings.design, material, dark) {
            if (settings.onboarded) {
                Screens(app, settings, all, material, dark)
            } else {
                BarIcons(dark)
                WelcomeScreen(
                    settings.design,
                    dark,
                    onDesign = { design -> app.settings.update { it.copy(design = design) } },
                    onPlay = app.hand::preview,
                    onDone = { app.settings.update { it.copy(onboarded = true) } },
                )
            }
        }
    }
}

@Composable
private fun Screens(app: KhafiApp, settings: Settings, all: List<Tasbih>, material: Material, dark: Boolean) {
    val stack = rememberNavBackStack(Screen.Home)
    val history by app.store.history.collectAsStateWithLifecycle()
    val shown = remember(all) { all.filter { !it.archived } }
    BarIcons(dark || stack.lastOrNull() is Screen.Pocket)

    fun open(screen: Screen) {
        if (stack.lastOrNull() != screen) stack.add(screen)
    }
    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    SharedTransitionLayout(Modifier.background(Khafi.colors.ground)) {
        CompositionLocalProvider(LocalShared provides this) {
            NavDisplay(
                backStack = stack,
                onBack = ::back,
                transitionSpec = {
                    (fadeIn(tween(260, 60)) + scaleIn(Springs.smooth(), 0.94f)) togetherWith (fadeOut(tween(200)) + scaleOut(Springs.smooth(), 1.05f))
                },
                popTransitionSpec = {
                    (fadeIn(tween(260, 40)) + scaleIn(Springs.smooth(), 1.05f)) togetherWith (fadeOut(tween(200)) + scaleOut(Springs.smooth(), 0.94f))
                },
                predictivePopTransitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(Springs.smooth(), 1.05f)) togetherWith (fadeOut(tween(260)) + scaleOut(Springs.smooth(), 0.88f))
                },
                entryProvider = entryProvider {
                    entry<Screen.Home> {
                        val today = LocalDate.now().toEpochDay()
                        if (settings.design == Design.Strand) {
                            StrandHome(
                                shown, dark, history.onDay(today),
                                onOpen = { open(Screen.Count(it.id)) },
                                onEdit = { open(Screen.Edit(it.id)) },
                                onNew = { open(Screen.Edit()) },
                                onHistory = { open(Screen.History) },
                                onSettings = { open(Screen.Settings) },
                            )
                        } else {
                            RingHome(
                                shown, history.onDay(today), remember(history) { history.stats(today).streak },
                                onOpen = { open(Screen.Count(it.id)) },
                                onEdit = { open(Screen.Edit(it.id)) },
                                onNew = { open(Screen.Edit()) },
                                onHistory = { open(Screen.History) },
                                onSettings = { open(Screen.Settings) },
                            )
                        }
                    }
                    entry<Screen.Count> { key ->
                        val tasbih = all.firstOrNull { it.id == key.id } ?: return@entry
                        val state = rememberCountState(key.id, settings)
                        KhafiTheme(settings.design, tasbih.material, dark) {
                            if (settings.design == Design.Strand) {
                                StrandCounter(tasbih, state, onBack = ::back, onPocket = { open(Screen.Pocket(key.id)) })
                            } else {
                                RingCounter(tasbih, state, onBack = ::back, onPocket = { open(Screen.Pocket(key.id)) })
                            }
                        }
                    }
                    entry<Screen.Pocket> { key ->
                        val tasbih = all.firstOrNull { it.id == key.id } ?: return@entry
                        PocketScreen(tasbih, rememberCountState(key.id, settings.copy(volumeKeys = true)), settings, onExit = ::back)
                    }
                    entry<Screen.Edit> { key ->
                        EditScreen(
                            editing = remember { key.id?.let(app.store::find) },
                            design = settings.design,
                            dark = dark,
                            nextId = app.store::nextId,
                            onSave = {
                                if (key.id == null) app.store.add(it) else app.store.edit(it)
                                back()
                            },
                            onRemove = {
                                app.store.setArchived(it.id, true)
                                back()
                            },
                            onBack = ::back,
                        )
                    }
                    entry<Screen.History> { HistoryScreen(history, all, material, ::back) }
                    entry<Screen.Settings> { SettingsScreen(settings, dark, app.settings::update, ::back) }
                },
            )
        }
    }
}

/** Status bar icons follow the ground they sit on. */
@Composable
private fun BarIcons(onDark: Boolean) {
    val window = LocalActivity.current?.window ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !onDark
            isAppearanceLightNavigationBars = !onDark
        }
    }
}
