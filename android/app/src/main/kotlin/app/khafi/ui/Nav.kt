package app.khafi.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface Screen : NavKey {
    @Serializable data object Home : Screen
    @Serializable data class Count(val id: Long) : Screen
    @Serializable data class Pocket(val id: Long) : Screen
    /** A null [id] makes a new dhikr. */
    @Serializable data class Edit(val id: Long? = null) : Screen
    @Serializable data object History : Screen
    @Serializable data object Settings : Screen
}
