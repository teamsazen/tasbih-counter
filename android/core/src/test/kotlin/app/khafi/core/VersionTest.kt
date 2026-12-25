package app.khafi.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionTest {
    private fun v(text: String) = Version.of(text)!!

    @Test fun `counts instead of spelling`() = assertTrue(v("1.10.0") > v("1.9.9"))

    @Test fun `reads a tag`() = assertEquals(0, v("v1.2.0").compareTo(v("1.2.0")))

    @Test fun `a missing part is zero`() {
        assertEquals(0, v("1.2").compareTo(v("1.2.0")))
        assertTrue(v("1.2.1") > v("1.2"))
    }

    @Test fun `anything else is no version`() {
        assertNull(Version.of("v1.2.0-beta"))
        assertNull(Version.of(""))
    }
}
