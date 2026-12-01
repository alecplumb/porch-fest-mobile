// The festival map as the app sees it: pins in, taps out. MapLibre is imported only inside the maplibre package here.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    id("porchfest.android")
}

android { namespace = "org.towerporchfest.map" }

dependencies {
    api(project(":core:ui"))
    api(libs.shared.core.model)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.maplibre.android)

    testImplementation(libs.junit)
}
