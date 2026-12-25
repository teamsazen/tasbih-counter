import Testing
@testable import TasbihCore

struct CounterTests {
    private let fatimah = dhikr(33, 33, 34)
    private let hundred = dhikr(100)
    private let free = dhikr(nil)

    private static func dhikr(_ targets: Int?...) -> Dhikr {
        Dhikr(id: 1, name: "x", phases: targets.map { Phase(arabic: "ذكر", latin: "dhikr", target: $0) })
    }

    private func signals(_ dhikr: Dhikr, upTo end: Int) -> [Int: Signal] {
        var found: [Int: Signal] = [:]
        for total in 1...end where Counter.signal(for: dhikr, at: total) != .tick {
            found[total] = Counter.signal(for: dhikr, at: total)
        }
        return found
    }

    private func stops(_ dhikr: Dhikr, upTo end: Int) -> [Int: Stop] {
        var found: [Int: Stop] = [:]
        for total in 1...end { found[total] = Counter.stop(for: dhikr, at: total) }
        return found
    }

    @Test func startsEmptyOnTheFirstPhrase() {
        let start = Counter.position(of: fatimah, at: 0)
        #expect(start.phase == 0 && start.count == 0 && !start.isComplete)
    }

    @Test(arguments: [(32, 0, 32), (33, 1, 0), (66, 2, 0), (99, 2, 33), (101, 0, 1)])
    func movesToTheNextPhraseByItself(total: Int, phase: Int, count: Int) {
        let position = Counter.position(of: fatimah, at: total)
        #expect(position.phase == phase && position.count == count)
    }

    @Test func finishesAtOneHundred() {
        let end = Counter.position(of: fatimah, at: 100)
        #expect(end.isComplete && end.count == 34 && end.rounds == 1)
    }

    @Test func signalsAtEachPhraseAndTheEnd() {
        #expect(signals(fatimah, upTo: 134) == [33: .set, 66: .set, 100: .complete, 133: .set])
    }

    @Test func aHundredSkipsTheSignalRightBeforeTheEnd() {
        #expect(signals(hundred, upTo: 100) == [33: .set, 66: .set, 100: .complete])
    }

    @Test func freeCountNeverCompletes() {
        #expect(Set(signals(free, upTo: 140).keys) == [33, 66, 99, 132])
        #expect(Counter.position(of: free, at: 5000).count == 5000)
    }

    @Test func aTargetOfOneCompletesEveryTime() {
        #expect(Counter.signal(for: Self.dhikr(1), at: 1) == .complete)
        #expect(Counter.position(of: Self.dhikr(1), at: 7).rounds == 7)
    }

    @Test func positionsAddBackUpToTheTotal() {
        for total in 0...450 {
            let position = Counter.position(of: fatimah, at: total)
            #expect(position.rounds * 100 + (position.isComplete ? 0 : position.inRound) == total)
        }
    }

    @Test func aHundredStopsAt33And66And100EveryRound() {
        let expected: [Int: Stop] = [33: .first, 66: .second, 100: .last, 133: .first, 166: .second, 200: .last]
        #expect(stops(fatimah, upTo: 200) == expected)
        #expect(stops(hundred, upTo: 200) == expected)
    }

    @Test func otherRoundsEndOnTheirOwnStop() {
        #expect(stops(Self.dhikr(33), upTo: 66) == [33: .first, 66: .first])
        #expect(stops(Self.dhikr(66), upTo: 66) == [33: .first, 66: .second])
        #expect(stops(Self.dhikr(40), upTo: 40) == [33: .first, 40: .last])
        #expect(stops(free, upTo: 140) == [33: .first, 66: .second, 99: .last, 132: .first])
    }
}
