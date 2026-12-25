package app.khafi.ui.parts

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import app.khafi.feel.Touch
import app.khafi.ui.motion.LocalHaptics
import app.khafi.ui.theme.Khafi
import kotlinx.coroutines.flow.drop
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

private val Row = 48.dp

/** A spinning picker that clicks once for every value it passes. */
@Composable
fun Wheel(values: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHaptics.current
    val colors = Khafi.colors
    val state = rememberLazyListState(selected)
    val row = with(LocalDensity.current) { Row.toPx() }
    val choose by rememberUpdatedState(onSelect)
    fun position() = state.firstVisibleItemIndex + state.firstVisibleItemScrollOffset / row

    LaunchedEffect(state) {
        snapshotFlow { position().roundToInt() }.drop(1).collect {
            haptics.touch(Touch.Detent)
            choose(it.coerceIn(values.indices))
        }
    }
    Box(modifier.height(Row * 3), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth().height(Row).clip(Khafi.look.control).background(colors.ground))
        LazyColumn(
            state = state,
            contentPadding = PaddingValues(vertical = Row),
            flingBehavior = rememberSnapFlingBehavior(state),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(values.size) { index ->
                Box(
                    Modifier.fillMaxWidth().height(Row).graphicsLayer {
                        val away = (index - position()).absoluteValue.coerceAtMost(2f)
                        alpha = 1f - away * 0.55f
                        scaleX = 1f - away * 0.14f
                        scaleY = scaleX
                        rotationX = (index - position()) * -28f
                    },
                    contentAlignment = Alignment.Center,
                ) { Words(values[index], Khafi.type.heading) }
            }
        }
    }
}
