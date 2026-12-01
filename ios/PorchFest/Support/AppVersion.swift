import Foundation

/// The app's name and version as built, read from Info.plist.
enum AppVersion {
    static let displayName = string("CFBundleDisplayName") ?? string("CFBundleName") ?? "Porch Fest"
    static let version = string("CFBundleShortVersionString") ?? "?"
    static let build = string("CFBundleVersion") ?? "?"

    private static func string(_ key: String) -> String? {
        Bundle.main.object(forInfoDictionaryKey: key) as? String
    }
}
