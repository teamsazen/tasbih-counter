import Foundation
import Testing
@testable import TasbihCore

struct DayNumberTests {
    private func calendar(_ zone: String) throws -> Calendar {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = try #require(TimeZone(identifier: zone))
        return calendar
    }

    @Test func earlyMorningIsAlreadyTheNewDay() throws {
        // 2026-12-24 20:30 in London is 01:30 the next day in Karachi.
        let date = try Date("2026-12-24T20:30:00Z", strategy: .iso8601)
        #expect(DayNumber.of(date, in: try calendar("Europe/London")) == 20811)
        #expect(DayNumber.of(date, in: try calendar("Asia/Karachi")) == 20812)
    }

    @Test(arguments: ["Asia/Karachi", "America/New_York", "Pacific/Kiritimati", "Pacific/Honolulu", "Africa/Cairo"])
    func everyDayFollowsTheLast(zone: String) throws {
        let calendar = try calendar(zone)
        for day in 20000...20800 {
            #expect(DayNumber.of(DayNumber.date(day, in: calendar), in: calendar) == day)
        }
    }
}
