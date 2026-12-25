package app.khafi.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SwipeTest {
    private fun Swipe.drag(by: Float, times: Int = 100) = List(times) { move(by) }.filterNotNull()

    @Test fun `a long swipe still moves one bead`() {
        val swipe = Swipe(canGoBack = true)
        assertEquals(listOf(1), swipe.drag(0.1f))
        assertNull(swipe.lift(50f))
        assertTrue(swipe.shown > 1f && swipe.shown < 1.34f)
    }

    @Test fun `swiping back takes one back`() = assertEquals(listOf(-1), Swipe(canGoBack = true).drag(-0.1f))

    @Test fun `stays under the finger`() {
        val swipe = Swipe(canGoBack = true)
        assertNull(swipe.move(0.3f))
        assertEquals(0.3f, swipe.shown, 1e-5f)
        assertEquals(1, swipe.move(0.4f))
        assertEquals(0.7f, swipe.shown, 1e-5f)
    }

    @Test fun `a short flick counts and a slow one does not`() {
        assertEquals(1, Swipe(canGoBack = true).apply { move(0.2f) }.lift(6f))
        assertNull(Swipe(canGoBack = true).apply { move(0.2f) }.lift(0.5f))
    }

    @Test fun `changing your mind before halfway counts nothing`() {
        val swipe = Swipe(canGoBack = true)
        swipe.move(0.4f)
        assertNull(swipe.move(-0.4f))
        assertNull(swipe.lift(-9f))
    }

    @Test fun `nothing to take back only gives a little`() {
        val swipe = Swipe(canGoBack = false)
        assertEquals(listOf(0), swipe.drag(-0.1f))
        assertTrue(swipe.shown > -0.34f)
    }

    @Test fun `never jumps`() {
        for ((canGoBack, by) in listOf(true to 0.01f, true to -0.01f, false to -0.01f)) {
            val swipe = Swipe(canGoBack)
            var last = 0f
            repeat(300) {
                swipe.move(by)
                assertTrue(abs(swipe.shown - last) < 0.0102f)
                last = swipe.shown
            }
        }
    }
}
