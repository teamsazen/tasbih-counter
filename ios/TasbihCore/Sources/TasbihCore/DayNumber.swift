import Foundation

/// Whole days since 1970, by the clock on the wall. A count at 1 am belongs to
/// the new day wherever the phone is.
public enum DayNumber {
    public static func of(_ date: Date, in calendar: Calendar = .current) -> Int {
        let start = calendar.dateInterval(of: .day, for: date)?.start ?? date
        let offset = calendar.timeZone.secondsFromGMT(for: start)
        return Int(((start.timeIntervalSince1970 + Double(offset)) / 86400).rounded())
    }

    /// Noon on that day, so no change of the clock can move it to another one.
    public static func date(_ day: Int, in calendar: Calendar = .current) -> Date {
        let noon = Date(timeIntervalSince1970: Double(day) * 86400 + 43200)
        return noon.addingTimeInterval(-Double(calendar.timeZone.secondsFromGMT(for: noon)))
    }
}
