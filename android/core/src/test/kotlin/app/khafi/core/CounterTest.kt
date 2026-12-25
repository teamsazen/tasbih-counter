package app.khafi.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CounterTest {
    private fun phase(target: Int?) = Phase("ذكر", "dhikr", target = target)
    private val fatimah = Dhikr(1, "Tasbih Fatimah", listOf(phase(33), phase(33), phase(34)))
    private val hundred = Dhikr(2, "Istighfar", listOf(phase(100)))
    private val free = Dhikr(3, "Free", listOf(phase(null)))

    private fun signals(dhikr: Dhikr, upTo: Int) =
        (1..upTo).filter { Counter.signal(dhikr, it) != Signal.Tick }.associateWith { Counter.signal(dhikr, it) }

    @Test fun `starts empty on the first phrase`() {
        val p = Counter.position(fatimah, 0)
        assertEquals(0, p.phase)
        assertEquals(0, p.count)
        assertFalse(p.complete)
    }

    @Test fun `moves to the next phrase by itself`() {
        assertEquals(32, Counter.position(fatimah, 32).count)
        assertEquals(1 to 0, Counter.position(fatimah, 33).let { it.phase to it.count })
        assertEquals(2 to 0, Counter.position(fatimah, 66).let { it.phase to it.count })
        assertEquals(2 to 33, Counter.position(fatimah, 99).let { it.phase to it.count })
    }

    @Test fun `finishes at one hundred and then starts a new round`() {
        val end = Counter.position(fatimah, 100)
        assertTrue(end.complete)
        assertEquals(34, end.count)
        assertEquals(1, end.rounds)

        val next = Counter.position(fatimah, 101)
        assertFalse(next.complete)
        assertEquals(0 to 1, next.phase to next.count)
        assertEquals(1, next.rounds)
    }

    @Test fun `fatimah signals at each phrase and the end`() {
        assertEquals(
            mapOf(33 to Signal.Set, 66 to Signal.Set, 100 to Signal.Complete, 133 to Signal.Set),
            signals(fatimah, 134),
        )
    }

    @Test fun `a hundred skips the set signal right before the end`() {
        assertEquals(
            mapOf(33 to Signal.Set, 66 to Signal.Set, 100 to Signal.Complete),
            signals(hundred, 100),
        )
    }

    @Test fun `thirty three only completes`() {
        assertEquals(mapOf(33 to Signal.Complete), signals(Dhikr(4, "x", listOf(phase(33))), 33))
    }

    @Test fun `free count signals every lap and never completes`() {
        assertEquals(setOf(33, 66, 99, 132), signals(free, 140).keys)
        assertFalse(Counter.position(free, 5000).complete)
        assertEquals(5000, Counter.position(free, 5000).count)
    }

    @Test fun `a target of one completes every time`() {
        val one = Dhikr(5, "x", listOf(phase(1)))
        assertEquals(Signal.Complete, Counter.signal(one, 1))
        assertEquals(7, Counter.position(one, 7).rounds)
    }

    private fun stops(dhikr: Dhikr, upTo: Int) =
        (1..upTo).mapNotNull { total -> Counter.stop(dhikr, total)?.let { total to it } }.toMap()

    @Test fun `a hundred stops at 33, 66 and 100, every round`() {
        val expected = mapOf(
            33 to Stop.First, 66 to Stop.Second, 100 to Stop.Last,
            133 to Stop.First, 166 to Stop.Second, 200 to Stop.Last,
        )
        assertEquals(expected, stops(fatimah, 200))
        assertEquals(expected, stops(hundred, 200))
    }

    @Test fun `a round of 33 or 66 ends on its own number`() {
        assertEquals(mapOf(33 to Stop.First, 66 to Stop.First), stops(Dhikr(7, "x", listOf(phase(33))), 66))
        assertEquals(mapOf(33 to Stop.First, 66 to Stop.Second), stops(Dhikr(8, "x", listOf(phase(66))), 66))
    }

    @Test fun `any other round ends on the last stop`() {
        assertEquals(mapOf(33 to Stop.First, 40 to Stop.Last), stops(Dhikr(9, "x", listOf(phase(40))), 40))
    }

    @Test fun `free count goes through the stops again`() {
        assertEquals(
            mapOf(33 to Stop.First, 66 to Stop.Second, 99 to Stop.Last, 132 to Stop.First),
            stops(free, 140),
        )
    }

    @Test fun `every signal has a stop`() {
        listOf(fatimah, hundred, free).forEach { assertEquals(signals(it, 450).keys, stops(it, 450).keys) }
    }

    @Test fun `positions add back up to the total`() {
        (0..450).forEach { total ->
            val p = Counter.position(fatimah, total)
            val rebuilt = if (p.complete) p.rounds * 100 else p.rounds * 100 + p.inRound
            assertEquals(total, rebuilt)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `mixing free and targeted phrases is rejected`() {
        Dhikr(6, "x", listOf(phase(33), phase(null)))
    }
}
