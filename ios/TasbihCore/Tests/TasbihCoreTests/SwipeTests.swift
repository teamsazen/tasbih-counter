import Testing
@testable import TasbihCore

struct SwipeTests {
    @Test func aLongSwipeStillMovesOneBead() {
        var swipe = Swipe(canGoBack: true)
        let steps = (0..<100).compactMap { _ in swipe.move(by: 0.1) }
        #expect(steps == [1])
        #expect(swipe.lift(velocity: 50) == nil)
        #expect(swipe.shown > 1 && swipe.shown < 1.34)
    }

    @Test func swipingBackTakesOneBack() {
        var swipe = Swipe(canGoBack: true)
        #expect((0..<100).compactMap { _ in swipe.move(by: -0.1) } == [-1])
    }

    @Test func staysUnderTheFinger() {
        var swipe = Swipe(canGoBack: true)
        #expect(swipe.move(by: 0.3) == nil)
        #expect(swipe.shown == 0.3)
        #expect(swipe.move(by: 0.4) == 1)
        #expect(abs(swipe.shown - 0.7) < 1e-9)
    }

    @Test func aShortFlickCountsAndASlowOneDoesNot() {
        var flick = Swipe(canGoBack: true)
        _ = flick.move(by: 0.2)
        #expect(flick.lift(velocity: 6) == 1)
        var slow = Swipe(canGoBack: true)
        _ = slow.move(by: 0.2)
        #expect(slow.lift(velocity: 0.5) == nil)
    }

    @Test func changingYourMindBeforeHalfwayCountsNothing() {
        var swipe = Swipe(canGoBack: true)
        _ = swipe.move(by: 0.4)
        #expect(swipe.move(by: -0.4) == nil)
        #expect(swipe.lift(velocity: -9) == nil)
    }

    @Test func nothingToTakeBackOnlyGivesALittle() {
        var swipe = Swipe(canGoBack: false)
        #expect((0..<100).compactMap { _ in swipe.move(by: -0.1) } == [0])
        #expect(swipe.shown > -0.34)
    }

    @Test func neverJumps() {
        for (canGoBack, by) in [(true, 0.01), (true, -0.01), (false, -0.01)] {
            var swipe = Swipe(canGoBack: canGoBack)
            var last = 0.0
            for _ in 0..<300 {
                _ = swipe.move(by: by)
                #expect(abs(swipe.shown - last) < 0.0101)
                last = swipe.shown
            }
        }
    }
}
