import Shared
import SwiftUI

struct RootView: View {
    @Environment(AppRouter.self) private var router
    @Environment(\.scenePhase) private var scenePhase

    var body: some View {
        @Bindable var router = router

        TabView(selection: $router.tab) {
            Tab("Porch", systemImage: "house", value: RootTab.porch) {
                NavigationStack {
                    PorchHomeView()
                }
            }
            Tab("Schedule", systemImage: "calendar", value: RootTab.schedule) {
                NavigationStack(path: $router.schedulePath) {
                    ScheduleView()
                        .navigationDestination(for: PorchRoute.self) { PorchDetailView(porchId: $0.porchId) }
                }
            }
            Tab("Map", systemImage: "map", value: RootTab.map) {
                NavigationStack(path: $router.mapPath) {
                    MapScreen()
                        .navigationDestination(for: PorchRoute.self) { PorchDetailView(porchId: $0.porchId) }
                }
            }
            Tab("More", systemImage: "ellipsis", value: RootTab.more) {
                NavigationStack {
                    MoreView()
                }
            }
        }
        // A tab bar on iPhone; on iPad the tabs can become a sidebar.
        .tabViewStyle(.sidebarAdaptable)
        // The one place a sync is asked for without the user asking: at launch and on every
        // return to the foreground. Screens only observe the database, and add pull to refresh.
        .onChange(of: scenePhase, initial: true) { _, phase in
            if phase == .active { SharedApp.shared.requestSync() }
        }
    }
}
