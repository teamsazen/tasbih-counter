@file:OptIn(ExperimentalSharedTransitionApi::class)

package app.khafi.ui

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.navigation3.ui.LocalNavAnimatedContentScope

val LocalShared = staticCompositionLocalOf<SharedTransitionScope?> { null }

/** Carries an element from one screen into the same element on the next. */
@Composable
fun Modifier.travels(key: String): Modifier {
    val shared = LocalShared.current ?: return this
    val scope = LocalNavAnimatedContentScope.current
    return with(shared) {
        this@travels.sharedBounds(
            rememberSharedContentState(key),
            scope,
            boundsTransform = { _, _ -> spring(dampingRatio = 0.82f, stiffness = 320f) },
        )
    }
}
