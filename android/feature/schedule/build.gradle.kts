// The Schedule tab screen.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    id("porchfest.android")
}

android { namespace = "org.towerporchfest.feature.schedule" }

dependencies {
    api(project(":core:ui"))
    api(libs.shared.feature.schedule)
}
