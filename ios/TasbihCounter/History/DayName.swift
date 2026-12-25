import Foundation
import TasbihCore

struct DayName {
    let day: Int
    let today: Int

    var text: String {
        switch day {
        case today: "Today"
        case today - 1: "Yesterday"
        default: DayNumber.date(day).formatted(.dateTime.weekday(.wide).day().month(.wide))
        }
    }
}
