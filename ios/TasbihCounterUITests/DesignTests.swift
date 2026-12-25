import XCTest

/// Walks through both designs on a real iPhone and keeps pictures of them.
final class DesignTests: XCTestCase {
    @MainActor
    func testStrand() {
        let app = launch()
        keep("strand-home", app)
        app.buttons["Begin"].tap()
        let surface = app.buttons["count-surface"]
        XCTAssertTrue(surface.waitForExistence(timeout: 5))
        let thumb = surface.coordinate(withNormalizedOffset: CGVector(dx: 0.78, dy: 0.45))
        check(surface, app, thumb: thumb, to: surface.coordinate(withNormalizedOffset: CGVector(dx: 0.78, dy: 0.75)), name: "strand")
        app.buttons["Back"].tap()
        XCTAssertTrue(app.buttons["Continue"].waitForExistence(timeout: 5))
        keep("strand-home-after", app)
    }

    @MainActor
    func testDrape() {
        let app = launch()
        app.buttons["Settings"].tap()
        keep("settings", app)
        // Choosing a design closes the settings and shows it.
        app.staticTexts["Drape"].tap()
        let surface = app.buttons["count-surface"]
        XCTAssertTrue(surface.waitForExistence(timeout: 5))
        sleep(1)
        let thumb = surface.coordinate(withNormalizedOffset: CGVector(dx: 0.8, dy: 0.7))
        check(surface, app, thumb: thumb, to: surface.coordinate(withNormalizedOffset: CGVector(dx: 0.2, dy: 0.7)), name: "drape")
        app.buttons["change-dhikr"].tap()
        XCTAssertTrue(app.staticTexts["Phrases"].waitForExistence(timeout: 5))
        sleep(1)
        keep("drape-dhikr", app)
        app.buttons["Astaghfirullah, أَسْتَغْفِرُ ٱللَّٰهَ"].tap()
        XCTAssertTrue(app.buttons["count-surface"].waitForExistence(timeout: 5))
        sleep(1)
        XCTAssertEqual(surface.label, "Astaghfirullah")
        XCTAssertEqual(surface.value as? String, "0", "every phrase keeps its own count")
    }

    /// The first touch after leaving the counter used to get lost.
    @MainActor
    func testSettingsOpenRightAfterCounting() {
        let app = launch()
        for _ in 0..<3 {
            app.buttons["Begin"].tap()
            XCTAssertTrue(app.buttons["Back"].waitForExistence(timeout: 5))
            app.buttons["Back"].tap()
            app.buttons["Settings"].tap()
            XCTAssertTrue(app.buttons["Lapis"].waitForExistence(timeout: 3))
            app.buttons["Close"].tap()
        }
    }

    @MainActor
    func testLooks() {
        let app = launch()
        app.buttons["Settings"].tap()
        app.buttons["Dark"].tap()
        app.buttons["Close"].tap()
        sleep(1)
        keep("dark-strand-home", app)
        app.buttons["Begin"].tap()
        sleep(2)
        keep("dark-strand", app)
        app.buttons["Back"].tap()
        app.buttons["Settings"].tap()
        app.buttons["Lapis"].tap()
        app.staticTexts["Drape"].tap()
        sleep(2)
        keep("dark-drape-lapis", app)
        app.buttons["Settings"].tap()
        app.buttons["Light"].tap()
        app.buttons["Amber"].tap()
        app.buttons["Close"].tap()
        sleep(1)
        keep("dark-to-light-amber", app)
    }

    @MainActor
    private func launch() -> XCUIApplication {
        continueAfterFailure = false
        let app = XCUIApplication()
        app.launchArguments = ["-ui-testing"]
        app.launch()
        sleep(2)
        return app
    }

    @MainActor
    private func check(_ surface: XCUIElement, _ app: XCUIApplication, thumb: XCUICoordinate, to end: XCUICoordinate, name: String) {
        for _ in 0..<5 { thumb.tap() }
        XCTAssertEqual(surface.value as? String, "5", "five taps")
        surface.twoFingerTap()
        XCTAssertEqual(surface.value as? String, "7", "two fingers at once")
        app.buttons["Undo"].tap()
        XCTAssertEqual(surface.value as? String, "6", "undo")
        thumb.press(forDuration: 0.05, thenDragTo: end)
        let pulled = Int(surface.value as? String ?? "") ?? 0
        XCTAssertGreaterThan(pulled, 8, "pulling runs several beads through")
        keep("\(name)-counting", app)
        while (Int(surface.value as? String ?? "") ?? 0) >= 6 { thumb.tap() }
        sleep(1)
        XCTAssertEqual(surface.label, "Alhamdulillah", "moves on after 33")
        keep("\(name)-second-phrase", app)
        app.buttons["Reset"].tap()
        XCTAssertEqual(surface.value as? String, "0")
        app.buttons["Restore 33"].tap()
        XCTAssertEqual(surface.label, "Alhamdulillah")
    }

    @MainActor
    private func keep(_ name: String, _ app: XCUIApplication) {
        let picture = XCTAttachment(screenshot: app.screenshot())
        picture.name = name
        picture.lifetime = .keepAlways
        add(picture)
    }
}
