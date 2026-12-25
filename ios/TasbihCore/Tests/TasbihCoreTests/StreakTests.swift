import Testing
@testable import TasbihCore

struct StreakTests {
    @Test func noDaysMeansNoStreak() { #expect(Streak.current([], today: 10) == 0) }
    @Test func countsBackFromToday() { #expect(Streak.current([8, 9, 10], today: 10) == 3) }
    @Test func anEmptyTodayKeepsYesterdaysStreak() { #expect(Streak.current([8, 9], today: 10) == 2) }
    @Test func aMissedDayEndsIt() { #expect(Streak.current([7, 8], today: 10) == 0) }
    @Test func bestFindsTheLongestRun() { #expect(Streak.best([1, 2, 3, 4, 7, 8]) == 4) }
}
