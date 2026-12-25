import XCTest

/// Walks through the app on a real iPhone and keeps pictures of it.
final class DesignTests: XCTestCase {
    @MainActor
    func testCounting() {
        let app = launch()
        let surface = app.buttons["count-surface"]
        XCTAssertTrue(surface.waitForExistence(timeout: 5))
        tap(surface, times: 5)
        expect(surface, "5", "five taps")
        surface.twoFingerTap()
        expect(surface, "7", "two thumbs at once")
        app.buttons["Undo"].tap()
        expect(surface, "6", "undo")

        swipe(surface, from: 0.95, to: 0.05)
        expect(surface, "7", "a long swipe to the left moves one bead")
        swipe(surface, from: 0.6, to: 0.45, speed: .fast)
        expect(surface, "8", "a short flick too")
        swipe(surface, from: 0.05, to: 0.95)
        expect(surface, "7", "a long swipe to the right takes one back")

        tap(surface, times: 26)
        expect(surface, "0", "33 starts the next phrase")
        XCTAssertEqual(surface.label, "Alhamdulillah")
        app.buttons["Reset"].tap()
        XCTAssertEqual(surface.label, "SubhanAllah")
        swipe(surface, from: 0.05, to: 0.95)
        expect(surface, "0", "nothing to take back")
        app.buttons["Restore 33"].tap()
        XCTAssertEqual(surface.label, "Alhamdulillah")
    }

    @MainActor
    func testPocketMode() {
        let app = launch()
        app.buttons["Pocket Mode"].tap()
        let pocket = app.buttons["pocket"]
        XCTAssertTrue(pocket.waitForExistence(timeout: 5))
        tap(pocket, times: 4)
        expect(pocket, "4", "one finger counts")
        pocket.twoFingerTap()
        expect(pocket, "3", "two fingers undo")
        keep("pocket", app)
        pocket.press(forDuration: 1.5)
        let surface = app.buttons["count-surface"]
        XCTAssertTrue(surface.waitForExistence(timeout: 5))
        XCTAssertTrue(pocket.waitForNonExistence(timeout: 3))
        expect(surface, "3", "holding leaves and counts nothing")
    }

    @MainActor
    func testOwnDhikr() {
        let app = launch()
        let surface = app.buttons["count-surface"]
        app.buttons["change-dhikr"].tap()
        app.buttons["New Dhikr"].tap()
        XCTAssertFalse(app.buttons["Save"].isEnabled)
        let words = app.textFields["Transliteration"]
        XCTAssertTrue(words.waitForExistence(timeout: 5))
        words.tap()
        words.typeText("Ya Salam")
        app.buttons["Free"].tap()
        keep("edit", app)
        app.buttons["Save"].tap()
        XCTAssertTrue(surface.waitForExistence(timeout: 5))
        XCTAssertEqual(surface.label, "Ya Salam")
        XCTAssertTrue(app.staticTexts["Free count"].exists)
        tap(surface, times: 2)
        expect(surface, "2", "counts the new one")
    }

    @MainActor
    func testWelcome() {
        let app = launch(["-welcome"])
        app.buttons["Round complete"].tap()
        keep("welcome", app)
        app.buttons["Start"].tap()
        XCTAssertTrue(app.buttons["count-surface"].waitForExistence(timeout: 5))
    }

    /// The five pictures in the readme, and dark mode.
    @MainActor
    func testPictures() {
        let app = launch()
        let surface = app.buttons["count-surface"]
        app.buttons["Settings"].tap()
        app.buttons["Light"].tap()
        sleep(1)
        keep("settings", app)
        app.buttons["Close"].tap()
        tap(surface, times: 57)
        sleep(1)
        keep("counter", app)
        app.buttons["change-dhikr"].tap()
        sleep(1)
        app.navigationBars["Dhikr"].swipeUp()
        sleep(1)
        keep("dhikr", app)
        app.buttons["Close"].tap()
        app.buttons["History"].tap()
        sleep(1)
        XCTAssertTrue(app.staticTexts["last 7 days"].exists)
        keep("history", app)
        app.buttons["Close"].tap()
        app.buttons["Settings"].tap()
        app.buttons["Lapis"].tap()
        app.buttons["Close"].tap()
        sleep(1)
        keep("lapis", app)
        app.buttons["Settings"].tap()
        app.buttons["Black and white"].tap()
        app.buttons["Dark"].tap()
        app.buttons["Close"].tap()
        sleep(1)
        keep("dark", app)
    }

    @MainActor
    private func launch(_ arguments: [String] = []) -> XCUIApplication {
        continueAfterFailure = false
        let app = XCUIApplication()
        app.launchArguments = ["-ui-testing"] + arguments
        app.launch()
        return app
    }

    @MainActor
    private func tap(_ element: XCUIElement, times: Int) {
        let thumb = element.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.72))
        for _ in 0..<times { thumb.tap() }
    }

    @MainActor
    private func swipe(_ element: XCUIElement, from start: Double, to end: Double, speed: XCUIGestureVelocity = .default) {
        element.coordinate(withNormalizedOffset: CGVector(dx: start, dy: 0.7)).press(
            forDuration: 0.02, thenDragTo: element.coordinate(withNormalizedOffset: CGVector(dx: end, dy: 0.7)),
            withVelocity: speed, thenHoldForDuration: 0
        )
    }

    @MainActor
    private func expect(_ element: XCUIElement, _ value: String, _ why: String) {
        XCTAssertEqual(element.value as? String, value, why)
    }

    @MainActor
    private func keep(_ name: String, _ app: XCUIApplication) {
        let picture = XCTAttachment(screenshot: app.screenshot())
        picture.name = name
        picture.lifetime = .keepAlways
        add(picture)
    }
}
