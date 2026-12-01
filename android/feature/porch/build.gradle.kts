// Screens for the Porch tab and the porch detail page.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    id("porchfest.android")
}

android { namespace = "org.towerporchfest.feature.porch" }

dependencies {
    api(project(":core:ui"))
    api(libs.shared.feature.porch)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
