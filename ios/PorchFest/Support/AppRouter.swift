import Observation
import SwiftUI

/// Navigation value for a porch's detail page.
struct PorchRoute: Hashable, Identifiable {
    let porchId: String

    var id: String { porchId }
}

enum RootTab: String, CaseIterable {
    case porch, schedule, map, more

    /// The tab named by the `-initialTab` launch argument (which lands in `UserDefaults`), for
    /// screenshots and UI tests. Anything unrecognised opens on the Porch tab.
    init(launchArgument: String?) {
        self = launchArgument.flatMap(RootTab.init(rawValue:)) ?? .porch
    }
}

/// Where the app is: the selected tab and each tab's navigation path. Views change it to
/// navigate, and anything that can build one (a deep link, a notification) can put the app
/// on any screen by setting it.
@Observable
final class AppRouter {
    var tab: RootTab
    var schedulePath: [PorchRoute] = []
    var mapPath: [PorchRoute] = []

    init(tab: RootTab = .porch) {
        self.tab = tab
    }

    /// Shows a porch's page on the Map tab's stack when asked from the map, otherwise on the
    /// Schedule tab's, and switches to that tab.
    func openPorch(_ porchId: String, from tab: RootTab) {
        let route = PorchRoute(porchId: porchId)
        if tab == .map {
            mapPath.append(route)
            self.tab = .map
        } else {
            schedulePath.append(route)
            self.tab = .schedule
        }
    }
}
