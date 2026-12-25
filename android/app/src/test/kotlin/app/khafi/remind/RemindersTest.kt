package app.khafi.remind

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class RemindersTest {
    private val zone = ZoneId.of("Asia/Karachi")
    private fun next(now: String, minute: Int) =
        Instant.ofEpochMilli(Reminders.next(ZonedDateTime.parse(now).withZoneSameInstant(zone), minute)).atZone(zone).toLocalDateTime().toString()

    @Test fun `later today stays today`() = assertEquals("2026-12-25T21:00", next("2026-12-25T11:00+05:00", 21 * 60))
    @Test fun `a passed time moves to tomorrow`() = assertEquals("2026-12-26T21:00", next("2026-12-25T21:30+05:00", 21 * 60))
    @Test fun `right on time waits a day`() = assertEquals("2026-12-26T21:00", next("2026-12-25T21:00+05:00", 21 * 60))
}
