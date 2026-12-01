// How view models reach the DI graph: an entry per view model, and the factory built from them.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    id("porchfest.kmp")
}

kotlin {
    android { namespace = "org.towerporchfest.shared.core.viewmodel" }

    sourceSets {
        commonMain.dependencies {
            api(libs.androidx.lifecycle.viewmodel)
        }
    }
}
