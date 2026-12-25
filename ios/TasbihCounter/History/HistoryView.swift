import SwiftUI
import TasbihCore

struct HistoryView: View {
    @Environment(TasbihStore.self) private var store
    @Environment(\.dismiss) private var dismiss
    @Environment(\.palette) private var palette

    private let today = DayNumber.of(.now)
    @State private var day = DayNumber.of(.now)

    var body: some View {
        let count = store.counted(on: day)
        let stats = Stats(days: store.days, today: today)
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    VStack(alignment: .leading, spacing: 0) {
                        Text(count, format: .number)
                            .font(Style.number(88))
                            .contentTransition(.numericText(value: Double(count)))
                        Text(DayName(day: day, today: today).text)
                            .foregroundStyle(palette.mute)
                    }
                    .animation(Style.smooth, value: day)
                    .padding(.horizontal, 4)
                    .accessibilityElement(children: .combine)

                    DayGrid(days: store.days, today: today, selection: $day)
                        .modifier(CardStyle())
                    DayDetails(counts: store.days[day] ?? [:], isToday: day == today)
                        .animation(Style.smooth, value: day)

                    Grid(horizontalSpacing: 12, verticalSpacing: 12) {
                        GridRow {
                            StatCard(value: stats.week, label: "last 7 days")
                            StatCard(value: stats.total, label: "all time")
                        }
                        GridRow {
                            StatCard(value: stats.streak, label: stats.streak == 1 ? "day in a row" : "days in a row")
                            StatCard(value: stats.best, label: "longest run")
                        }
                    }
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 32)
            }
            .background(palette.ground)
            .navigationTitle("History")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Close", systemImage: "xmark") { dismiss() }
                }
            }
        }
        .foregroundStyle(palette.ink)
    }
}
