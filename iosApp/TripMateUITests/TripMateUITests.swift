import XCTest
final class TripMateUITests: XCTestCase {
    func testDemoNavigation() {
        let app = XCUIApplication()
        app.launch()
        let demo = app.buttons["Explore with demo trips"]
        if demo.waitForExistence(timeout: 10) { demo.tap() }
        XCTAssertTrue(app.staticTexts["Your adventures"].waitForExistence(timeout: 15))
        app.tabBars.buttons["Settings"].tap()
        XCTAssertTrue(app.staticTexts["Appearance"].waitForExistence(timeout: 5))
    }
}
