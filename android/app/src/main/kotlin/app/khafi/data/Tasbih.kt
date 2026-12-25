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
    val material: Material,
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

    /** Progress through the whole round, across phrases. */
    val roundProgress: Float
        get() = dhikr.round?.let { position.inRound / it.toFloat() } ?: ((total % dhikr.lap) / dhikr.lap.toFloat())

    val targetLabel: String
        get() = dhikr.phases.map { it.target }.let { if (it.first() == null) "Free" else it.joinToString(" · ") }
}

fun Tasbih.toRow(position: Int) = DhikrRow(
    id = id,
    name = name,
    phases = Json.encodeToString(dhikr.phases),
    lap = dhikr.lap,
    material = material.ordinal,
    builtIn = builtIn,
    position = position,
    archived = archived,
    total = total,
    lastUsed = lastUsed,
)

fun DhikrRow.toTasbih() = Tasbih(
    dhikr = Dhikr(id, name, Json.decodeFromString<List<Phase>>(phases), lap),
    material = Material.of(material),
    builtIn = builtIn,
    total = total,
    lastUsed = lastUsed,
    archived = archived,
)
