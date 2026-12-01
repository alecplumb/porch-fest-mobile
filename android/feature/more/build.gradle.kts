// The More tab screen: about the app.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    id("porchfest.android")
}

android { namespace = "org.towerporchfest.feature.more" }

dependencies {
    api(project(":core:ui"))
}
