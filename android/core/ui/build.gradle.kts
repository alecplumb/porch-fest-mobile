// What every screen shares: the theme, the injected view model lookup, common pieces. Re-exports Compose so a feature depends on this alone.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    id("porchfest.android")
}

android { namespace = "org.towerporchfest.ui" }

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.shared.core.model)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui.tooling.preview)
    api(libs.androidx.lifecycle.runtime.compose)
    api(libs.androidx.lifecycle.viewmodel.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
