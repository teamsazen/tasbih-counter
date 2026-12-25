package app.khafi.core

import org.junit.Assert.assertEquals
import org.junit.Test

class StreakTest {
    @Test fun `no days means no streak`() = assertEquals(0, Streak.current(emptySet(), 10))
    @Test fun `counts back from today`() = assertEquals(3, Streak.current(setOf(8, 9, 10), 10))
    @Test fun `an empty today keeps yesterday's streak`() = assertEquals(2, Streak.current(setOf(8, 9), 10))
    @Test fun `a missed day ends it`() = assertEquals(0, Streak.current(setOf(7, 8), 10))
    @Test fun `best finds the longest run`() = assertEquals(4, Streak.best(setOf(1, 2, 3, 4, 7, 8)))
}
