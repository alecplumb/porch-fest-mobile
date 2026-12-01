import XCTest

/// Launches the real app and walks its tabs. UI tests still use XCTest: Swift Testing has no
/// XCUIApplication support.
final class TabsUITests: XCTestCase {
    override func setUp() {
        continueAfterFailure = false
    }

    @MainActor
    func testEveryTabOpens() {
        let app = XCUIApplication()
        app.launch()

        for tab in ["Schedule", "Map", "More", "Porch"] {
            app.tabBars.buttons[tab].tap()
            XCTAssertTrue(app.tabBars.buttons[tab].isSelected, "\(tab) tab should be selected")
        }
    }

    @MainActor
    func testInitialTabLaunchArgumentOpensThatTab() {
        let app = XCUIApplication()
        app.launchArguments = ["-initialTab", "more"]
        app.launch()

        XCTAssertTrue(app.tabBars.buttons["More"].isSelected)
        XCTAssertTrue(app.staticTexts["Created by"].waitForExistence(timeout: 5))
    }

    @MainActor
    func testTheMapOffersItsPorchesAsAList() {
        let app = XCUIApplication()
        app.launchArguments = ["-initialTab", "map"]
        app.launch()

        app.segmentedControls.buttons["List"].tap()

        XCTAssertTrue(app.segmentedControls.buttons["List"].isSelected)
    }
}
