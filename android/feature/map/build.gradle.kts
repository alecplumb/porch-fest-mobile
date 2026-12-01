// The Map tab screen, with the porch sheet it opens.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    id("porchfest.android")
}

android { namespace = "org.towerporchfest.feature.map" }

dependencies {
    api(project(":core:ui"))
    api(libs.shared.feature.map)
    implementation(project(":core:map"))
    implementation(project(":feature:porch"))
}
