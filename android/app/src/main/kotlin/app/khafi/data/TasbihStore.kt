package app.khafi.data

import app.khafi.core.Counter
import app.khafi.core.Dhikr
import app.khafi.core.Phase
import app.khafi.core.Signal
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Counts per dhikr id, keyed by epoch day. */
typealias History = Map<Long, Map<Long, Int>>

/**
 * Everything the app counts. Memory is the source of truth so a tap never waits
 * for the disk, and every change is written behind it in order.
 */
class TasbihStore(private val dao: KhafiDao, scope: CoroutineScope) {
    private val _all = MutableStateFlow<List<Tasbih>>(emptyList())
    private val _history = MutableStateFlow<History>(emptyMap())
    private val writes = Channel<suspend () -> Unit>(Channel.UNLIMITED)
    private val loaded = CompletableDeferred<Unit>()

    /** Includes archived ones, so history can still name them. */
    val all: StateFlow<List<Tasbih>> = _all.asStateFlow()
    val history: StateFlow<History> = _history.asStateFlow()

    init {
        scope.launch {
            var rows = dao.dhikr()
            if (rows.isEmpty()) {
                presets.forEachIndexed { index, preset -> dao.save(preset.toRow(index)) }
                rows = dao.dhikr()
            }
            _history.value = dao.days().groupBy { it.day }
                .mapValues { (_, day) -> day.associate { it.dhikrId to it.count } }
            _all.value = rows.map { it.toTasbih() }
            loaded.complete(Unit)
            for (write in writes) write()
        }
    }

    suspend fun awaitLoaded() = loaded.await()

    fun find(id: Long): Tasbih? = _all.value.firstOrNull { it.id == id }

    fun count(id: Long): Signal? {
        val tasbih = find(id) ?: return null
        val total = tasbih.total + 1
        change(id) { it.copy(total = total, lastUsed = System.currentTimeMillis()) }
        addToToday(id, 1)
        return Counter.signal(tasbih.dhikr, total)
    }

    fun undo(id: Long): Boolean {
        val tasbih = find(id)?.takeIf { it.total > 0 } ?: return false
        change(id) { it.copy(total = tasbih.total - 1) }
        addToToday(id, -1)
        return true
    }

    /** History keeps what was already counted. */
    fun setTotal(id: Long, total: Int) = change(id) { it.copy(total = total) }

    fun add(tasbih: Tasbih) {
        _all.update { it + tasbih }
        persist(tasbih.id)
    }

    fun edit(tasbih: Tasbih) = change(tasbih.id) { old ->
        val sameTargets = old.dhikr.phases.map { it.target } == tasbih.dhikr.phases.map { it.target }
        tasbih.copy(total = if (sameTargets) old.total else 0, lastUsed = old.lastUsed)
    }

    /** Puts a dhikr in use, bringing it back if it was removed. */
    fun choose(id: Long) = change(id) { it.copy(archived = false, lastUsed = System.currentTimeMillis()) }

    /** Goes to the counter for this phrase, making one the first time. Every phrase keeps its own count. */
    fun choose(phrase: Phase): Long {
        val known = _all.value.filter { it.counts(phrase) }.minByOrNull { it.archived }
        val id = known?.id ?: nextId().also { add(Tasbih(Dhikr(it, phrase.latin, listOf(phrase.copy(target = Dhikr.DEFAULT_LAP))))) }
        choose(id)
        return id
    }

    fun setArchived(id: Long, archived: Boolean) = change(id) { it.copy(archived = archived) }

    fun clearHistory() {
        _history.value = emptyMap()
        writes.trySend { dao.clearDays() }
    }

    fun nextId(): Long = (_all.value.maxOfOrNull { it.id } ?: 0) + 1

    private fun change(id: Long, block: (Tasbih) -> Tasbih) {
        _all.update { list -> list.map { if (it.id == id) block(it) else it } }
        persist(id)
    }

    private fun persist(id: Long) {
        val index = _all.value.indexOfFirst { it.id == id }
        if (index < 0) return
        val row = _all.value[index].toRow(index)
        writes.trySend { dao.save(row) }
    }

    private fun addToToday(id: Long, delta: Int) {
        val today = LocalDate.now().toEpochDay()
        val count = ((_history.value[today]?.get(id) ?: 0) + delta).coerceAtLeast(0)
        _history.update { it + (today to (it[today].orEmpty() + (id to count))) }
        writes.trySend { dao.save(DayRow(today, id, count)) }
    }
}
