import Testing

@testable import PorchFest

@MainActor
struct NavigationTests {
    @Test(arguments: [("map", RootTab.map), ("schedule", .schedule), ("more", .more), ("porch", .porch)])
    func `the initialTab launch argument picks the tab`(argument: String, expected: RootTab) {
        #expect(RootTab(launchArgument: argument) == expected)
    }

    @Test(arguments: [nil, "", "settings", "MAP"] as [String?])
    func `a missing or unknown initialTab opens on the porch tab`(argument: String?) {
        #expect(RootTab(launchArgument: argument) == .porch)
    }

    @Test func `opening a porch from the map pushes on the map tab`() {
        let router = AppRouter(tab: .map)

        router.openPorch("porch-blue", from: .map)

        #expect(router.tab == .map)
        #expect(router.mapPath == [PorchRoute(porchId: "porch-blue")])
        #expect(router.schedulePath.isEmpty)
    }

    @Test func `opening a porch from anywhere else pushes on the schedule tab and switches to it`() {
        let router = AppRouter(tab: .porch)

        router.openPorch("porch-blue", from: .porch)

        #expect(router.tab == .schedule)
        #expect(router.schedulePath == [PorchRoute(porchId: "porch-blue")])
        #expect(router.mapPath.isEmpty)
    }
}
