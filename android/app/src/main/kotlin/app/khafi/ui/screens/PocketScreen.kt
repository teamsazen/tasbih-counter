package app.khafi.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import app.khafi.data.Settings
import app.khafi.data.Tasbih
import app.khafi.feel.Touch
import app.khafi.ui.CountState
import app.khafi.ui.motion.Anchor
import app.khafi.ui.motion.LocalHaptics
import app.khafi.ui.parts.CountNumber
import app.khafi.ui.parts.Words
import app.khafi.ui.theme.Khafi
import kotlinx.coroutines.launch
import kotlin.math.sin

private const val HOLD_MS = 900

/**
 * A black screen that counts. One finger counts, two undo, holding leaves.
 * While the phone is covered, cloth can't count: only the volume keys do.
 */
@Composable
fun PocketScreen(tasbih: Tasbih, state: CountState, settings: Settings, onExit: () -> Unit) {
    val haptics = LocalHaptics.current
    val type = Khafi.type
    val scope = rememberCoroutineScope()
    val hint = remember { Animatable(1f) }
    val hold = remember { Animatable(0f) }
    val covered by rememberCovered()
    val touchable by rememberUpdatedState(settings.pocketTouch && !covered)

    BackHandler { haptics.touch(Touch.Reject) }
    BlackOut()
    LaunchedEffect(Unit) { hint.animateTo(0f, tween(900, delayMillis = 5000)) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .semantics {
                contentDescription = "Pocket mode, ${tasbih.position.count}"
                onClick("Count") { state.count() }
            }
            .pointerInput(state) {
                awaitEachGesture {
                    awaitFirstDown()
                    if (covered) return@awaitEachGesture
                    var fingers = 1
                    val ring = scope.launch {
                        hold.snapTo(0f)
                        hold.animateTo(1f, tween(HOLD_MS - 200, delayMillis = 200))
                    }
                    val lifted = try {
                        withTimeout(HOLD_MS.toLong()) {
                            while (true) {
                                val event = awaitPointerEvent()
                                fingers = maxOf(fingers, event.changes.count { it.pressed })
                                if (event.changes.none { it.pressed }) break
                            }
                            true
                        }
                    } catch (_: PointerEventTimeoutCancellationException) {
                        false
                    }
                    ring.cancel()
                    scope.launch { hold.animateTo(0f, tween(160)) }
                    when {
                        !lifted && fingers == 1 -> {
                            haptics.touch(Touch.Confirm)
                            onExit()
                        }
                        fingers >= 2 -> state.undo()
                        touchable -> state.count()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        // The dim number drifts a little so it never burns into the screen.
        val drift = tasbih.total
        Box(Modifier.offset((sin(drift * 0.7f) * 10).dp, (sin(drift * 0.43f) * 18).dp).graphicsLayer { alpha = 0.34f }) {
            CountNumber(tasbih, type.number, Color.White, Anchor.Center)
        }
        Canvas(Modifier.size(260.dp)) {
            if (hold.value > 0f) {
                drawArc(Color.White, -90f, 360f * hold.value, false, Offset.Zero, Size(size.width, size.height), alpha = 0.5f, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(40.dp).graphicsLayer { alpha = hint.value },
            Arrangement.spacedBy(8.dp),
            Alignment.CenterHorizontally,
        ) {
            val style = type.body.copy(textAlign = TextAlign.Center)
            val tint = Color(0xFFB8B8B8)
            Words(if (settings.pocketTouch) "Tap anywhere to count" else "Count with volume up", style, color = tint)
            Words("Two fingers undo", style, color = tint)
            Words("Hold to leave", style, color = tint)
        }
    }
}

@Composable
private fun BlackOut() {
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(window) {
        val before = window.attributes.screenBrightness
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        window.attributes = window.attributes.apply { screenBrightness = 0.01f }
        bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        bars.hide(WindowInsetsCompat.Type.systemBars())
        // The screen has to stay on here, or the keys stop counting.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window.attributes = window.attributes.apply { screenBrightness = before }
            bars.show(WindowInsetsCompat.Type.systemBars())
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

/** True while something sits right in front of the screen, like the inside of a pocket. */
@Composable
private fun rememberCovered(): State<Boolean> {
    val context = LocalContext.current
    val covered = remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val proximity = sensors.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            override fun onSensorChanged(event: SensorEvent) {
                covered.value = event.values[0] < minOf(event.sensor.maximumRange, 4f)
            }
        }
        if (proximity != null) sensors.registerListener(listener, proximity, SensorManager.SENSOR_DELAY_NORMAL)
        onDispose { sensors.unregisterListener(listener) }
    }
    return covered
}
