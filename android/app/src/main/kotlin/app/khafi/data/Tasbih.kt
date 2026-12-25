package app.khafi.data

import androidx.compose.runtime.Immutable
import app.khafi.core.Counter
import app.khafi.core.Dhikr
import app.khafi.core.Phase
import app.khafi.core.Position
import kotlinx.serialization.json.Json

/** A dhikr together with its beads and how far it has been counted. */
@Immutable
data class Tasbih(
    val dhikr: Dhikr,
    val builtIn: Boolean = false,
    val total: Int = 0,
    val lastUsed: Long = 0,
    val archived: Boolean = false,
) {
    val id get() = dhikr.id
    val name get() = dhikr.name
    val position: Position = Counter.position(dhikr, total)
    val phase: Phase get() = dhikr.phases[position.phase]

    /** Started, and not resting on a finished round. */
    val inProgress get() = total > 0 && !position.complete

    /** Counts only this phrase, towards a target. */
    fun counts(phrase: Phase) = dhikr.phases.singleOrNull()?.let { it.arabic == phrase.arabic && it.target != null } ?: false

    val targetLabel: String
        get() = dhikr.phases.map { it.target }.let { if (it.first() == null) "Free" else it.joinToString(" · ") }

    val status: String
        get() = when {
            dhikr.round == null -> if (total == 0) "No target" else "$total so far"
            inProgress -> "${position.inRound} of ${dhikr.round}"
            position.rounds > 0 -> "${position.rounds} ${if (position.rounds == 1) "round" else "rounds"} done"
            else -> targetLabel
        }
}

/** The one used last, or the first before any was used. */
val List<Tasbih>.current: Tasbih?
    get() = filter { !it.archived }.let { shown -> shown.maxByOrNull { it.lastUsed } }

fun Tasbih.toRow(position: Int) = DhikrRow(
    id = id,
    name = name,
    phases = Json.encodeToString(dhikr.phases),
    lap = dhikr.lap,
    builtIn = builtIn,
    position = position,
    archived = archived,
    total = total,
    lastUsed = lastUsed,
)

fun DhikrRow.toTasbih() = Tasbih(
    dhikr = Dhikr(id, name, Json.decodeFromString<List<Phase>>(phases), lap),
    builtIn = builtIn,
    total = total,
    lastUsed = lastUsed,
    archived = archived,
)
