package app.khafi.core

import kotlinx.serialization.Serializable

/** One phrase inside a dhikr. A null [target] means count freely. */
@Serializable
data class Phase(
    val arabic: String,
    val latin: String,
    val meaning: String = "",
    val target: Int? = null,
)

data class Dhikr(
    val id: Long,
    val name: String,
    val phases: List<Phase>,
    val lap: Int = DEFAULT_LAP,
) {
    init {
        require(phases.isNotEmpty()) { "A dhikr needs at least one phrase" }
        require(phases.all { it.target == null || it.target > 0 }) { "Targets must be positive" }
        require(phases.size == 1 || phases.all { it.target != null }) { "Only a single phrase can be free" }
    }

    /** Counts in one full round, or null when there is no target. */
    val round: Int? = if (phases.any { it.target == null }) null else phases.sumOf { it.target!! }

    companion object {
        const val DEFAULT_LAP = 33
    }
}
