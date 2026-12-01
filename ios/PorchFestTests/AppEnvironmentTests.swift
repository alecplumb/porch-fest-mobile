import Shared
import Testing

@testable import PorchFest

@MainActor
struct AppEnvironmentTests {
    @Test func `reads the base URL and name from the info dictionary`() {
        let environment = AppEnvironment(infoDictionary: [
            "PFBaseURL": "http://localhost:8000",
            "PFEnvironment": "local",
        ])

        #expect(environment.baseURL == "http://localhost:8000")
        #expect(environment.name == "local")
        #expect(environment.sharedConfig.baseUrl == "http://localhost:8000")
    }

    @Test func `falls back to production when the config is missing`() {
        let environment = AppEnvironment(infoDictionary: ["PFBaseURL": "  "])

        #expect(environment.baseURL == "https://towerporchfest.org")
        #expect(environment.name == "prod")
    }

    @Test func `the debug build is wired to the local backend`() {
        // The test bundle is hosted by the app built with the Debug configuration.
        #expect(AppEnvironment.current.name == "local")
        #expect(AppEnvironment.current.baseURL.hasPrefix("http://"))
    }
}
