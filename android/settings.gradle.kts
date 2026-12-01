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

rootProject.name = "porch-fest-android"
include(":app")
include(":core:ui", ":core:map")
include(":feature:porch", ":feature:schedule", ":feature:map", ":feature:more")

// The shared Kotlin Multiplatform modules are their own Gradle build. Including it here makes
// Gradle build the "org.towerporchfest.mobile…" modules from source instead of fetching them.
// If the builds are split into separate repos, delete this line and publish the artifacts.
includeBuild("../shared")
