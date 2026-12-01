import Shared
import SwiftUI

@main
struct PorchFestApp: App {
    @State private var router = AppRouter(tab: RootTab(launchArgument: UserDefaults.standard.string(forKey: "initialTab")))

    init() {
        // Sponsor logos and porch photos are fetched by URL when shown. The default cache is too
        // small to keep them, and at the festival the phone may have no signal to fetch them again.
        URLCache.shared = URLCache(memoryCapacity: 32 << 20, diskCapacity: 256 << 20)

        // Builds the shared Kotlin code's dependency graph. Must run once, before any view.
        SharedApp.shared.start(
            config: AppEnvironment.current.sharedConfig,
            userAgent: UserAgent(value: "PorchFest/\(AppVersion.version) (iOS)")
        )
    }

    var body: some Scene {
        WindowGroup {
            RootView()
                .environment(router)
        }
    }
}
