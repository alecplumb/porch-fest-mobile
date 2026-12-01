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

// This build is a single Kotlin Multiplatform module. The Android app pulls it in with
// includeBuild("../shared") and depends on "org.towerporchfest.mobile:shared"; the iOS app
// runs this build's embedAndSignAppleFrameworkForXcode task from an Xcode build phase.
rootProject.name = "shared"
