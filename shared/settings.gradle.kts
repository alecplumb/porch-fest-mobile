pluginManagement {
    // Convention plugins (porchfest.*), shared with the other build.
    includeBuild("../build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    // One catalog for the whole repo, at its root.
    versionCatalogs { create("libs") { from(files("../gradle/libs.versions.toml")) } }
    repositories {
        google {
            content {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// Kotlin Multiplatform modules shared by both apps. The Android build pulls this build in with
// includeBuild("../shared") and names each module by its coordinates (group from the parent
// path, see porchfest.kmp); the iOS app runs :ios:embedAndSignAppleFrameworkForXcode from an
// Xcode build phase. A :x:di module holds only kotlin-inject contributions, so the module
// beside it stays framework-free (docs/DI.md).
rootProject.name = "shared"

include(":core:model")
include(":core:viewmodel", ":core:viewmodel:di")
include(":data", ":data:di", ":data:testing")
include(":feature:porch", ":feature:porch:di")
include(":feature:schedule", ":feature:schedule:di")
include(":feature:map", ":feature:map:di")
include(":ios")
