// Convention plugins (porchfest.*), shared by the shared/ and android/ builds. An included
// build, so changing one doesn't invalidate the whole build the way buildSrc would.
dependencyResolutionManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
    versionCatalogs { create("libs") { from(files("../gradle/libs.versions.toml")) } }
}

rootProject.name = "build-logic"
