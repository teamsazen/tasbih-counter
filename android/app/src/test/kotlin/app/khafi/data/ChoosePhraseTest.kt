package app.khafi.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ChoosePhraseTest {
    private val store = TasbihStore(FakeDao(), CoroutineScope(Dispatchers.Unconfined))

    @Test
    fun `a new phrase gets one counter and keeps its count`() {
        val before = store.all.value.size
        val id = store.choose(Phrases.alhamdulillah)
        store.count(id)
        store.choose(Phrases.subhanAllah)
        assertEquals(id, store.choose(Phrases.alhamdulillah))
        assertEquals(1, store.find(id)!!.total)
        assertEquals(before + 2, store.all.value.size)
    }

    @Test
    fun `a known phrase goes to the one already there`() {
        assertEquals(2L, store.choose(Phrases.istighfar))
        assertEquals(presets.size, store.all.value.size)
    }

    @Test
    fun `a removed phrase comes back`() {
        store.setArchived(2, true)
        assertEquals(2L, store.choose(Phrases.istighfar))
        assertFalse(store.find(2)!!.archived)
    }

    private class FakeDao : KhafiDao {
        private val rows = LinkedHashMap<Long, DhikrRow>()
        override suspend fun dhikr() = rows.values.toList()
        override suspend fun days() = emptyList<DayRow>()
        override suspend fun save(row: DhikrRow) { rows[row.id] = row }
        override suspend fun save(row: DayRow) = Unit
        override suspend fun clearDays() = Unit
    }
}
